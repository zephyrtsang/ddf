package com.yelink.dfs.open.v2.procedure.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 工序定义检验方案
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "工序定义检验方案VO")
public class ProcedureDefInspectControllerVO {

    /**
     * 检验类型编号
     */
    @TableField(value = "inspect_type_code")
    @Schema(description = "检验类型编号")
    private Integer inspectTypeCode;

    /**
     * 检验类型名称
     */
    @TableField(value = "inspect_type_name")
    @Schema(description = "检验类型名称")
    private String inspectTypeName;

    /**
     * 检验方案名称（按逗号分隔）
     */
    @TableField(value = "inspect_scheme_name")
    @Schema(description = "检验方案名称（按逗号分隔）")
    private String inspectSchemeName;

    /**
     * 检验方式编号（按逗号分隔）
     */
    @TableField(value = "inspect_method_code")
    @Schema(description = "检验方式编号（按逗号分隔）")
    private String inspectMethodCode;

    /**
     * 检验触发条件编号（按逗号分隔）
     */
    @TableField(value = "inspect_trigger_condition_code")
    @Schema(description = "检验触发条件编号（按逗号分隔）")
    private String inspectTriggerConditionCode;
}