package com.yelink.dfs.service.impl.product;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.mapper.product.MaterialMapper;
import com.yelink.dfscommon.entity.dfs.MaterialAttributeEntity;
import com.yelink.dfscommon.entity.dfs.MaterialAttributeListEntity;
import com.yelink.dfscommon.entity.dfs.MaterialTypeConfigAttributeEntity;
import com.yelink.dfs.entity.product.dto.MaterialAttributeListDTO;
import com.yelink.dfs.entity.product.dto.MaterialAttributeListDefaultConfigDTO;
import com.yelink.dfs.entity.product.dto.MaterialAttributeSelectDTO;
import com.yelink.dfs.mapper.product.MaterialAttributeListMapper;
import com.yelink.dfs.service.product.MaterialAttributeListService;
import com.yelink.dfs.service.product.MaterialAttributeService;
import com.yelink.dfs.service.product.MaterialTypeConfigAttributeService;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-04-14 14:20
 */
@Slf4j
@Service
public class MaterialAttributeListServiceImpl extends ServiceImpl<MaterialAttributeListMapper, MaterialAttributeListEntity> implements MaterialAttributeListService {

    @Resource
    private MaterialAttributeService materialAttributeService;
    @Resource
    private MaterialTypeConfigAttributeService materialTypeConfigAttributeService;
    @Resource
    private MaterialMapper materialMapper;
    @Override
    public List<MaterialAttributeListEntity> getList(List<String> materialCodes) {
        List<MaterialAttributeListEntity> list = this.lambdaQuery()
                .in(CollectionUtils.isNotEmpty(materialCodes), MaterialAttributeListEntity::getMaterialCode, materialCodes).list();
        if (CollectionUtils.isEmpty(list)) {
            return list;
        }
        // 查询物料属性
       this.setAttributeName(list);
        return list;
    }

    /**
     * 补齐属性字段
     *
     * @param list
     */
    public void setAttributeName(List<MaterialAttributeListEntity> list) {
        // 查询物料属性
        List<String> attributeCodes = list.stream().map(MaterialAttributeListEntity::getAttributeCode).collect(Collectors.toList());
        MaterialAttributeSelectDTO attributeSelectDTO = MaterialAttributeSelectDTO.builder().attributeCodeList(attributeCodes).build();
        Map<String, MaterialAttributeEntity> attributeEntityMap = materialAttributeService.getList(attributeSelectDTO).getRecords()
                .stream().collect(Collectors.toMap(MaterialAttributeEntity::getAttributeCode, v -> v));
        List<Integer> materialTypeIds = list.stream().map(MaterialAttributeListEntity::getMaterialTypeId).collect(Collectors.toList());
        Map<Integer, Map<String, MaterialTypeConfigAttributeEntity>> materialTypeMap = new HashMap<>();
        if(!CollectionUtils.isEmpty(materialTypeIds)) {
            materialTypeMap= materialTypeConfigAttributeService.lambdaQuery()
                    .in(MaterialTypeConfigAttributeEntity::getMaterialTypeId, materialTypeIds).list()
                    .stream().collect(Collectors.groupingBy(MaterialTypeConfigAttributeEntity::getMaterialTypeId,
                            Collectors.groupingBy(MaterialTypeConfigAttributeEntity::getAttributeCode, Collectors.collectingAndThen(Collectors.toList(), value -> value.get(0)))));
        }
        for (MaterialAttributeListEntity entity : list) {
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
            Map<String, MaterialTypeConfigAttributeEntity> materialTypeAttributeMap = materialTypeMap.getOrDefault(entity.getMaterialTypeId(), new HashMap<>());
            MaterialTypeConfigAttributeEntity typeAttributeEntity = materialTypeAttributeMap.get(entity.getAttributeCode());
            // 可选值, 值范围默认取物料类型配置的值，没有时再取物料属性的值
            if (typeAttributeEntity != null) {
                entity.setOptionValues(typeAttributeEntity.getOptionValues());
                entity.setValueRange(typeAttributeEntity.getValueRange());
            } else {
                entity.setOptionValues(attributeEntity.getOptionValues());
                entity.setValueRange(attributeEntity.getValueRange());
            }
        }
    }
    /**
     * 根据物料类型获取所有物料属性合集
     *
     * @return
     */
    @Override
    public List<MaterialAttributeEntity> listByMaterialType(Integer materialTypeId){
        List<MaterialAttributeListEntity> list= this.lambdaQuery().eq(MaterialAttributeListEntity::getMaterialTypeId,materialTypeId).list();
         List<MaterialTypeConfigAttributeEntity> materialTypeConfigAttributeEntityList=materialTypeConfigAttributeService.lambdaQuery()
                 .eq(MaterialTypeConfigAttributeEntity::getMaterialTypeId,materialTypeId).list();

        Set<String> set =new HashSet<>();
        set.addAll(list.stream().map(MaterialAttributeListEntity::getAttributeCode).collect(Collectors.toSet()));
        set.addAll(materialTypeConfigAttributeEntityList.stream().map(MaterialTypeConfigAttributeEntity::getAttributeCode).collect(Collectors.toSet()));
        if(CollectionUtils.isEmpty(set)){
            return new ArrayList<>();
        }
       return   materialAttributeService.lambdaQuery().in(MaterialAttributeEntity::getAttributeCode,set).list();
    }

