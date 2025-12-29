package com.yelink.dfs.service.impl.common.config;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.mapper.common.config.FormFieldConfigMapper;
import com.yelink.dfs.mapper.common.config.FormFieldRuleConfigMapper;
import com.yelink.dfs.open.v1.common.dto.FormFieldInsertDTO;
import com.yelink.dfs.open.v1.common.dto.FormFieldUpdateDTO;
import com.yelink.dfs.service.common.config.FormFieldConfigService;
import com.yelink.dfs.service.common.config.FormFieldModuleConfigService;
import com.yelink.dfs.service.common.config.FormFieldRuleConfigService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.DictConstant;
import com.yelink.dfscommon.entity.dfs.FormFieldConfigEntity;
import com.yelink.dfscommon.entity.dfs.FormFieldModuleConfigEntity;
import com.yelink.dfscommon.entity.dfs.FormFieldRuleConfigEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhenghengqiu
 * @since 2023-04-19 10:48:30
 */
@Slf4j
@Service
public class FormFieldConfigServiceImpl extends ServiceImpl<FormFieldConfigMapper, FormFieldConfigEntity> implements FormFieldConfigService {

    @Resource
    @Lazy
    private FormFieldRuleConfigService formFieldRuleConfigService;
    @Resource
    private FormFieldModuleConfigService formFieldModuleConfigService;
    @Resource
    private FormFieldRuleConfigMapper formFieldRuleConfigMapper;

