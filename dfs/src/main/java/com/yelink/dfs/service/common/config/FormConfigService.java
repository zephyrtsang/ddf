package com.yelink.dfs.service.common.config;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.open.v1.common.dto.FromMenuInsertDTO;
import com.yelink.dfs.open.v1.common.dto.FromMenuUpdateDTO;
import com.yelink.dfscommon.dto.common.config.FormFieldUpdateDTO;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.entity.dfs.FormConfigEntity;

import java.util.List;
import java.util.Map;

/**
 * @author makejava
 * @since 2022-09-21 10:48:28
 */
public interface FormConfigService extends IService<FormConfigEntity> {

    /**
     * 查询表单菜单
     *
     * @return List<FormConfigEntity> 表单菜单树结构
     */
    List<FormConfigEntity> getTreeByFullPathCode(String type, Boolean isNameTree);

    /**
     * 根据全路径查询表单字段详情
     *
     * @return
     */
    List<Map<String, String>> getFormFieldDetailList(String fullPathCode, String moduleCode);

    /**
     * 编辑表单字段名称
     *
     * @return
     */
    void updateField(FormFieldUpdateDTO updateDTO);

    /**
     * 同步更新同单据的同名字段，目的是减少用户操作
     */
    void syncSameOrderFieldName(String fullPathCode, List<FormFieldUpdateDTO.FieldUpdateDTO> updateDTOS);

    /**
     * 查询所有上下级相关联的表单fullPathCode
     * @param fullPathCode
     * @return
     */
    List<String> getAllFullPathCodes(String fullPathCode);

    /**
     * 查询所有上下级相关联的表单配置
     * @param fullPathCode
     * @return
     */
    List<FormConfigEntity> getAllFormConfigList(String fullPathCode);

    FormConfigEntity judgeIsExistParent(FormConfigEntity formConfigEntity, List<String> parentNodeList);

    /**
     * 系统全局字段配置
     *
     * @param
     * @return
     */
    void updateFieldGlobalConf(List<DictEntity> dictEntities);

    /**
     * 获取系统全局字段配置
     *
     * @param
     * @return
     */
    List<DictEntity> getFieldGlobalConf();

    /**
     * 获取表单字段类型列表
     *
     * @param type 可以为language语言、industry行业
     * @return
     */
    List<DictEntity> getFieldList(String type);


    /**
     * 新增表单配置菜单
     * @param
     * @return
     */
    void addMenu(List<FromMenuInsertDTO> insertDTOs);

    /**
     * 修改表单配置菜单
     * @param
     * @return
     */
    void editMenu(List<FromMenuUpdateDTO> editDTOs);
}

