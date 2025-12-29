package com.yelink.dfs.open.v2.procedure.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuang
 * @Description 工序定义检验配置表
 * @Date 2023/1/31 11:28
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureUpsertDefInspectionConfigDTO {


    /**
     * 关联的工序检验项id
     */
    @TableField(value = "procedure_inspection_id")
    @Schema(description = "关联的工序检验项id")
    private Integer procedureInspectionId;

    /**
     * 检验类型 (selfInspection--自检、mutualInspection--互检、specialInspection--专检)
     */
    @TableField(value = "inspect_type")
    @Schema(description = "检验类型")
    private String inspectType;

    /**
     * 检验说明
     */
    @TableField(value = "description")
    @Schema(description = "检验说明")
    private String description;

    /**
     * 比较符
     */
    @TableField(value = "comparator")
    @Schema(description = "比较符")
    private String comparator;

    /**
     * 标准值
     */
    @TableField(value = "standard_value")
    @Schema(description = "标准值")
    private String standardValue;

    /**
     * 上限值
     */
    @TableField(value = "upper_limit")
    @Schema(description = "上限值")
    private String upperLimit;

    /**
     * 下限值
     */
    @TableField(value = "down_limit")
    @Schema(description = "下限值")
    private String downLimit;

    /**
     * 默认值
     */
    @TableField(value = "default_value")
    @Schema(description = "默认值")
    private String defaultValue;
    /**
     * ng控制项
     */
    @Schema(description = "ng控制项")
    @TableField(value = "ng_controller")
    private Boolean ngController;

    /**
     * 是否关联不良
     */
    @Schema(description = "是否关联不良")
    @TableField(value = "is_defect")
    private Boolean isDefect;

    /**
     * 不良定义id
     */
    @Schema(description = "不良定义id")
    @TableField(value = "defect_id")
    private Integer defectId;

    /**
     * 不良判断类型
     */
    @Schema(description = "不良判断类型")
    @TableField(value = "defect_judge_type")
    private String defectJudgeType;

    /**
     * 结果是否支持修改
     */
    @Schema(description = "结果是否支持修改")
    @TableField(value = "result_update")
    private Boolean resultUpdate;

    /**
     * 单位
     */
    @Schema(description = "单位")
    @TableField(value = "unit")
    private String unit;


}
