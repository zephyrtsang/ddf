package com.yelink.dfs.service.impl.pack;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.order.OrderStateEnum;
import com.yelink.dfs.constant.pack.PackageSchemeStateEnum;
import com.yelink.dfs.constant.product.MaterialStateEnum;
import com.yelink.dfs.constant.rule.RulePrefixEnum;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.pack.PackageLevelEntity;
import com.yelink.dfs.entity.pack.PackageOrderEntity;
import com.yelink.dfs.entity.pack.PackageSchemeEntity;
import com.yelink.dfs.entity.pack.PackageSchemeMaterialEntity;
import com.yelink.dfs.entity.pack.dto.PackageSchemeDTO;
import com.yelink.dfs.entity.pack.dto.PackageSchemeRelateDataDTO;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.dto.MaterialSkuEntitySelectDTO;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.order.WorkOrderMapper;
import com.yelink.dfs.mapper.pack.PackageOrderMapper;
import com.yelink.dfs.mapper.pack.PackageSchemeMapper;
import com.yelink.dfs.mapper.product.MaterialMapper;
import com.yelink.dfs.open.v1.aksk.ams.ExtProductOrderInterface;
import com.yelink.dfs.open.v1.aksk.ams.ExtSaleOrderInterface;
import com.yelink.dfs.service.order.RuleSeqService;
import com.yelink.dfs.service.pack.PackageLevelService;
import com.yelink.dfs.service.pack.PackageSchemeMaterialService;
import com.yelink.dfs.service.pack.PackageSchemeService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.rule.NumberRuleService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.CodeDuplicateCheckUtil;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.constant.dfs.pack.PackageOrderStateEnum;
import com.yelink.dfscommon.constant.dfs.rule.NumberCodeDTO;
import com.yelink.dfscommon.dto.ams.open.order.ProductOrderSelectOpenDTO;
import com.yelink.dfscommon.dto.ams.open.order.SaleOrderSelectOpenDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuDTO;
import com.yelink.dfscommon.dto.dfs.RuleSeqDTO;
import com.yelink.dfscommon.entity.ams.ProductOrderEntity;
import com.yelink.dfscommon.entity.ams.dto.SaleOrderVO;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-05-21 14:14
 */
@Service
public class PackageSchemeServiceImpl extends ServiceImpl<PackageSchemeMapper, PackageSchemeEntity> implements PackageSchemeService {

    @Resource
    private PackageLevelService packageLevelService;
    @Resource
    private SysUserService sysUserService;
    @Resource
    private MaterialMapper materialMapper;
    @Resource
    private WorkOrderMapper workOrderMapper;
    @Resource
    private ExtProductOrderInterface extProductOrderInterface;
    @Resource
    private ExtSaleOrderInterface extSaleOrderInterface;
    @Resource
    private PackageSchemeMaterialService packageSchemeMaterialService;
    @Resource
    private PackageOrderMapper packageOrderMapper;
    @Resource
    private NumberRuleService numberRuleService;
    @Resource
    private RuleSeqService ruleSeqService;

    @Override
    public Page<PackageSchemeEntity> getList(PackageSchemeDTO dto) {
        Page<PackageSchemeEntity> page = new Page<>();
        LambdaQueryWrapper<PackageSchemeEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.isNotBlank(dto.getSchemeName()), PackageSchemeEntity::getSchemeName, dto.getSchemeName());
        queryWrapper.like(StringUtils.isNotBlank(dto.getSchemeCode()), PackageSchemeEntity::getSchemeCode, dto.getSchemeCode());

        // 人员姓名过滤
        if (StringUtils.isNotBlank(dto.getCreateByName())) {
            List<SysUserEntity> userEntities = sysUserService.listKeyword(dto.getCreateByName());
            if (CollectionUtils.isEmpty(userEntities)) {
                return new Page<>();
            }
            List<String> userNames = userEntities.stream().map(SysUserEntity::getUsername).collect(Collectors.toList());
            queryWrapper.in(CollectionUtils.isNotEmpty(userNames), PackageSchemeEntity::getCreateBy, userNames);
        }
        if (StringUtils.isNotBlank(dto.getUpdateByName())) {
            List<SysUserEntity> userEntities = sysUserService.listKeyword(dto.getUpdateByName());
            if (CollectionUtils.isEmpty(userEntities)) {
                return new Page<>();
            }
            List<String> userNames = userEntities.stream().map(SysUserEntity::getUsername).collect(Collectors.toList());
            queryWrapper.in(CollectionUtils.isNotEmpty(userNames), PackageSchemeEntity::getUpdateBy, userNames);
        }

