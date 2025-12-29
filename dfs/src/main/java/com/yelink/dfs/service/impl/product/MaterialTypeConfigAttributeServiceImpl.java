package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.product.dto.MaterialAttributeSelectDTO;
import com.yelink.dfs.mapper.product.MaterialTypeConfigAttributeMapper;
import com.yelink.dfs.service.product.MaterialAttributeService;
import com.yelink.dfs.service.product.MaterialTypeConfigAttributeService;
import com.yelink.dfscommon.entity.dfs.MaterialAttributeEntity;
import com.yelink.dfscommon.entity.dfs.MaterialTypeConfigAttributeEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-07-19 16:35
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class MaterialTypeConfigAttributeServiceImpl extends ServiceImpl<MaterialTypeConfigAttributeMapper, MaterialTypeConfigAttributeEntity> implements MaterialTypeConfigAttributeService {

    private final MaterialAttributeService materialAttributeService;

    @Override
    public void saveMaterialTypeAttributeConfig(Integer materialTypeId, String materialTypeName, String userName, List<MaterialTypeConfigAttributeEntity> materialTypeConfigAttributeEntityList) {
        if (materialTypeConfigAttributeEntityList == null) {
            //为null不更新
            return;
        }
        // 删除旧数据
        this.lambdaUpdate().eq(MaterialTypeConfigAttributeEntity::getMaterialTypeId, materialTypeId).remove();
        if (CollectionUtils.isEmpty(materialTypeConfigAttributeEntityList)) {
            return;
        }
        Date date = new Date();
        for (MaterialTypeConfigAttributeEntity entity : materialTypeConfigAttributeEntityList) {
            entity.setId(null);
            entity.setMaterialTypeId(materialTypeId);
            entity.setMaterialTypeName(materialTypeName);
            entity.setCreateBy(userName);
            entity.setCreateTime(date);
            entity.setUpdateBy(userName);
            entity.setUpdateTime(date);
        }
        // 保存新数据
        this.saveBatch(materialTypeConfigAttributeEntityList);
    }

    @Override
    public List<MaterialTypeConfigAttributeEntity> getList(Integer materialTypeId) {
        List<MaterialTypeConfigAttributeEntity> list = this.lambdaQuery().eq(MaterialTypeConfigAttributeEntity::getMaterialTypeId, materialTypeId).list();
        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList<>();
        }
        // 查询物料属性
        List<String> attributeCodes = list.stream().map(MaterialTypeConfigAttributeEntity::getAttributeCode).collect(Collectors.toList());
        MaterialAttributeSelectDTO attributeSelectDTO = MaterialAttributeSelectDTO.builder().attributeCodeList(attributeCodes).build();
        Map<String, MaterialAttributeEntity> attributeEntityMap = materialAttributeService.getList(attributeSelectDTO).getRecords()
                .stream().collect(Collectors.toMap(MaterialAttributeEntity::getAttributeCode, v -> v));
        for (MaterialTypeConfigAttributeEntity entity : list) {
            MaterialAttributeEntity attributeEntity = attributeEntityMap.get(entity.getAttributeCode());
            entity.setAttributeName(attributeEntity.getAttributeName());
            entity.setUnit(attributeEntity.getUnit());
            entity.setDescription(attributeEntity.getDescription());
            entity.setDataType(attributeEntity.getDataType());
            entity.setDataTypeName(attributeEntity.getDataTypeName());
            entity.setInputType(attributeEntity.getInputType());
            entity.setInputTypeName(attributeEntity.getInputTypeName());
            entity.setParentCode(attributeEntity.getParentCode());
            entity.setParentName(attributeEntity.getParentName());
            entity.setFullParentCode(attributeEntity.getFullParentCode());
            entity.setFullParentName(attributeEntity.getFullParentName());
        }
        return list;
    }

}
