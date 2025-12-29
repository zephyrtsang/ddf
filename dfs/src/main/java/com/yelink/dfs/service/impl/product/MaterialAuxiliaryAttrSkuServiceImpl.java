package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.mapper.product.MaterialAuxiliaryAttrSkuMapper;
import com.yelink.dfs.open.v2.material.dto.AuxiliaryAttrSkuQueryDTO;
import com.yelink.dfs.service.product.AuxiliaryAttrService;
import com.yelink.dfs.service.product.AuxiliaryAttrValueService;
import com.yelink.dfs.service.product.MaterialAuxiliaryAttrService;
import com.yelink.dfs.service.product.MaterialAuxiliaryAttrSkuService;
import com.yelink.dfs.service.product.SkuService;
import com.yelink.dfs.utils.SqlUtil;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.dfs.MaterialSkuAndAttrDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuInsertResDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuSelectDTO;
import com.yelink.dfscommon.entity.dfs.AuxiliaryAttrEntity;
import com.yelink.dfscommon.entity.dfs.AuxiliaryAttrValueEntity;
import com.yelink.dfscommon.entity.dfs.MaterialAuxiliaryAttrEntity;
import com.yelink.dfscommon.entity.dfs.MaterialAuxiliaryAttrSkuEntity;
import com.yelink.dfscommon.entity.dfs.SkuEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-04-14 14:20
 */
