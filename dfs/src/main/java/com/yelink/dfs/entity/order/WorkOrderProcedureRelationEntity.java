package com.yelink.dfs.entity.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author zhuang
 * @Date 2022-04-21 12:04
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_work_order_procedure_relation")
public class WorkOrderProcedureRelationEntity extends Model<WorkOrderProcedureRelationEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工单号
     */
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 工单Id
     */
    @TableField(value = "work_order_id")
    private Integer workOrderId;

    /**
     * 工序类型ID
     */
    @TableField(value = "procedure_id")
    private Integer procedureId;

    /**
     * 工序类型名称
     */
    @TableField(value = "procedure_name")
    private String procedureName;

    /**
     * 工序类型编码
     */
    @TableField(exist = false)
    private String procedureCode;

    /**
     * 产线模型ID
     */
    @TableField(value = "line_model_id")
    private Integer lineModelId;

    /**
     * 工艺id
     */
    @TableField(value = "craft_id")
    private Integer craftId;
    /**
     * 工艺code
     */
    @TableField(value = "craft_code")
    private String craftCode;

    /**
     * 工艺工序ID
     */
    @TableField(value = "craft_procedure_id")
    private Integer craftProcedureId;

    /**
     * 工艺工序名称
     */
    @TableField(value = "craft_procedure_name")
    private String craftProcedureName;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
