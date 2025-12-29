package com.yelink.dfs.open.v2.procedure.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @author
 * @Description 工序工艺参数
 * @Date 2021-12-15 19:25
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureUpsertDefProcessParameterDTO {


    /**
     * 参数编码
     */
    @TableField(value = "parameter_coding")
    @Schema(description = "参数编码")
    private String parameterCoding;

    /**
     * 参数名称
     */
    @TableField(value = "parameter_name")
    @Schema(description = "单位")
    private String parameterName;

    /**
     * 类型 (字符 数值 表格？)
     */
    @TableField(value = "type")
    @Schema(description =  "类型", example =  "character--字符、numerical--数值、typeBoolean--布尔、listType--列表、 table--表格")
    private String type;

    /**
     * 单位
     */
    @TableField(value = "unit")
    @Schema(description = "单位")
    private String unit;

    /**
     * 输入方式
     */
    @TableField(value = "input_mode")
    @Schema(description =  "输入方式", example =  "下拉单选:DropDownAnOption、DropDownMultipleSelection:下拉多选、 输入:manualFilling")
    private String inputMode;


    /**
     * 可选值 （输入方式为下拉选 多个逗号隔开）
     */
    @TableField(value = "optional_value")
    @Schema(description =  "可选值", example =  "多个逗号隔开")
    private String optionalValue;

    /**
     * 计算方法
     */
    @TableField(value = "computing_method")
    @Schema(description = "计算方法")
    private String computingMethod;

    /**
     * 备注
     */
    @TableField(value = "remark")
    @Schema(description = "备注")
    private String remark;




}