    /**
     * 根据物料获取对应属性
     *
     * @param materialCode
     * @return
     */
    @Override
    public List<MaterialAttributeListEntity> listAttributeByMaterial(String materialCode){
        LambdaQueryWrapper<MaterialEntity> materialEntityLambdaQueryWrapper = new LambdaQueryWrapper<>();
        materialEntityLambdaQueryWrapper.eq(MaterialEntity::getCode,materialCode).last("limit 1");
        MaterialEntity materialEntity = materialMapper.selectOne(materialEntityLambdaQueryWrapper);
        if(materialEntity==null){
            return new ArrayList<>();
        }
        List<MaterialAttributeListEntity> list = this.lambdaQuery()
                .eq(MaterialAttributeListEntity::getMaterialCode, materialCode).list();
        Set<String> map=list.stream().map(MaterialAttributeListEntity::getAttributeCode).collect(Collectors.toSet());
        List<MaterialTypeConfigAttributeEntity> typeList =materialTypeConfigAttributeService.lambdaQuery()
                .eq(MaterialTypeConfigAttributeEntity::getMaterialTypeId,materialEntity.getType()).list();
        for(MaterialTypeConfigAttributeEntity materialTypeConfigAttributeEntity:typeList){
            if(map.contains(materialTypeConfigAttributeEntity.getAttributeCode())){
                continue;
            }
            MaterialAttributeListEntity materialAttributeListEntity= BeanUtil.copyProperties(materialTypeConfigAttributeEntity,MaterialAttributeListEntity.class);
            list.add(materialAttributeListEntity);
        }
        // 查询物料属性
        this.setAttributeName(list);
        return list;
    }

    @Override
    public void save(MaterialAttributeListDTO dto) {
        String materialCode = dto.getMaterialCode();
        // 删除旧数据
        this.lambdaUpdate().eq(MaterialAttributeListEntity::getMaterialCode, materialCode).remove();
        List<MaterialAttributeListEntity> list = dto.getList();
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        Date date = new Date();
        for (MaterialAttributeListEntity entity : list) {
            entity.setId(null);
            entity.setMaterialCode(materialCode);
            entity.setCreateBy(dto.getUserName());
            entity.setUpdateBy(dto.getUserName());
            entity.setCreateTime(date);
            entity.setUpdateTime(date);
        }
        // 保存新数据
        this.saveBatch(list);
    }

    @Override
    public void addDefaultConfig(MaterialAttributeListDefaultConfigDTO dto) {
        String materialCode = dto.getMaterialCode();
        Integer materialTypeId = dto.getMaterialTypeId();
        String userName = dto.getUserName();
        // 删除旧配置
        this.lambdaUpdate().eq(MaterialAttributeListEntity::getMaterialCode, materialCode).remove();
        // 查询物料类型的属性清单
        List<MaterialTypeConfigAttributeEntity> list = materialTypeConfigAttributeService.getList(materialTypeId);
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        List<MaterialAttributeListEntity> saveList = JacksonUtil.convertArray(list, MaterialAttributeListEntity.class);
        Date now = new Date();
        saveList.forEach(o -> {
            o.setId(null);
            o.setMaterialCode(materialCode);
            o.setMaterialTypeId(materialTypeId);
            o.setCreateBy(userName);
            o.setCreateTime(now);
            o.setUpdateBy(userName);
            o.setUpdateTime(now);
        });
        // 保存默认清单配置
        this.saveBatch(saveList);
    }
}
