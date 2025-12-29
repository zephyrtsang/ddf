package com.yelink.dfs.service.common.config;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.open.v1.common.dto.FormFieldInsertDTO;
import com.yelink.dfs.open.v1.common.dto.FormFieldUpdateDTO;
import com.yelink.dfscommon.entity.dfs.FormFieldConfigEntity;

import java.util.List;
import java.util.Map;

/**
 * @author makejava
 * @since 2022-09-21 10:48:28
 */
public interface FormFieldConfigService extends IService<FormFieldConfigEntity> {

    /**
     * 获取配置值
     * @param
     * @return
     */
    List<Map<String, String>> getFormFieldList(String fullPathCode, String moduleCode);

    void addField(List<FormFieldInsertDTO> insertDTOS);

    void updateField(List<FormFieldUpdateDTO> updateDTOS);

    /**
     * 批量添加物料基础字段和物料扩展字段
     * @param route 路由
     */
    void batchAddMaterialBaseField(String route);

}