    @Override
    public List<Map<String, String>> getFormFieldList(String fullPathCode, String moduleCode) {
        List<Map<String, String>> fieldList = new ArrayList();
        // 获取全路径下的所有表单字段配置
        List<FormFieldConfigEntity> fieldConfigEntities = this.lambdaQuery().eq(FormFieldConfigEntity::getFullPathCode, fullPathCode)
                .eq(FormFieldConfigEntity::getModuleCode, moduleCode).list();
        // 按字段分组，组装成map对象返回给前端
        Map<String, List<FormFieldConfigEntity>> map = fieldConfigEntities.stream().collect(Collectors.groupingBy(FormFieldConfigEntity::getFieldCode, LinkedHashMap::new, Collectors.toList()));
        for (Map.Entry<String, List<FormFieldConfigEntity>> entry : map.entrySet()) {
            List<FormFieldConfigEntity> configEntities = entry.getValue();
            Map<String, String> fieldMap = configEntities.stream().collect(Collectors.toMap(FormFieldConfigEntity::getTypeName, FormFieldConfigEntity::getFieldName));
            fieldList.add(fieldMap);
        }
        return fieldList;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addField(List<FormFieldInsertDTO> insertDTOS) {
        // 执行存储过程
        this.baseMapper.addField(insertDTOS);
        // 保存字段规则
        List<FormFieldRuleConfigEntity> list = new ArrayList<>();
        for (FormFieldInsertDTO insertDTO : insertDTOS) {
            FormFieldRuleConfigEntity formFieldRuleConfigEntity = JacksonUtil.convertObject(insertDTO.getFieldRule(), FormFieldRuleConfigEntity.class);
            formFieldRuleConfigEntity.setRoute(insertDTO.getRoute());
            formFieldRuleConfigEntity.setFullPathCode(insertDTO.getFullPathCode());
            formFieldRuleConfigEntity.setFieldNameFullPathCode(insertDTO.getFullPathCode());
            formFieldRuleConfigEntity.setFieldCode(insertDTO.getFieldCode());
            formFieldRuleConfigEntity.setModuleCode(insertDTO.getModuleCode());
            formFieldRuleConfigEntity.setParentModuleCode(insertDTO.getParentModuleCode());
            list.add(formFieldRuleConfigEntity);
        }
        formFieldRuleConfigService.saveBatch(list);
        // 保存模块信息
        formFieldModuleConfigService.saveModules(list);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateField(List<FormFieldUpdateDTO> updateDTOS) {
        List<FormFieldRuleConfigEntity> list = new ArrayList<>();
        for (FormFieldUpdateDTO updateDTO : updateDTOS) {
            FormFieldRuleConfigEntity formFieldRuleConfigEntity = JacksonUtil.convertObject(updateDTO.getFieldRule(), FormFieldRuleConfigEntity.class);
            formFieldRuleConfigEntity.setRoute(updateDTO.getRoute());
            formFieldRuleConfigEntity.setFullPathCode(updateDTO.getFullPathCode());
            formFieldRuleConfigEntity.setFieldNameFullPathCode(updateDTO.getFullPathCode());
            formFieldRuleConfigEntity.setFieldCode(updateDTO.getFieldCode());
            formFieldRuleConfigEntity.setModuleCode(updateDTO.getModuleCode());
            formFieldRuleConfigEntity.setParentModuleCode(updateDTO.getParentModuleCode());
            list.add(formFieldRuleConfigEntity);
        }
        formFieldRuleConfigService.updateBatchById(list);
        // 保存模块信息
        formFieldModuleConfigService.saveModules(list);
        // 字段重命名
        updateFormFieldConfigFieldName(updateDTOS);
    }

    /**
     * 更新dfs_form_field_config表的field_name字段
     * 根据fullPathCode、fieldCode、moduleCode找到对应的数据，更新fieldName
     *
     * @param updateDTOS 更新数据列表
     */
    private void updateFormFieldConfigFieldName(List<FormFieldUpdateDTO> updateDTOS) {
        for (FormFieldUpdateDTO updateDTO : updateDTOS) {
            // 如果fieldName为空，则无需处理
            if (StringUtils.isBlank(updateDTO.getFieldName())) {
                continue;
            }

            // 根据fullPathCode、fieldCode、moduleCode查询对应的记录
            List<FormFieldConfigEntity> configEntities = this.lambdaQuery()
                    .eq(FormFieldConfigEntity::getFullPathCode, updateDTO.getFullPathCode())
                    .eq(FormFieldConfigEntity::getFieldCode, updateDTO.getFieldCode())
                    .eq(FormFieldConfigEntity::getModuleCode, updateDTO.getModuleCode())
                    .in(FormFieldConfigEntity::getTypeCode, Arrays.asList(DictConstant.SYS_FIELD, DictConstant.CUSTOM_FIELD))
                    .list();

            // 更新找到的记录的fieldName
            if (!configEntities.isEmpty()) {
                for (FormFieldConfigEntity entity : configEntities) {
                    entity.setFieldName(updateDTO.getFieldName());
                }
                this.updateBatchById(configEntities);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void batchAddMaterialBaseField(String route) {
        // 1. 在数据库层面查询并去重fullPathCode和fieldNameFullPathCode组合
        List<FormFieldRuleConfigEntity> pathCodes = formFieldRuleConfigMapper.selectDistinctPathCodesByRoute(route);

        if (pathCodes.isEmpty()) {
            log.warn("未找到route={}的字段规则配置，无法批量添加物料基础字段", route);
            return;
        }

        // 先删除源数据，避免用户重复调用
        formFieldRuleConfigService.lambdaUpdate().eq(FormFieldRuleConfigEntity::getRoute, route)
                .in(FormFieldRuleConfigEntity::getModuleCode, Arrays.asList(Constants.MATERIAL_BASE_FIELD, Constants.MATERIAL_EXTEND_FIELD))
                .remove();
        // 2. 为每个路径组合执行存储过程批量添加物料基础字段配置
        pathCodes.forEach(pathCode -> {
            // 删除字段规则配置
            this.lambdaUpdate().eq(FormFieldConfigEntity::getFullPathCode, pathCode.getFullPathCode())
                    .in(FormFieldConfigEntity::getModuleCode, Arrays.asList(Constants.MATERIAL_BASE_FIELD, Constants.MATERIAL_EXTEND_FIELD))
                    .remove();
            // 批量插入字段命名配置
            this.baseMapper.batchAddMaterialBaseField(pathCode.getFullPathCode());
            // 批量插入字段规则配置
            formFieldRuleConfigMapper.batchAddMaterialBaseFieldRule(route, pathCode.getFullPathCode(), pathCode.getFieldNameFullPathCode());
        });

        // 3. 注册物料基础字段模块和物料扩展字段模块
        List<FormFieldModuleConfigEntity> materialBaseList = pathCodes.stream()
                .map(FormFieldRuleConfigEntity::getFieldNameFullPathCode)
                .distinct()
                .map(fieldNameFullPathCode -> FormFieldModuleConfigEntity.builder()
                        .fullPathCode(fieldNameFullPathCode)
                        .fieldNameFullPathCode(fieldNameFullPathCode)
                        .moduleCode(Constants.MATERIAL_BASE_FIELD)
                        .moduleName("物料基础字段")
                        .parentModuleCode("base")
                        .build())
                .toList();
        List<FormFieldModuleConfigEntity> materialExtendList = pathCodes.stream()
                .map(FormFieldRuleConfigEntity::getFieldNameFullPathCode)
                .distinct()
                .map(fieldNameFullPathCode -> FormFieldModuleConfigEntity.builder()
                        .fullPathCode(fieldNameFullPathCode)
                        .fieldNameFullPathCode(fieldNameFullPathCode)
                        .moduleCode(Constants.MATERIAL_EXTEND_FIELD)
                        .moduleName("物料扩展字段")
                        .parentModuleCode("extend")
                        .build())
                .toList();

        // 删除旧数据
        for (FormFieldRuleConfigEntity entity : pathCodes) {
            formFieldModuleConfigService.lambdaUpdate()
                    .eq(FormFieldModuleConfigEntity::getFullPathCode, entity.getFullPathCode())
                    .eq(FormFieldModuleConfigEntity::getFieldNameFullPathCode, entity.getFieldNameFullPathCode())
                    .in(FormFieldModuleConfigEntity::getModuleCode, Arrays.asList(Constants.MATERIAL_BASE_FIELD, Constants.MATERIAL_EXTEND_FIELD))
                    .remove();
        }
        // 保存新数据
        formFieldModuleConfigService.saveBatch(materialBaseList);
        formFieldModuleConfigService.saveBatch(materialExtendList);
    }
}

