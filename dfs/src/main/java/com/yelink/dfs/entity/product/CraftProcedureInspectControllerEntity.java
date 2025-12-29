package com.yelink.dfs.entity.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfscommon.common.validate.FieldValueValidate;
import com.yelink.oplog.annotation.OpLogField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author huangxiaocheng
 * @Description 物料可配置字段表
 * @Date 2022/5/6 11:28
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_procedure_inspection_controller_config")
public class CraftProcedureInspectControllerEntity extends Model<CraftProcedureInspectControllerEntity> {
    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 关联的工艺id
     */
    @TableField(value = "craft_id")
    private Integer craftId;

    /**
     * 工艺工序id
     */
    @TableField(value = "craft_procedure_id")
    @OpLogField(name = "工艺工序id", isKey = true)
    private Integer craftProcedureId;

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
    @FieldValueValidate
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
     * 检验方式名称（按逗号分隔）
     */
    @TableField(exist = false)
    @OpLogField(name = "检验方式名称（按逗号分隔）")
    private String inspectMethodName;

    /**
     * 检验触发条件编号（按逗号分隔）
     */
    @TableField(value = "inspect_trigger_condition_code")
    @FieldValueValidate
    @OpLogField(name = "检验触发条件编号（按逗号分隔）")
    private String inspectTriggerConditionCode;

    /**
     * 检验触发条件名称（按逗号分隔）
     */
    @TableField(exist = false)
    @OpLogField(name = "检验触发条件名称（按逗号分隔）")
    private String inspectTriggerConditionName;


    @Override
    public Serializable pkVal() {
        return this.id;
    }
}
