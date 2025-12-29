package com.yelink.dfs.entity.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author xiong
 * @Date 2021-04-06 21:00
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_order_work_order_relation")
public class OrderWorkOrderEntity extends Model<OrderWorkOrderEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工单id
     */
    @TableField(value = "work_order_id")
    private Integer workOrderId;

    /**
     * 订单id
     */
    @TableField(value = "order_id")
    private Integer orderId;

    /**
     * 关联订单类型
     * saleOrder
     * productOrder
     */
    @TableField(value = "order_type")
    private String orderType;

    /**
     * 关联的单据物料行号
     */
    @TableField(value = "related_material_line_number")
    private Integer relatedMaterialLineNumber;


    @Override
    public Serializable pkVal() {
        return this.workOrderId;
    }

}
