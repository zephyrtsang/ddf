package com.yelink.dfs.open.v2.procedure.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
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
@Schema(description = "工序工艺参数VO")
public class ProcedureDefProcessParameterVO {

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键")
    private Integer id;

    /**
     * 工序编码
     */
    @TableField(value = "procedure_code")
    @Schema(description = "工序编码")
    private String procedureCode;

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
    @Schema(description = "参数名称")
    private String parameterName;

    /**
     * 类型 (字符 数值 表格？)
     */
    @TableField(value = "type")
    @Schema(description = "类型 (字符 数值 表格？)")
    private String type;

    /**
     * 类型名称 (字符 数值 表格？)
     */
    @TableField(exist = false)
    @Schema(description = "类型名称 (字符 数值 表格？)")
    private String typeName;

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
    @Schema(description = "输入方式")
    private String inputMode;

    /**
     * 输入方式 名称
     */
    @TableField(exist = false)
    @Schema(description = "输入方式 名称")
    private String inputModeName;

    /**
     * 可选值 （输入方式为下拉选 多个逗号隔开）
     */
    @TableField(value = "optional_value")
    @Schema(description = "可选值 （输入方式为下拉选 多个逗号隔开）")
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

    /**
     * 排序
     */
    @TableField(value = "sort")
    @Schema(description = "排序")
    private Integer sort;
}