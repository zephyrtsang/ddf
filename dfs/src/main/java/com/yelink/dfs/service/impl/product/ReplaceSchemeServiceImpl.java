package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.product.MaterialReplaceStrategyEnum;
import com.yelink.dfs.constant.product.ReplaceSchemeStateEnum;
import com.yelink.dfs.constant.rule.RulePrefixEnum;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.ReplaceBomMaterialEntity;
import com.yelink.dfs.entity.product.ReplaceSchemeEntity;
import com.yelink.dfs.entity.product.ReplaceSchemeMaterialEntity;
import com.yelink.dfs.entity.product.dto.MaterialSkuEntitySelectDTO;
import com.yelink.dfs.entity.product.dto.ReplaceSchemeSelectDTO;
import com.yelink.dfs.entity.product.vo.ReplaceSchemeExcelVO;
import com.yelink.dfs.entity.product.vo.ReplaceSchemeReplaceMaterialExcelVO;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.product.ReplaceSchemeMapper;
import com.yelink.dfs.service.approve.config.ApproveConfigService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.product.ReplaceBomMaterialService;
import com.yelink.dfs.service.product.ReplaceSchemeMaterialService;
import com.yelink.dfs.service.product.ReplaceSchemeService;
import com.yelink.dfs.service.product.SkuService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.CodeDuplicateCheckUtil;
import com.yelink.dfscommon.api.wms.StockInventoryDetailInterface;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.ams.ShowTypeEnum;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.dfscommon.constant.approve.config.ApproveModuleEnum;
import com.yelink.dfscommon.dto.ApproveBatchDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuDTO;
import com.yelink.dfscommon.dto.dfs.RuleSeqDTO;
import com.yelink.dfscommon.dto.wms.StockInventorySelectDTO;
import com.yelink.dfscommon.entity.dfs.SkuEntity;
import com.yelink.dfscommon.entity.wms.StockInventoryDetailEntity;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.FieldUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author shenzm
 * @Date 2022-09-21 10:40
 */
@Slf4j
@Service
public class ReplaceSchemeServiceImpl extends ServiceImpl<ReplaceSchemeMapper, ReplaceSchemeEntity> implements ReplaceSchemeService {

    @Resource
    private MaterialService materialService;
    @Resource
    private SysUserService sysUserService;
    @Resource
    private ReplaceSchemeMaterialService replaceSchemeMaterialService;
    @Resource
    private ApproveConfigService approveConfigService;
    @Resource
    private SkuService skuService;
    @Resource
    private ReplaceBomMaterialService replaceBomMaterialService;
    @Resource
    private StockInventoryDetailInterface stockInventoryDetailInterface;
    @Resource
    private ReplaceSchemeServiceImpl replaceSchemeService;


