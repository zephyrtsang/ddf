package com.yelink.dfs.service.impl.code;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.code.ProductFlowCodeExtendEntity;
import com.yelink.dfs.mapper.code.ProductFlowCodeExtendMapper;
import com.yelink.dfs.service.code.ProductFlowCodeExtendService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author Generated
 * @Description 条码扩展表服务实现类
 * @Date 2024
 */
@Service
public class ProductFlowCodeExtendServiceImpl extends ServiceImpl<ProductFlowCodeExtendMapper, ProductFlowCodeExtendEntity> implements ProductFlowCodeExtendService {

    @Override
    public void save(ProductFlowCodeEntity newEntity) {
        ProductFlowCodeExtendEntity codeExtendEntity = newEntity.getCodeExtendEntity();
        if (codeExtendEntity == null) {
            codeExtendEntity = new ProductFlowCodeExtendEntity();
        }
        codeExtendEntity.setCodeId(newEntity.getId());
        codeExtendEntity.setCode(newEntity.getProductFlowCode());
        codeExtendEntity.setUpdateBy(newEntity.getCreateBy());
        codeExtendEntity.setUpdateTime(new Date());
        this.save(codeExtendEntity);
    }

    @Override
    public void setExtendEntity(List<ProductFlowCodeEntity> codeEntities) {
        if (CollectionUtils.isEmpty(codeEntities)) {
            return;
        }
        List<Integer> codeIds = codeEntities.stream().map(ProductFlowCodeEntity::getId).toList();
        Map<Integer, ProductFlowCodeExtendEntity> extendEntityMap = this.lambdaQuery().in(ProductFlowCodeExtendEntity::getCodeId, codeIds).list()
                .stream().collect(Collectors.toMap(ProductFlowCodeExtendEntity::getCodeId, v -> v));
        for (ProductFlowCodeEntity codeEntity : codeEntities) {
            ProductFlowCodeExtendEntity extendEntity = extendEntityMap.get(codeEntity.getId());
            if (extendEntity == null) {
                extendEntity = ProductFlowCodeExtendEntity.builder().codeId(codeEntity.getId()).code(codeEntity.getProductFlowCode()).innerExtendFieldOne("0").build();
            }
            codeEntity.setCodeExtendEntity(extendEntity);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveOrUpdateBatch(List<ProductFlowCodeEntity> codeEntities) {
        if (CollectionUtils.isEmpty(codeEntities)) {
            return;
        }
        List<ProductFlowCodeExtendEntity> codeExtendEntities = new ArrayList<>();
        List<String> productFlowCodes = codeEntities.stream().map(ProductFlowCodeEntity::getProductFlowCode).toList();
        // 查询已存在的id
        Map<String, Integer> extendIdMap = this.lambdaQuery().select(ProductFlowCodeExtendEntity::getId, ProductFlowCodeExtendEntity::getCode)
                .in(ProductFlowCodeExtendEntity::getCode, productFlowCodes)
                .list()
                .stream().collect(Collectors.toMap(ProductFlowCodeExtendEntity::getCode, ProductFlowCodeExtendEntity::getId));
        for (ProductFlowCodeEntity codeEntity : codeEntities) {
            ProductFlowCodeExtendEntity codeExtendEntity = codeEntity.getCodeExtendEntity();
            if (codeExtendEntity == null) {
                codeExtendEntity = new ProductFlowCodeExtendEntity();
            }
            codeExtendEntity.setId(extendIdMap.get(codeEntity.getProductFlowCode()));
            codeExtendEntity.setCodeId(codeEntity.getId());
            codeExtendEntity.setCode(codeEntity.getProductFlowCode());
            codeExtendEntity.setUpdateBy(codeEntity.getCreateBy());
            codeExtendEntity.setUpdateTime(new Date());
            codeExtendEntities.add(codeExtendEntity);
        }
        this.saveOrUpdateBatch(codeExtendEntities);
    }
}
