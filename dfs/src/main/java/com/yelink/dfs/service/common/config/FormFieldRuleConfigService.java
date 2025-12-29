package com.yelink.dfs.service.common.config;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mysql.cj.x.protobuf.MysqlxDatatypes;
import com.yelink.dfs.entity.common.CommonType;
import com.yelink.dfs.open.v2.common.config.dto.ExtendFieldRelationUpsertDTO;
import com.yelink.dfs.open.v2.common.config.dto.FormQueryDTO;
import com.yelink.dfs.open.v2.common.config.vo.FormFieldRuleConfigVO;
import com.yelink.dfscommon.dto.common.config.FormFieldOptionDTO;
import com.yelink.dfscommon.dto.common.config.FormFieldRuleSycnDTO;
import com.yelink.dfscommon.dto.common.config.FormOverallInsertDTO;
import com.yelink.dfscommon.dto.common.config.FormOverallUpdateDTO;
import com.yelink.dfscommon.dto.common.config.FullRouteCodeDTO;
import com.yelink.dfscommon.dto.common.config.OverallFormFieldDetailVO;
import com.yelink.dfscommon.dto.dfs.FormFieldRuleConfigUpdateDTO;
import com.yelink.dfscommon.entity.dfs.FormFieldRuleConfigEntity;
import com.yelink.dfscommon.entity.dfs.FormOverallAllowFieldConfigEntity;
import com.yelink.dfscommon.entity.dfs.FormOverallFieldConfigEntity;

import java.util.List;
import java.util.Map;

/**
 * @author makejava
 * @since 2022-09-21 10:48:28
 */
public interface FormFieldRuleConfigService extends IService<FormFieldRuleConfigEntity> {

    /**
     * 根据全路径查询表单字段规则详情
     *
     * @return
     */
    List<FormFieldRuleConfigEntity> detailRuleByFullPathCode(FullRouteCodeDTO dto);

    /**
     * 获取表单规则配置的可选值返回值
     *
     * @param
     * @return
     */
    Map<String, String> getExtendFieldNameMap(String fullPathCode);

    /**
     * 获取表单规则配置的可选值返回值
     * @param fullPathCode
     * @param moduleCode
     * @return
     */
    Map<String, String> getExtendFieldNameMap(String fullPathCode, String moduleCode);

    /**
     * 表单字段规则选项配置
     *
     * @param
     * @return
     */
    void setOptionConf(FormFieldOptionDTO optionDTO);

    void fieldJudge(FormFieldOptionDTO optionDTO);

    /**
     * 获取表单字段规则选项配置
     *
     * @param
     * @return
     */
    FormFieldOptionDTO getOptionConf(Integer id);

    /**
     * 同步字段选项值 到 根目录下-所有子目录的同字段选项值上
     *
     * @param
     * @return
     */
    void sycnOptionConf(FormFieldRuleSycnDTO sycnDTO);

    /**
     * 更新表单字段规则
     *
     * @return
     */
    void updateRuleByFullPathCode(List<FormFieldRuleConfigUpdateDTO> list);

    /**
     * 获取全局表单配置列表
     *
     * @param
     * @return
     */
    List<FormOverallFieldConfigEntity> getOverallList();

    /**
     * 获取全局表单配置详情
     *
     * @param
     * @return
     */
    OverallFormFieldDetailVO getOverallDetail(Integer id);

    /**
     * 新增全局表单配置
     *
     * @param
     * @return
     */
    void addOverallForm(FormOverallInsertDTO insertDTO);

    /**
     * 更新全局表单配置
     *
     * @param
     * @return
     */
    void updateOverallForm(FormOverallUpdateDTO updateDTO);

    /**
     * 删除全局表单配置
     *
     * @param
     * @return
     */
    void deleteOverallForm(Integer id);

    /**
     * 查询当前可映射的单据类型
     *
     * @param
     * @return
     */
    List<CommonType> getOverallOrderTypeList();

    List<FormOverallAllowFieldConfigEntity> getOverallOrderMappingPushList(String orderType);

    /**
     * 将全局字段配置应用到表单配置中
     *
     * @return
     */
    void applyToForm(List<FormOverallFieldConfigEntity> list, Boolean isClearHistoryConf);

    /**
     * 获取日期时间选择器-时间类型枚举
     *
     * @param
     * @return
     */
    List<String> getTimeFormatTypeEnum();

    Page<FormFieldRuleConfigVO> getList(FormQueryDTO dto);

    /**
     * 刷新物料全局扩展字段
     */
    void refreshAllMaterialExtendField();

    /**
     * 扩展字段关联配置upsert操作
     *
     * <p>该方法用于处理扩展字段关联配置的upsert操作，包括：</p>
     * <ul>
     *   <li>全局表单允许配置字段 - 定义哪些字段可以在全局表单中配置</li>
     *   <li>表单上下游关系配置 - 定义表单之间的上下游关联关系</li>
     * </ul>
     * <p>upsert逻辑：数据相同则不更新，数据不同则更新，不存在则新增</p>
     *
     * @param dto 扩展字段关联配置数据
     */
    void upsertExtendRelationConf(ExtendFieldRelationUpsertDTO dto);
}