    @Override
    public Page<ReplaceSchemeEntity> getList(ReplaceSchemeSelectDTO selectDTO) {
        int current = selectDTO.getCurrent() == null ? 1 : selectDTO.getCurrent();
        int size = selectDTO.getSize() == null ? Integer.MAX_VALUE : selectDTO.getSize();

        LambdaQueryWrapper<ReplaceSchemeEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(StringUtils.isNoneBlank(selectDTO.getSchemeCode()), ReplaceSchemeEntity::getSchemeCode, selectDTO.getSchemeCode())
                .like(StringUtils.isNoneBlank(selectDTO.getSchemeName()), ReplaceSchemeEntity::getSchemeName, selectDTO.getSchemeName())
                .eq(StringUtils.isNoneBlank(selectDTO.getReplaceStrategy()), ReplaceSchemeEntity::getReplaceStrategy, selectDTO.getReplaceStrategy())
                .eq(Objects.nonNull(selectDTO.getSkuId()), ReplaceSchemeEntity::getSkuId, selectDTO.getSkuId())
                .eq(StringUtils.isNoneBlank(selectDTO.getMainMaterialCode()), ReplaceSchemeEntity::getMainMaterialCode, selectDTO.getMainMaterialCode())
        ;
        // 审批状态
        if (StringUtils.isNotBlank(selectDTO.getApprovalStatuses())) {
            List<Integer> approvalStatus = Arrays.stream(selectDTO.getApprovalStatuses().split(Constants.SEP)).map(Integer::valueOf).collect(Collectors.toList());
            wrapper.in(ReplaceSchemeEntity::getApprovalStatus, approvalStatus);
        }
        // 审批人
        if (StringUtils.isNotBlank(selectDTO.getApprover())) {
            wrapper.in(ReplaceSchemeEntity::getApprover, Arrays.asList(selectDTO.getApprover().split(Constants.SEP)));
        }
        // 实际审批人
        if (StringUtils.isNotBlank(selectDTO.getActualApprover())) {
            wrapper.in(ReplaceSchemeEntity::getActualApprover, Arrays.asList(selectDTO.getActualApprover().split(Constants.SEP)));
        }
        // 状态
        if (StringUtils.isNotBlank(selectDTO.getState())) {
            List<Integer> states = Arrays.stream(selectDTO.getState().split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
            wrapper.in(ReplaceSchemeEntity::getState, states);
        }
        //使用物料条件查询
        MaterialSkuEntitySelectDTO skuSelectDTO = MaterialSkuEntitySelectDTO.builder().materialFields(selectDTO.getMaterialFields())
                .materialSkus(selectDTO.getMaterialSkus()).build();
        MaterialSkuDTO skuDTO = materialService.codesAndSkuIdsByMaterialFields(skuSelectDTO);
        if (skuDTO.getUseConditions()) {
            List<String> materialCodes = skuDTO.getMaterialCodes();
            List<Integer> skuIds = skuDTO.getSkuIds();
            if (CollectionUtils.isEmpty(materialCodes) && CollectionUtils.isEmpty(skuIds)) {
                return new Page<>(current, size);
            }
            wrapper.in(!CollectionUtils.isEmpty(materialCodes), ReplaceSchemeEntity::getMainMaterialCode, materialCodes);
            wrapper.in(!CollectionUtils.isEmpty(skuIds), ReplaceSchemeEntity::getSkuId, skuIds);
        }

        // 替代物料条件查询
        MaterialSkuEntitySelectDTO replaceSkuSelectDTO = MaterialSkuEntitySelectDTO.builder().materialFields(selectDTO.getReplaceMaterialFields())
                .materialSkus(selectDTO.getReplaceMaterialSkus()).build();
        MaterialSkuDTO replaceSkuDTO = materialService.codesAndSkuIdsByMaterialFields(replaceSkuSelectDTO);
        Boolean useReplaceConditions = replaceSkuDTO.getUseConditions();
        List<String> replaceMaterialCodes = null;
        List<Integer> replaceSkuIds = null;
        if (useReplaceConditions) {
            replaceMaterialCodes = replaceSkuDTO.getMaterialCodes();
            replaceSkuIds = replaceSkuDTO.getSkuIds();
            if (CollectionUtils.isEmpty(replaceMaterialCodes) && CollectionUtils.isEmpty(replaceSkuIds)) {
                return new Page<>(current, size);
            }
            LambdaQueryWrapper<ReplaceSchemeMaterialEntity> replaceWrapper = new LambdaQueryWrapper<>();
            // TODO BINARY 区分大小写查询
            // replaceWrapper.in("BINARY material_code", replaceMaterialCodes);
            replaceWrapper.in(!CollectionUtils.isEmpty(replaceMaterialCodes), ReplaceSchemeMaterialEntity::getReplaceMaterialCode, replaceMaterialCodes);
            replaceWrapper.in(!CollectionUtils.isEmpty(replaceSkuIds), ReplaceSchemeMaterialEntity::getSkuId, replaceSkuIds);
            List<ReplaceSchemeMaterialEntity> replaceSchemeMaterialEntities = replaceSchemeMaterialService.list(replaceWrapper);
            if (CollectionUtils.isEmpty(replaceSchemeMaterialEntities)) {
                return new Page<>(current, size);
            }
            List<String> schemeCodes = replaceSchemeMaterialEntities.stream().map(ReplaceSchemeMaterialEntity::getSchemeCode).collect(Collectors.toList());
            wrapper.in(ReplaceSchemeEntity::getSchemeCode, schemeCodes);
        }

        Page<ReplaceSchemeEntity> page = new Page<>();
        // 按顺序创建时间倒排
        wrapper.orderByDesc(ReplaceSchemeEntity::getCreateTime)
                .orderByDesc(ReplaceSchemeEntity::getId);
        if (ShowTypeEnum.ORDER.getType().equals(selectDTO.getShowType())) {
            page = this.page(new Page<>(current, size), wrapper);
        } else if (ShowTypeEnum.MATERIAL.getType().equals(selectDTO.getShowType())) {
            // 展示替代方案及物料信息

            // 使用替代方案条件,查询全部符合条件的替代方案列表
            List<ReplaceSchemeEntity> allSchemes = this.list(wrapper);
            Map<String, ReplaceSchemeEntity> replaceSchemeEntityMap = allSchemes.stream().collect(Collectors.toMap(ReplaceSchemeEntity::getSchemeCode, o -> o));
            List<String> schemeCodeList = allSchemes.stream().map(ReplaceSchemeEntity::getSchemeCode).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(schemeCodeList)) {
                return new Page<>(current, size);
            }
            // 分页查询替代方案的物料关联表
            QueryWrapper<ReplaceSchemeMaterialEntity> replaceSchemeMaterialWrapper = new QueryWrapper<>();
            LambdaQueryWrapper<ReplaceSchemeMaterialEntity> lambda = replaceSchemeMaterialWrapper.lambda();
            lambda.in(ReplaceSchemeMaterialEntity::getSchemeCode, schemeCodeList);
            if (useReplaceConditions) {
                lambda.in(!CollectionUtils.isEmpty(replaceMaterialCodes), ReplaceSchemeMaterialEntity::getReplaceMaterialCode, replaceMaterialCodes)
                        .in(!CollectionUtils.isEmpty(replaceSkuIds), ReplaceSchemeMaterialEntity::getSkuId, replaceSkuIds);
            }
            // 条件查询
            lambda.eq(!ObjectUtils.isEmpty(selectDTO.getPriority()), ReplaceSchemeMaterialEntity::getPriority, selectDTO.getPriority());
            if (StringUtils.isNoneBlank(selectDTO.getReplaceMaterialIds())) {
                String[] replaceMaterialIds = selectDTO.getReplaceMaterialIds().split(Constant.SEP);
                List<Integer> idList = Stream.of(replaceMaterialIds).map(Integer::parseInt).collect(Collectors.toList());
                lambda.in(ReplaceSchemeMaterialEntity::getId, idList);
            }
            Page<ReplaceSchemeMaterialEntity> saleOrderMaterialPage = replaceSchemeMaterialService.page(new Page<>(current, size), lambda);
            // 查询物料拓展字段
            List<ReplaceSchemeMaterialEntity> schemeMaterialEntities = saleOrderMaterialPage.getRecords();
            if (CollectionUtils.isEmpty(schemeMaterialEntities)) {
                return new Page<>(current, size);
            }
            Set<String> codes = schemeMaterialEntities.stream().map(ReplaceSchemeMaterialEntity::getReplaceMaterialCode).collect(Collectors.toSet());
            Map<String, MaterialEntity> replaceMaterialMap = materialService.lambdaQuery()
                    .in(MaterialEntity::getCode, codes)
                    .list()
                    .stream().collect(Collectors.toMap(MaterialEntity::getCode, v -> v));
            // 查询sku信息
            Set<Integer> skuIdSet = schemeMaterialEntities.stream().map(ReplaceSchemeMaterialEntity::getSkuId).collect(Collectors.toSet());
            Map<Integer, SkuEntity> skuMap = skuService.lambdaQuery()
                    .in(SkuEntity::getSkuId, skuIdSet)
                    .list()
                    .stream().collect(Collectors.toMap(SkuEntity::getSkuId, v -> v));
            // 填充返回订单信息
            List<ReplaceSchemeEntity> resultSaleOrders = schemeMaterialEntities.stream().map(tempSchemeMaterial -> {
                ReplaceSchemeEntity replaceSchemeEntity = new ReplaceSchemeEntity();
                BeanUtils.copyProperties(replaceSchemeEntityMap.get(tempSchemeMaterial.getSchemeCode()), replaceSchemeEntity);
                MaterialEntity materialEntity = replaceMaterialMap.get(tempSchemeMaterial.getReplaceMaterialCode());
                if (materialEntity != null) {
                    materialEntity.setSkuEntity(skuMap.get(tempSchemeMaterial.getSkuId()));
                }
                tempSchemeMaterial.setMaterialFields(materialEntity);
                replaceSchemeEntity.setSchemeMaterialEntity(tempSchemeMaterial);
                // 查询物料当前库存
                List<StockInventoryDetailEntity> allHouse = JacksonUtil.getResponseArray(stockInventoryDetailInterface.getList(StockInventorySelectDTO.builder()
                        .materialCode(materialEntity.getCode())
                        .build()
                ), StockInventoryDetailEntity.class);
                double total = allHouse.stream().mapToDouble(StockInventoryDetailEntity::getStockLocationQuantity).sum();
                tempSchemeMaterial.setStockQuantity(total);
                return replaceSchemeEntity;
            }).collect(Collectors.toList());

            page = new Page<>(current, size, saleOrderMaterialPage.getTotal());
            page.setRecords(resultSaleOrders);
        }
        // 获取中文名称
        showName(page.getRecords());
        return page;
    }

