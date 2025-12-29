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
 * @author shuang
 * @Date 2022-04-21 12:04
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_work_order_product_line_relation")
public class WorkOrderProductLineRelationEntity extends Model<WorkOrderProductLineRelationEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工单id
     */
    @TableField(value = "work_order_id")
    private Integer workOrderId;

    /**
     * 产线id
     */
    @TableField(value = "product_line_id")
    private Integer productLineId;


    /**
     * 作业工单id，可以为空
     */
    @TableField(value = "operation_order_id")
    private Integer operationOrderId;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