        // 状态过滤
        if (StringUtils.isNotBlank(dto.getStates())) {
            List<Integer> collect = Arrays.stream(dto.getStates().split(Constant.SEP)).map(Integer::parseInt).collect(Collectors.toList());
            queryWrapper.in(CollectionUtils.isNotEmpty(collect), PackageSchemeEntity::getState, collect);
        }
        //适用物料过滤
        String materialCode = dto.getMaterialCode();
        if (StringUtils.isNotBlank(materialCode)) {
            List<PackageSchemeMaterialEntity> materialEntityList = packageSchemeMaterialService.lambdaQuery().eq(PackageSchemeMaterialEntity::getMaterialCode, materialCode).list();
            if (CollectionUtils.isNotEmpty(materialEntityList)) {
                queryWrapper.and(
                        wrapper -> wrapper.in(PackageSchemeEntity::getSchemeCode, materialEntityList.stream().map(PackageSchemeMaterialEntity::getSchemeCode).collect(Collectors.toList()))
                                .or(o -> o.eq(PackageSchemeEntity::getIsCommon, true)).or(o -> o.eq(PackageSchemeEntity::getMaterialCode, materialCode))
                );
            } else {
                queryWrapper.and(
                        wrapper -> wrapper.eq(PackageSchemeEntity::getIsCommon, true).or(o -> o.eq(PackageSchemeEntity::getMaterialCode, materialCode))
                );
            }
        }
        // 使用物料条件查询，被包装物料
        MaterialSkuEntitySelectDTO skuSelectDTO = MaterialSkuEntitySelectDTO.builder().materialFields(dto.getMaterialFields())
                .materialSkus(dto.getMaterialSkus()).build();
        MaterialService materialService = SpringUtil.getBean(MaterialService.class);
        MaterialSkuDTO skuDTO = materialService.codesAndSkuIdsByMaterialFields(skuSelectDTO);
        if (skuDTO.getUseConditions()) {
            List<String> materialCodes = skuDTO.getMaterialCodes();
            List<Integer> skuIds = skuDTO.getSkuIds();
            if (CollectionUtils.isEmpty(materialCodes) && CollectionUtils.isEmpty(skuIds)) {
                queryWrapper.isNull(PackageSchemeEntity::getId);
            } else {
                queryWrapper.in(!CollectionUtils.isEmpty(materialCodes), PackageSchemeEntity::getMaterialCode, materialCodes);
            }
        }
        // 时间过滤
        if (StringUtils.isNotEmpty(dto.getCreateTimeStart()) && StringUtils.isNotEmpty(dto.getCreateTimeEnd())) {
            queryWrapper.between(PackageSchemeEntity::getCreateTime, dto.getCreateTimeStart(), dto.getCreateTimeEnd());
        }
        if (StringUtils.isNotEmpty(dto.getUpdateTimeStart()) && StringUtils.isNotEmpty(dto.getUpdateTimeEnd())) {
            queryWrapper.between(PackageSchemeEntity::getUpdateTime, dto.getUpdateTimeStart(), dto.getUpdateTimeEnd());
        }
        // 层级过滤
        if (dto.getPackageLevel() != null) {
            List<PackageLevelEntity> list = packageLevelService.lambdaQuery().select(PackageLevelEntity::getSchemeCode)
                    .eq(PackageLevelEntity::getLevel, dto.getPackageLevel()).list();
            if (CollectionUtils.isEmpty(list)) {
                return new Page<>();
            }
            List<String> schemeCodes = list.stream().map(PackageLevelEntity::getSchemeCode).collect(Collectors.toList());
            queryWrapper.in(PackageSchemeEntity::getSchemeCode, schemeCodes);
        }
        queryWrapper.orderByDesc(PackageSchemeEntity::getCreateTime)
                .orderByDesc(PackageSchemeEntity::getId);