@Service
@AllArgsConstructor
@Slf4j
public class MaterialAuxiliaryAttrSkuServiceImpl extends ServiceImpl<MaterialAuxiliaryAttrSkuMapper, MaterialAuxiliaryAttrSkuEntity>
        implements MaterialAuxiliaryAttrSkuService {

    private MaterialAuxiliaryAttrService materialAuxiliaryAttrService;
    private AuxiliaryAttrService auxiliaryAttrService;
    private AuxiliaryAttrValueService auxiliaryAttrValueService;
    private SkuService skuService;

    @Override
    public List<MaterialAuxiliaryAttrSkuEntity> getAttrList(MaterialSkuAndAttrDTO skuDTO) {
        String materialCode = skuDTO.getMaterialCode();
        Integer skuId = skuDTO.getSkuId();
        // skuId不为空，则查询物料sku关系表；为空，则查询物料特征参数关联表
        if (skuId != null && !Constants.SKU_ID_DEFAULT_VAL.equals(skuId)) {
            return this.lambdaQuery().eq(MaterialAuxiliaryAttrSkuEntity::getMaterialCode, materialCode)
                    .eq(MaterialAuxiliaryAttrSkuEntity::getSkuId, skuId)
                    .list();
        }
        List<MaterialAuxiliaryAttrEntity> list = materialAuxiliaryAttrService.lambdaQuery()
                .eq(MaterialAuxiliaryAttrEntity::getMaterialCode, materialCode)
                .list();
        return JacksonUtil.convertArray(list, MaterialAuxiliaryAttrSkuEntity.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MaterialSkuInsertResDTO add(List<MaterialAuxiliaryAttrSkuEntity> list, String username) {
        MaterialAuxiliaryAttrSkuEntity materialSkuEntity = list.get(0);
        String materialCode = materialSkuEntity.getMaterialCode();
        Date now = new Date();
        // 特征参数顺序map，根据ID排序
        Map<String, Integer> auxiliaryAttrMap = auxiliaryAttrService.lambdaQuery().list()
                .stream().collect(Collectors.toMap(AuxiliaryAttrEntity::getAuxiliaryAttrCode, AuxiliaryAttrEntity::getId));
        list.sort(Comparator.comparingInt(o -> auxiliaryAttrMap.get(o.getAuxiliaryAttrCode())));
        // 拼接生成sku
        String skuCode = list.stream().map(MaterialAuxiliaryAttrSkuEntity::getValueCode).collect(Collectors.joining(Constants.SPOT));
        String skuName = list.stream().map(MaterialAuxiliaryAttrSkuEntity::getValueName).collect(Collectors.joining(Constants.SPOT));
        boolean isSave = true;
        Integer skuId = null;
        // 判断sku是否已存在
        SkuEntity one = skuService.lambdaQuery().eq(SkuEntity::getSkuCode, skuCode).one();
        if (one != null) {
            skuId = one.getSkuId();
            Long count = this.lambdaQuery().eq(MaterialAuxiliaryAttrSkuEntity::getSkuId, skuId)
                    .eq(MaterialAuxiliaryAttrSkuEntity::getMaterialCode, materialCode).count();
            if (count > 0) {
                isSave = false;
            }
        } else {
            // 不存在则添加
            SkuEntity skuEntity = SkuEntity.builder().skuCode(skuCode).skuName(skuName).build();
            skuService.save(skuEntity);
            skuId = skuEntity.getSkuId();
        }
        if (isSave) {
            Integer finalSkuId = skuId;
            list.forEach(o -> {
                o.setId(null);
                o.setSkuId(finalSkuId);
                o.setSkuCode(skuCode);
                o.setSkuName(skuName);
                o.setCreateBy(username);
                o.setCreateTime(now);
            });
            this.saveBatch(list);
        }
        return MaterialSkuInsertResDTO.builder().materialCode(materialCode).skuId(skuId)
                .skuCode(skuCode).skuName(skuName).build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MaterialSkuInsertResDTO add(String materialCode, Set<String> attrValueNames, String username) {
        //判断新增物料特征参数配置数量和物料实际参数数量是否一致
        List<MaterialAuxiliaryAttrEntity> materialAuxiliaryAttrEntities = materialAuxiliaryAttrService.lambdaQuery()
                .eq(MaterialAuxiliaryAttrEntity::getMaterialCode, materialCode)
                .list();
        if (materialAuxiliaryAttrEntities.size() != attrValueNames.size()) {
            throw new ResponseException("物料特征参数配置错误");
        }
        Map<String, String> attrCodeNameMap = materialAuxiliaryAttrEntities.stream().collect(Collectors.toMap(MaterialAuxiliaryAttrEntity::getAuxiliaryAttrCode, MaterialAuxiliaryAttrEntity::getAuxiliaryAttrName));

        //判断新增物料特征参数配置和实际参数特征值是否匹配
        List<AuxiliaryAttrValueEntity> auxiliaryAttrValueEntities = auxiliaryAttrValueService.lambdaQuery()
                .in(AuxiliaryAttrValueEntity::getAuxiliaryAttrCode, materialAuxiliaryAttrEntities.stream().map(MaterialAuxiliaryAttrEntity::getAuxiliaryAttrCode).collect(Collectors.toList()))
                .list();

        Map<String, AuxiliaryAttrValueEntity> map = auxiliaryAttrValueEntities.stream().collect(Collectors.toMap(AuxiliaryAttrValueEntity::getValueName, v -> v));

        Set<String> sysValueName = map.keySet();
        List<String> result = new ArrayList<>();
        result.addAll(attrValueNames);
        result.removeAll(sysValueName);
        if (!result.isEmpty()) {
            throw new ResponseException("物料特征参数配置错误");
        }
        List<MaterialAuxiliaryAttrSkuEntity> list = new ArrayList<>();
        for (String attrValueName : attrValueNames) {
            AuxiliaryAttrValueEntity auxiliaryAttrValueEntity = map.get(attrValueName);
            list.add(MaterialAuxiliaryAttrSkuEntity.builder()
                    .createBy(username)
                    .createTime(new Date())
                    .materialCode(materialCode)
                    .auxiliaryAttrCode(auxiliaryAttrValueEntity.getAuxiliaryAttrCode())
                    .auxiliaryAttrName(attrCodeNameMap.get(auxiliaryAttrValueEntity.getAuxiliaryAttrCode()))
                    .valueCode(auxiliaryAttrValueEntity.getValueCode())
                    .valueName(auxiliaryAttrValueEntity.getValueName())
                    .build());
        }
        return this.add(list, username);
    }
    @Transactional(rollbackFor = Exception.class)
    public MaterialSkuInsertResDTO add(String materialCode, List<String> attrValueNames, String username) {
        //判断新增物料特征参数配置数量和物料实际参数数量是否一致
        List<MaterialAuxiliaryAttrEntity> materialAuxiliaryAttrs = materialAuxiliaryAttrService.lambdaQuery()
                .eq(MaterialAuxiliaryAttrEntity::getMaterialCode, materialCode)
                .list();
        if (CollectionUtils.isEmpty(materialAuxiliaryAttrs)) {
            throw new ResponseException("该物料没有可配置的特征参数");
        }
        if (materialAuxiliaryAttrs.size() != attrValueNames.size()) {
            throw new ResponseException("物料特征参数个数不正确");
        }
        // 按照id顺序的特征code
        List<String> attrCodes = materialAuxiliaryAttrs.stream().map(MaterialAuxiliaryAttrEntity::getAuxiliaryAttrCode).collect(Collectors.toList());
        // 特征参数 - 特征值列表 Map
        List<AuxiliaryAttrValueEntity> allAuxiliaryAttrValues = auxiliaryAttrValueService.lambdaQuery()
                .in(AuxiliaryAttrValueEntity::getAuxiliaryAttrCode, attrCodes)
                .list();
        Map<String, List<AuxiliaryAttrValueEntity>> attrCodeValuesGroup = allAuxiliaryAttrValues.stream().collect(Collectors.groupingBy(AuxiliaryAttrValueEntity::getAuxiliaryAttrCode));
        // 特征参数编码-名称 映射表
        Map<String, String> attrCodeNameMap = materialAuxiliaryAttrs.stream().collect(Collectors.toMap(MaterialAuxiliaryAttrEntity::getAuxiliaryAttrCode, MaterialAuxiliaryAttrEntity::getAuxiliaryAttrName));
        Date now = new Date();
        List<MaterialAuxiliaryAttrSkuEntity> list = new ArrayList<>();
        for (String attrValueName : attrValueNames) {
            // 考虑到不同特征参数会存在相同的特征值, 这里优先按照特征参数创建的顺序去匹配
            AuxiliaryAttrValueEntity auxiliaryAttrValue = null;
            for (String attrCode : attrCodes) {
                // 某个参数下的完整特征值列表
                List<AuxiliaryAttrValueEntity> auxiliaryAttrValues = attrCodeValuesGroup.get(attrCode);
                Map<String, AuxiliaryAttrValueEntity> valueNameMap = auxiliaryAttrValues.stream().collect(Collectors.toMap(AuxiliaryAttrValueEntity::getValueName, Function.identity()));
                auxiliaryAttrValue = valueNameMap.get(attrValueName);
                // 匹配到了
                if(auxiliaryAttrValue != null) {
                    break;
                }
            }
            // 最终没找到
            if(auxiliaryAttrValue == null) {
                throw new ResponseException(String.format("特征值: [%s]匹配不到对应的特征参数", attrValueName));
            }
            // 移除已经匹配过的
            String attrCode = auxiliaryAttrValue.getAuxiliaryAttrCode();
            attrCodes.remove(attrCode);
            // 构建下一个方法的入参
            list.add(MaterialAuxiliaryAttrSkuEntity.builder()
                    .createBy(username)
                    .createTime(now)
                    .materialCode(materialCode)
                    .auxiliaryAttrCode(attrCode)
                    .auxiliaryAttrName(attrCodeNameMap.get(attrCode))
                    .valueCode(auxiliaryAttrValue.getValueCode())
                    .valueName(auxiliaryAttrValue.getValueName())
                    .build()
            );
        }
        return this.add(list, username);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    public MaterialSkuInsertResDTO addByNewTrans(String materialCode, List<String> attrValueNames, String username) {
        return add(materialCode, attrValueNames, username);
    }

    @Override
    public List<MaterialAuxiliaryAttrSkuEntity> selectSkuList(List<String> materialCodes, List<MaterialSkuSelectDTO> auxiliaryAttrs, Integer skuConditionSize) {
        return this.baseMapper.selectSkuList(materialCodes, auxiliaryAttrs, skuConditionSize);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncSku(List<MaterialAuxiliaryAttrSkuEntity> list) {
        List<SkuEntity> skuEntities = JacksonUtil.convertArray(list, SkuEntity.class);
        //对SKUID去重
        skuEntities = skuEntities.stream().collect(Collectors.collectingAndThen(Collectors.toCollection(
                () -> new TreeSet<>(Comparator.comparing(SkuEntity::getSkuId))), ArrayList::new));

        // 特征参数顺序map，根据ID排序
        Map<String, Integer> auxiliaryAttrMap = auxiliaryAttrService.lambdaQuery()
                .in(AuxiliaryAttrEntity::getAuxiliaryAttrCode, list.stream().map(MaterialAuxiliaryAttrSkuEntity::getAuxiliaryAttrCode).collect(Collectors.toList())).list()
                .stream().collect(Collectors.toMap(AuxiliaryAttrEntity::getAuxiliaryAttrCode, AuxiliaryAttrEntity::getId));

        list.sort(Comparator.comparingInt(o -> auxiliaryAttrMap.get(o.getAuxiliaryAttrCode())));
        // 拼接生成sku
        String skuCode = list.stream().map(MaterialAuxiliaryAttrSkuEntity::getValueCode).collect(Collectors.joining(Constants.SPOT));
        String skuName = list.stream().map(MaterialAuxiliaryAttrSkuEntity::getValueName).collect(Collectors.joining(Constants.SPOT));
        Iterator<SkuEntity> iterator = skuEntities.iterator();
        while (iterator.hasNext()) {
            SkuEntity skuEntity = iterator.next();
            if(CollectionUtils.isEmpty(this.skuService.getSkusByIds(new HashSet<>(Arrays.asList(skuEntity.getSkuId()))))) {
                skuEntity.setSkuCode(skuCode);
                skuEntity.setSkuName(skuName);
            }else{
                iterator.remove();
            }
        }
        if(!CollectionUtils.isEmpty(skuEntities)) {
            skuService.saveBatch(skuEntities);
        }
        Date now = new Date();
        list.forEach(o -> {
            o.setId(null);
            o.setSkuCode(skuCode);
            o.setSkuName(skuName);
            o.setCreateTime(now);
        });
        this.saveBatch(list);
    }

    @Override
    public Page<MaterialAuxiliaryAttrSkuEntity> getAttrList2(AuxiliaryAttrSkuQueryDTO dto) {
        String sql = SqlUtil.getSql(dto);
        Page<MaterialAuxiliaryAttrSkuEntity> page = this.baseMapper.getList(sql, dto.getPage());
        return page;
    }

}
