package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfscommon.dto.common.config.FormFieldOptionDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 全局表单字段配置表
 *
 * @author zhuangwq
 * @Date 2024-11-08 15:59
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_form_overall_field_config")
public class FormOverallFieldConfigEntity extends Model<FormOverallFieldConfigEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 全局配置自定义名称
     */
    @Schema(description = "全局配置自定义名称")
    @TableField(value = "field_custom_name")
    private String fieldCustomName;

    /**
     * 输入框类型，单选，多选
     */
    @Schema(description = "输入框类型，单选，多选")
    @TableField(value = "input_type")
    private String inputType;

    /**
     * 数据来源类型（api接口、table表格、formula公式）
     */
    @Schema(description = "数据来源类型（api接口、table表格、formula公式）")
    @TableField(value = "option_values_type")
    private String optionValuesType;

    /**
     * 表格全选值
     */
    @Schema(description = "表格全选值")
    @TableField(value = "all_option")
    private String allOption;

    /**
     * 取值公式
     */
    @Schema(description = "取值公式")
    @TableField(value = "formula")
    private String formula;

    /**
     * 关联API编码
     */
    @Schema(description = "关联API编码")
    @TableField(value = "related_api_code")
    private String relatedApiCode;

    /**
     * 说明
     */
    @Schema(description = "说明")
    @TableField(value = "remark")
    private String remark;

    /**
     * 排序
     */
    @Schema(description = "排序")
    @TableField(value = "sort")
    private Integer sort;

    /**
     * 关联的全局规则
     */
    @TableField(exist = false)
    private List<FormOverallFieldRuleConfigEntity> ruleConfigEntities;

    /**
     * 取值配置
     */
    @TableField(exist = false)
    private FormFieldOptionDTO optionDTO;

    /**
     * 下推映射列表
     */
    @TableField(exist = false)
    private List<FormOverallFieldMappingConfigEntity> mappingConfigEntities;

}