        if (dto.getCurrent() != null && dto.getSize() != null) {
            page = this.page(new Page<>(dto.getCurrent(), dto.getSize()), queryWrapper);
        } else {
            List<PackageSchemeEntity> list = this.list(queryWrapper);
            page.setRecords(list).setCurrent(1).setSize(list.size());
        }
        showName(page.getRecords());
        return page;
    }

    private void showName(List<PackageSchemeEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return;
        }
        Set<String> usernameSet = records.stream().map(PackageSchemeEntity::getCreateBy).filter(Objects::nonNull).collect(Collectors.toSet());
        usernameSet.addAll(records.stream().map(PackageSchemeEntity::getUpdateBy).filter(Objects::nonNull).collect(Collectors.toSet()));
        Map<String, String> nickNames = sysUserService.getUserNameNickMap(new ArrayList<>(usernameSet));
        // 物料
        Set<String> materialCodes = records.stream().map(PackageSchemeEntity::getMaterialCode).filter(StringUtils::isNotBlank).collect(Collectors.toSet());
        Map<String, MaterialEntity> materialEntityMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(materialCodes)) {
            QueryWrapper<MaterialEntity> wrapper = new QueryWrapper<>();
            wrapper.lambda().in(MaterialEntity::getCode, materialCodes);
            materialEntityMap = materialMapper.selectList(wrapper).stream().collect(Collectors.toMap(MaterialEntity::getCode, v -> v));
        }
        // 批量分组
        List<String> schemeCodes = records.stream().map(PackageSchemeEntity::getSchemeCode).collect(Collectors.toList());
        Map<String, List<PackageLevelEntity>> schemeLevelMap = packageLevelService.getLevels(schemeCodes)
                .stream().collect(Collectors.groupingBy(PackageLevelEntity::getSchemeCode));
        for (PackageSchemeEntity record : records) {
            record.setMaterialFields(materialEntityMap.get(record.getMaterialCode()));
            List<PackageLevelEntity> packageLevelEntities = schemeLevelMap.getOrDefault(record.getSchemeCode(), Collections.emptyList());
            // 根据层级和ID排序
            packageLevelEntities.sort(Comparator.comparing(PackageLevelEntity::getLevel).thenComparing(PackageLevelEntity::getId));
            Integer packageLevel = packageLevelEntities.get(packageLevelEntities.size() - 1).getLevel();
            record.setPackageLevel(packageLevel);
            record.setPackageLevelEntities(packageLevelEntities);
            record.setStateName(PackageSchemeStateEnum.getNameByCode(record.getState()));
            record.setUpdateByName(nickNames.get(record.getUpdateBy()));
            record.setCreateByName(nickNames.get(record.getCreateBy()));
            //设置适用物料
            Map<String, List<PackageSchemeMaterialEntity>> schemeMaterialMap = packageSchemeMaterialService.getMaterials(schemeCodes)
                    .stream().collect(Collectors.groupingBy(PackageSchemeMaterialEntity::getSchemeCode));
            record.setPackageSchemeMaterialEntities(schemeMaterialMap.getOrDefault(record.getSchemeCode(), Collections.emptyList()));
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public PackageSchemeEntity addEntity(PackageSchemeEntity entity) {
        // 包装方案编码生成逻辑调整
        if (Objects.nonNull(entity.getNumberRuleId())) {
            // 有numberRuleId时，使用编码规则生成编码
            RuleSeqDTO.RuleSeqDTOBuilder ruleSeqBuilder = RuleSeqDTO.builder().id(entity.getNumberRuleId());

            // 如果传入了编码，将其作为人工输入信息
            if (StringUtils.isNotBlank(entity.getSchemeCode())) {
                Map<String, String> numberMap = new HashMap<>();
                numberMap.put(RulePrefixEnum.ARTIFICIAL_TYPE.getCode(), entity.getSchemeCode());
                ruleSeqBuilder.numberMap(numberMap);
            }

            // 使用工具类创建重复检查函数并生成唯一编码
            String uniqueCode = CodeDuplicateCheckUtil.generateUniqueCode(ruleSeqBuilder.build(), this, PackageSchemeEntity::getSchemeCode);
            entity.setSchemeCode(uniqueCode);
        } else {
            // 没有numberRuleId的情况
            if (StringUtils.isBlank(entity.getSchemeCode())) {
                // 传入的编码为空且没有numberRuleId，抛出异常
                throw new ResponseException(RespCodeEnum.NEED_NUMBER_RULE);
            } else {
                // 传入的编码有值但没有numberRuleId，直接使用传入的编码作为最终值
                // 检查重复
                LambdaQueryWrapper<PackageSchemeEntity> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(PackageSchemeEntity::getSchemeCode, entity.getSchemeCode());
                long count = this.count(queryWrapper);
                if (count >= 1) {
                    throw new ResponseException("方案编码重复");
                }
            }
        }
        entity.setId(null);
        entity.setCreateTime(new Date());
        if (entity.getState() == null) {
            entity.setState(PackageSchemeStateEnum.CREATE.getCode());
        }
        List<PackageLevelEntity> packageLevelEntities = entity.getPackageLevelEntities();
        // 新增层级
        packageLevelService.add(packageLevelEntities, entity);
        //新增适用物料
        List<PackageSchemeMaterialEntity> materialEntityList = entity.getPackageSchemeMaterialEntities();
        if (CollectionUtils.isNotEmpty(materialEntityList)) {
            for (PackageSchemeMaterialEntity packageSchemeMaterialEntity : materialEntityList) {
                packageSchemeMaterialEntity.setSchemeCode(entity.getSchemeCode());
                packageSchemeMaterialEntity.setSchemeName(entity.getSchemeName());
                packageSchemeMaterialEntity.setId(null);
            }
            packageSchemeMaterialService.saveBatch(materialEntityList);
        }
        this.save(entity);
        return entity;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean updateEntity(PackageSchemeEntity entity) {
        List<PackageLevelEntity> packageLevelEntities = entity.getPackageLevelEntities();
        entity.setUpdateTime(new Date());
        // 更新层级
        packageLevelService.lambdaUpdate().eq(PackageLevelEntity::getSchemeCode, entity.getSchemeCode()).remove();
        packageLevelService.add(packageLevelEntities, entity);
        //更新关联物料
        List<PackageSchemeMaterialEntity> materialEntityList = entity.getPackageSchemeMaterialEntities();
        packageSchemeMaterialService.lambdaUpdate().eq(PackageSchemeMaterialEntity::getSchemeCode, entity.getSchemeCode())
                .remove();
        if (CollectionUtils.isNotEmpty(materialEntityList)) {
            for (PackageSchemeMaterialEntity packageSchemeMaterialEntity : materialEntityList) {
                packageSchemeMaterialEntity.setSchemeCode(entity.getSchemeCode());
                packageSchemeMaterialEntity.setSchemeName(entity.getSchemeName());
                packageSchemeMaterialEntity.setId(null);
            }
            packageSchemeMaterialService.saveBatch(materialEntityList);
        }
        return this.updateById(entity);
    }

    @Override
    public PackageSchemeEntity getDetailById(Integer id) {
        PackageSchemeEntity entity = this.getById(id);
        if (entity != null) {
            ArrayList<PackageSchemeEntity> list = new ArrayList<>();
            list.add(entity);
            showName(list);
        }
        return entity;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean deleteById(Integer id) {
        PackageSchemeEntity detailById = this.getDetailById(id);
        // 删除层级
        Boolean delete = packageLevelService.deleteBySchemeCode(detailById.getSchemeCode());
        //删除关联物料
        packageSchemeMaterialService.lambdaUpdate().eq(PackageSchemeMaterialEntity::getSchemeCode, detailById.getSchemeCode()).remove();
        this.removeById(id);
        return this.removeById(id) && delete;
    }


    @Override
    public List<PackageSchemeRelateDataDTO> dataImpactAnalysis(String code) {
        List<PackageSchemeRelateDataDTO> relateDataDTOS = new ArrayList<>();
        // 包装方案关联的生产订单
        ProductOrderSelectOpenDTO productOrderSelectOpenDTO = ProductOrderSelectOpenDTO.builder()
                .packageSchemeCode(code).states("1,2,3").build();
        List<ProductOrderEntity> productOrderEntities = extProductOrderInterface.getPage(productOrderSelectOpenDTO).getRecords();
        if (CollectionUtils.isNotEmpty(productOrderEntities)) {
            for (ProductOrderEntity productOrderEntity : productOrderEntities) {
                PackageSchemeRelateDataDTO dataDTO = PackageSchemeRelateDataDTO.builder()
                        .number(productOrderEntity.getProductOrderNumber())
                        .state(productOrderEntity.getState())
                        .stateName(OrderStateEnum.getNameByCode(productOrderEntity.getState()))
                        .type("生产订单")
                        .build();
                relateDataDTOS.add(dataDTO);
            }
        }
        // 包装方案关联的销售订单
        SaleOrderSelectOpenDTO build = SaleOrderSelectOpenDTO.builder().states("1,2,3").packageSchemeCode(code).build();
        List<SaleOrderVO> saleOrderVOS = extSaleOrderInterface.getPage(build).getRecords();
        if (CollectionUtils.isNotEmpty(saleOrderVOS)) {
            for (SaleOrderVO saleOrderVO : saleOrderVOS) {
                PackageSchemeRelateDataDTO dataDTO = PackageSchemeRelateDataDTO.builder()
                        .number(saleOrderVO.getSaleOrderNumber())
                        .state(saleOrderVO.getState())
                        .stateName(OrderStateEnum.getNameByCode(saleOrderVO.getState()))
                        .type("销售订单")
                        .build();
                relateDataDTOS.add(dataDTO);
            }
        }
        // 包装方案关联的生产工单
        LambdaQueryWrapper<WorkOrderEntity> workOrderQW = new LambdaQueryWrapper<>();
        workOrderQW.eq(WorkOrderEntity::getPackageSchemeCode, code)
                .in(WorkOrderEntity::getState, 1, 2, 3, 4, 5);
        List<WorkOrderEntity> workOrderEntities = workOrderMapper.selectList(workOrderQW);
        if (CollectionUtils.isNotEmpty(workOrderEntities)) {
            for (WorkOrderEntity workOrderEntity : workOrderEntities) {
                PackageSchemeRelateDataDTO dataDTO = PackageSchemeRelateDataDTO.builder()
                        .number(workOrderEntity.getWorkOrderNumber())
                        .state(workOrderEntity.getState())
                        .stateName(WorkOrderStateEnum.getNameByCode(workOrderEntity.getState()))
                        .type("生产工单")
                        .build();
                relateDataDTOS.add(dataDTO);
            }
        }
        // 包装方案关联的包装工单
        LambdaQueryWrapper<PackageOrderEntity> packageOrderQW = new LambdaQueryWrapper<>();
        packageOrderQW.eq(PackageOrderEntity::getPackageSchemeCode, code)
                .in(PackageOrderEntity::getState, 1, 2, 3, 4, 5);
        List<PackageOrderEntity> packageOrderEntities = packageOrderMapper.selectList(packageOrderQW);
        if (CollectionUtils.isNotEmpty(packageOrderEntities)) {
            for (PackageOrderEntity packageOrderEntity : packageOrderEntities) {
                PackageSchemeRelateDataDTO dataDTO = PackageSchemeRelateDataDTO.builder()
                        .number(packageOrderEntity.getPackageOrderNumber())
                        .state(packageOrderEntity.getState())
                        .stateName(PackageOrderStateEnum.getNameByCode(packageOrderEntity.getState()))
                        .type("包装工单")
                        .build();
                relateDataDTOS.add(dataDTO);
            }
        }
        //包装方案关联的物料
        LambdaQueryWrapper<MaterialEntity> materialQW = new LambdaQueryWrapper<>();
        materialQW.eq(MaterialEntity::getPackageSchemeCode, code)
                .in(MaterialEntity::getState, 1, 2);
        List<MaterialEntity> materialEntities = materialMapper.selectList(materialQW);
        if (CollectionUtils.isNotEmpty(materialEntities)) {
            for (MaterialEntity materialEntity : materialEntities) {
                PackageSchemeRelateDataDTO dataDTO = PackageSchemeRelateDataDTO.builder()
                        .number(materialEntity.getCode())
                        .state(materialEntity.getState())
                        .stateName(MaterialStateEnum.getNameByCode(materialEntity.getState()))
                        .type("物料")
                        .build();
                relateDataDTOS.add(dataDTO);
            }
        }
        return relateDataDTOS.stream().distinct().collect(Collectors.toList());
    }

    @Override
    public PackageSchemeEntity getDetailByCode(String code) {
        if (StringUtils.isEmpty(code)) {
            return null;
        }
        PackageSchemeEntity packageSchemeEntity = this.lambdaQuery().eq(PackageSchemeEntity::getSchemeCode, code).one();
        if (Objects.isNull(packageSchemeEntity)) {
            return null;
        }
        showName(Stream.of(packageSchemeEntity).collect(Collectors.toList()));
        return packageSchemeEntity;
    }

    @Override
    public List<PackageSchemeEntity> getDetailByCodes(List<String> codes) {
        List<PackageSchemeEntity> results = CollectionUtils.isEmpty(codes) ? Collections.emptyList() : this.lambdaQuery().in(PackageSchemeEntity::getSchemeCode, codes).list();
        if (CollectionUtils.isNotEmpty(results)) {
            showName(results);
        }
        return results;
    }
}