    @Override
    public void add(ReplaceSchemeEntity entity, String username) {
        // 替代方案编码生成逻辑调整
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
            String uniqueCode = CodeDuplicateCheckUtil.generateUniqueCode(ruleSeqBuilder.build(), this, ReplaceSchemeEntity::getSchemeCode);
            entity.setSchemeCode(uniqueCode);
        } else {
            // 没有numberRuleId的情况
            if (StringUtils.isBlank(entity.getSchemeCode())) {
                // 传入的编码为空且没有numberRuleId，抛出异常
                throw new ResponseException(RespCodeEnum.NEED_NUMBER_RULE);
            } else {
                // 传入的编码有值但没有numberRuleId，直接使用传入的编码作为最终值
                // 检查重复
                Long count = this.lambdaQuery().eq(ReplaceSchemeEntity::getSchemeCode, entity.getSchemeCode()).count();
                if (count > 0) {
                    throw new ResponseException(RespCodeEnum.REPLACE_SCHEME_REPEAT);
                }
            }
        }
        //导入时会存在导入生效的数据
        if (entity.getState() == null) {
            entity.setState(ReplaceSchemeStateEnum.CREATED.getCode());
        }
        entity.setApprovalStatus(ApprovalStatusEnum.TO_BE_APPROVAL.getCode());
        entity.setCreateTime(Objects.nonNull(entity.getCreateTime()) ? entity.getCreateTime() : new Date());
        entity.setCreateBy(username);
        this.save(entity);
        // 替代物编号不能重复
        entity.getSchemeMaterialEntities().stream()
                .collect(Collectors.groupingBy(ReplaceSchemeMaterialEntity::getReplaceMaterialCode))
                .forEach((schemeCode, list) -> {
                    if (list.size() > 1) {
                        throw new ResponseException(RespCodeEnum.REPLACE_MATERIAL_REPEAT);
                    }
                });
        // 替代料不能和主物料相同
        entity.getSchemeMaterialEntities().parallelStream().forEach(schemeMaterialEntity -> {
            if (entity.getMainMaterialCode().equals(schemeMaterialEntity.getReplaceMaterialCode())) {
                throw new ResponseException(RespCodeEnum.REPLACE_MATERIAL_CAN_NOT_SAME_WITH_MAIN.fmtDes(schemeMaterialEntity.getReplaceMaterialCode()));
            }
        });
        //填充替代物料字段
        fillReplaceMaterial(entity);
        // 新增替代物
        for (ReplaceSchemeMaterialEntity schemeMaterialEntity : entity.getSchemeMaterialEntities()) {
            //id置为null避免报错
            schemeMaterialEntity.setId(null);
        }
        replaceSchemeMaterialService.saveBatch(entity.getSchemeMaterialEntities());
        //新增关联Bom,生效状态才允许关联
        if (ReplaceSchemeStateEnum.RELEASED.getCode() == entity.getState()) {
            Set<Integer> collect = entity.getSchemeMaterialEntities().stream().map(ReplaceSchemeMaterialEntity::getId).collect(Collectors.toSet());
            replaceBomMaterialService.saveRelateBom(entity.getReplaceSchemeRelateBomVOS(), collect);
        }
    }

    private void fillReplaceMaterial(ReplaceSchemeEntity entity) {
        //填充替代物料的schemeCode和默认的分子分母
        List<ReplaceSchemeMaterialEntity> schemeMaterialEntities = entity.getSchemeMaterialEntities();
        for (ReplaceSchemeMaterialEntity schemeMaterialEntity : schemeMaterialEntities) {
            schemeMaterialEntity.setSchemeCode(entity.getSchemeCode());
            if (schemeMaterialEntity.getReplaceMolecule() == null) {
                schemeMaterialEntity.setReplaceMolecule(1.0);
            }
            if (schemeMaterialEntity.getReplaceDenominator() == null) {
                schemeMaterialEntity.setReplaceDenominator(1.0);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ReplaceSchemeEntity entity, String username) {
        // 编号不能重复
        Long count = this.lambdaQuery().ne(ReplaceSchemeEntity::getId, entity.getId())
                .eq(ReplaceSchemeEntity::getSchemeCode, entity.getSchemeCode()).count();
        if (count > 0) {
            throw new ResponseException(RespCodeEnum.REPLACE_SCHEME_REPEAT);
        }
        entity.setUpdateBy(username);
        entity.setUpdateTime(new Date());
        this.updateById(entity);
        // 替代物编号不能重复
        entity.getSchemeMaterialEntities().stream()
                .collect(Collectors.groupingBy(ReplaceSchemeMaterialEntity::getReplaceMaterialCode))
                .forEach((schemeCode, list) -> {
                    if (list.size() > 1) {
                        throw new ResponseException(RespCodeEnum.REPLACE_MATERIAL_REPEAT);
                    }
                });
        //填充替代物料字段
        fillReplaceMaterial(entity);
        // 更新替代物,非创建转态只需更新不需要删除后再插入
        if (ReplaceSchemeStateEnum.CREATED.getCode() != entity.getState()) {
            replaceSchemeMaterialService.saveOrUpdateBatch(entity.getSchemeMaterialEntities());
        } else {
            replaceSchemeMaterialService.lambdaUpdate().eq(ReplaceSchemeMaterialEntity::getSchemeCode, entity.getSchemeCode()).remove();
            for (ReplaceSchemeMaterialEntity schemeMaterialEntity : entity.getSchemeMaterialEntities()) {
                schemeMaterialEntity.setId(null);
            }
            replaceSchemeMaterialService.saveBatch(entity.getSchemeMaterialEntities());
        }
        //新增关联Bom,生效状态才允许关联
        if (ReplaceSchemeStateEnum.RELEASED.getCode() == entity.getState()) {
            Set<Integer> collect = entity.getSchemeMaterialEntities().stream().map(ReplaceSchemeMaterialEntity::getId).collect(Collectors.toSet());
            replaceBomMaterialService.saveRelateBom(entity.getReplaceSchemeRelateBomVOS(), collect);
        }
    }

    @Override
    public void remove(Integer id) {
        ReplaceSchemeEntity schemeEntity = this.getById(id);
        // 删除替代方案
        this.lambdaUpdate().eq(ReplaceSchemeEntity::getId, id).remove();
        // 删除关联的物料
        List<ReplaceSchemeMaterialEntity> replaceMaterials = replaceSchemeMaterialService.lambdaQuery().eq(ReplaceSchemeMaterialEntity::getSchemeCode, schemeEntity.getSchemeCode()).list();
        if (!CollectionUtils.isEmpty(replaceMaterials)) {
            List<Integer> replaceMaterialIds = replaceMaterials.stream().map(ReplaceSchemeMaterialEntity::getId).collect(Collectors.toList());
            replaceBomMaterialService.lambdaUpdate().in(ReplaceBomMaterialEntity::getReplaceMaterialId, replaceMaterialIds).remove();
            replaceSchemeMaterialService.removeByIds(replaceMaterials);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void examineOrApprove(Integer approvalStatus, String approvalSuggestion, Integer id, String username) {
        if (id == null) {
            return;
        }
        ReplaceSchemeEntity entity = this.getById(id);
        if (entity == null || entity.getState() == null) {
            return;
        }
        Integer preApprovalStatus = entity.getApprovalStatus();
        if (preApprovalStatus == null) {
            preApprovalStatus = entity.getState().equals(ReplaceSchemeStateEnum.CREATED.getCode()) ?
                    ApprovalStatusEnum.TO_BE_APPROVAL.getCode() : ApprovalStatusEnum.REJECTED.getCode();
        }
        boolean toApproved = approvalStatus == ApprovalStatusEnum.APPROVED.getCode()
                && preApprovalStatus == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();

        boolean toReject = approvalStatus == ApprovalStatusEnum.REJECTED.getCode()
                && preApprovalStatus == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();
        if (toApproved || toReject) {
            LambdaUpdateWrapper<ReplaceSchemeEntity> uw = new LambdaUpdateWrapper<>();
            uw.eq(ReplaceSchemeEntity::getId, id)
                    .set(ReplaceSchemeEntity::getApprovalStatus, approvalStatus)
                    .set(ReplaceSchemeEntity::getApprovalSuggestion, approvalSuggestion)
                    .set(ReplaceSchemeEntity::getActualApprover, username)
                    .set(ReplaceSchemeEntity::getApprovalTime, new Date());
            if (toApproved) {
                uw.set(ReplaceSchemeEntity::getState, ReplaceSchemeStateEnum.RELEASED.getCode());
                entity.setState(ReplaceSchemeStateEnum.RELEASED.getCode());
            }
            this.update(uw);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveBatch(ApproveBatchDTO dto) {
        List<Integer> ids = dto.getIds();
        Integer approvalStatus = dto.getApprovalStatus();
        if (CollectionUtils.isEmpty(ids)) {
            throw new ResponseException(RespCodeEnum.APPROVE_DATA_IS_NULL);
        }
        if (approvalStatus == null) {
            throw new ResponseException(RespCodeEnum.APPROVE_STATUS_IS_NULL);
        }
        List<ReplaceSchemeEntity> entities = this.listByIds(ids);
//        List<String> approvers = entities.stream().map(ReplaceSchemeEntity::getApprover).distinct().collect(Collectors.toList());
//        approvers.remove(dto.getActualApprover());
//        if (!CollectionUtils.isEmpty(approvers)) {
//            throw new ResponseException(RespCodeEnum.CURRENT_USER_CAN_ONLY_APPROVED_HIS_OWN);
//        }
        List<ReplaceSchemeEntity> list = entities.stream().filter(o -> ReplaceSchemeStateEnum.CREATED.getCode() == o.getApprovalStatus())
                .peek(o -> {
                    if (o.getApprovalStatus() == null) {
                        o.setApprovalStatus(ApprovalStatusEnum.TO_BE_APPROVAL.getCode());
                    }
                })
                .filter(o -> o.getApprovalStatus().equals(ApprovalStatusEnum.TO_BE_APPROVAL.getCode()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        Date date = new Date();
        for (ReplaceSchemeEntity entity : list) {
            entity.setApprovalSuggestion(dto.getApprovalSuggestion());
            entity.setActualApprover(dto.getActualApprover());
            entity.setApprovalTime(date);
            boolean toApproved = approvalStatus == ApprovalStatusEnum.APPROVED.getCode()
                    && entity.getApprovalStatus() == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();
            if (toApproved) {
                entity.setState(ReplaceSchemeStateEnum.RELEASED.getCode());
            }
            entity.setApprovalStatus(approvalStatus);
        }
        replaceSchemeService.updateBatchById(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addReleasedOrder(ReplaceSchemeEntity entity, String username) {
        if (approveConfigService.getConfigByCode(ApproveModuleEnum.REPLACE_SCHEME.getCode())) {
            throw new ResponseException(RespCodeEnum.ORDER_NEED_TO_APPROVE);
        }
        this.add(entity, username);
        entity.setState(ReplaceSchemeStateEnum.RELEASED.getCode());
        entity.setApprovalStatus(ApprovalStatusEnum.APPROVED.getCode());
        replaceSchemeService.update(entity, username);
    }

    @Override
    public List<ReplaceSchemeMaterialEntity> getReplaceMaterial(String mainMaterialCode) {
        List<ReplaceSchemeEntity> mainSchemeEntities = this.lambdaQuery().eq(ReplaceSchemeEntity::getMainMaterialCode, mainMaterialCode).list();
        if (CollectionUtils.isEmpty(mainSchemeEntities)) {
            return new ArrayList<>();
        }
        List<String> schemeCodes = mainSchemeEntities.stream().map(ReplaceSchemeEntity::getSchemeCode).collect(Collectors.toList());
        return replaceSchemeMaterialService.lambdaQuery().in(ReplaceSchemeMaterialEntity::getSchemeCode, schemeCodes).list();
    }

    @Override
    public List<ReplaceSchemeEntity> getMainMaterial(String replaceMaterialCode) {
        List<ReplaceSchemeMaterialEntity> replaceMaterialEntities = replaceSchemeMaterialService.lambdaQuery().eq(ReplaceSchemeMaterialEntity::getReplaceMaterialCode, replaceMaterialCode).list();
        if (CollectionUtils.isEmpty(replaceMaterialEntities)) {
            return new ArrayList<>();
        }
        List<String> schemeCodes = replaceMaterialEntities.stream().map(ReplaceSchemeMaterialEntity::getSchemeCode).collect(Collectors.toList());
        return this.lambdaQuery().in(ReplaceSchemeEntity::getSchemeCode, schemeCodes).list();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void upsert(ReplaceSchemeEntity entity, String username) {
        ReplaceSchemeEntity one = lambdaQuery().eq(ReplaceSchemeEntity::getSchemeCode, entity.getSchemeCode()).one();
        if (one == null) {
            if (entity.getState() != null && ReplaceSchemeStateEnum.CREATED.getCode() == entity.getState()) {
                add(entity, username);
            } else {
                //新增
                replaceSchemeService.addReleasedOrder(entity, username);
            }
            return;
        }
        //更新
        //数据库的复制到传入的对象，有值不覆盖
        FieldUtil.copyValueTo(one, entity);

        //数据库中的替代物料id根据物料编码赋值到入参中
        List<ReplaceSchemeMaterialEntity> listDB = replaceSchemeMaterialService.lambdaQuery().eq(ReplaceSchemeMaterialEntity::getSchemeCode, entity.getSchemeCode()).list();
        Map<String, Integer> materialCodeIdMap = listDB.stream().collect(Collectors.toMap(ReplaceSchemeMaterialEntity::getReplaceMaterialCode, ReplaceSchemeMaterialEntity::getId));
        List<ReplaceSchemeMaterialEntity> updateReplaceMaterial = entity.getSchemeMaterialEntities();
        for (ReplaceSchemeMaterialEntity replaceSchemeMaterialEntity : updateReplaceMaterial) {
            replaceSchemeMaterialEntity.setId(materialCodeIdMap.get(replaceSchemeMaterialEntity.getReplaceMaterialCode()));
        }
        replaceSchemeService.update(entity, username);
    }

    /**
     * 获取中文名称以及关联的替代物料
     */
    private void showName(List<ReplaceSchemeEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        List<SysUserEntity> sysUserEntities = sysUserService.selectList();
        Map<String, String> nickNames = sysUserEntities.stream().collect(Collectors.toMap(SysUserEntity::getUsername, SysUserEntity::getNickname));
        Map<String, String> signatureUrlMap = sysUserService.getSignatureUrlMap(null);
        for (ReplaceSchemeEntity entity : list) {
            // 获取状态名称
            entity.setStateName(ReplaceSchemeStateEnum.getNameByCode(entity.getState()));
            // 获取替代方案中文名
            entity.setReplaceStrategyName(MaterialReplaceStrategyEnum.getNameByCode(entity.getReplaceStrategy()));
            // 获取关联替代物个数
            Long count = replaceSchemeMaterialService.lambdaQuery().eq(ReplaceSchemeMaterialEntity::getSchemeCode, entity.getSchemeCode()).count();
            entity.setReplaceMaterialRelatedCount(count);
            // 获取人名
            entity.setApprovalStatusName(ApprovalStatusEnum.getNameByCode(entity.getApprovalStatus()));
            entity.setApproverName(nickNames.get(entity.getApprover()) == null ? entity.getApprover() : nickNames.get(entity.getApprover()));
            entity.setActualApproverName(nickNames.get(entity.getActualApprover()) == null ? entity.getActualApprover() : nickNames.get(entity.getActualApprover()));
            entity.setActualApproverSignatureUrl(signatureUrlMap.get(entity.getActualApprover()));
            entity.setCreateByNickname(nickNames.get(entity.getCreateBy()) == null ? entity.getCreateBy() : nickNames.get(entity.getCreateBy()));
            entity.setUpdateByNickname(nickNames.get(entity.getUpdateBy()) == null ? entity.getUpdateBy() : nickNames.get(entity.getUpdateBy()));
            //获取物料
            entity.setMaterialFields(materialService.getEntityByCodeAndSkuId(entity.getMainMaterialCode(), entity.getSkuId()));
        }
    }

    @Override
    public void export(HttpServletResponse response, ReplaceSchemeSelectDTO dto) throws IOException {
        List<ReplaceSchemeEntity> records = getList(dto).getRecords();
        if (ShowTypeEnum.ORDER.getType().equals(dto.getShowType())) {
            List<ReplaceSchemeExcelVO> excelVOList = records.stream().map(ReplaceSchemeExcelVO::covert).collect(Collectors.toList());
            EasyExcelUtil.export(response, "替代方案导出", "替代方案", excelVOList, ReplaceSchemeExcelVO.class);
        } else {
            List<ReplaceSchemeReplaceMaterialExcelVO> excelVOList = records.stream().map(ReplaceSchemeReplaceMaterialExcelVO::covert).collect(Collectors.toList());
            EasyExcelUtil.export(response, "替代方案导出", "替代方案物料", excelVOList, ReplaceSchemeReplaceMaterialExcelVO.class);
        }
    }
}
