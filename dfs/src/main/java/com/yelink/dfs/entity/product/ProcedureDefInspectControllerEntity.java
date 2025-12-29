package com.yelink.dfs.entity.product;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yelink.dfscommon.common.validate.FieldValueValidate;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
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
@EqualsAndHashCode(callSuper = true)
@TableName("dfs_procedure_def_inspection_controller_config")
public class ProcedureDefInspectControllerEntity extends BaseProcedureDefModel {
    /**
     * 工序定义编码
     */
    @Schema(description = "工序定义编码")
    @TableField(value = "procedure_code")
    @OpLogField(name = "工序定义编码", isKey = true)
    private String procedureCode;

    /**
     * 检验类型编号
     */
    @TableField(value = "inspect_type_code")
    @OpLogField(name = "检验类型编号")
    private Integer inspectTypeCode;

    /**
     * 检验类型名称
     */
    @TableField(value = "inspect_type_name")
    @OpLogField(name = "检验类型名称")
    private String inspectTypeName;

    /**
     * 检验方案名称（按逗号分隔）
     */
    @TableField(value = "inspect_scheme_name")
    @FieldValueValidate(message = "检验方案名称（按逗号分隔）只能包含字母、数字、下划线和逗号")
    @OpLogField(name = "检验方案名称（按逗号分隔）")
    private String inspectSchemeName;

    /**
     * 检验方式编号（按逗号分隔）
     */
    @TableField(value = "inspect_method_code")
    @FieldValueValidate
    @OpLogField(name = "检验方式编号（按逗号分隔）")
    private String inspectMethodCode;


    /**
     * 检验触发条件编号（按逗号分隔）
     */
    @TableField(value = "inspect_trigger_condition_code")
    @FieldValueValidate
    @OpLogField(name = "检验触发条件编号（按逗号分隔）")
    private String inspectTriggerConditionCode;

}
