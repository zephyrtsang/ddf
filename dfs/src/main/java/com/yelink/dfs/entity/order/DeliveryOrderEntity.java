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
 * @Date 2021-04-06 20:59
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_delivery_order")
public class DeliveryOrderEntity extends Model<DeliveryOrderEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "delivery_order_id", type = IdType.AUTO)
    private Integer deliveryOrderId;

    /**
     * 送货单id
     */
    @TableField(value = "delivery_id")
    private Integer deliveryId;

    /**
     * 订单id
     */
    @TableField(value = "order_id")
    private Integer orderId;


    @Override
    public Serializable pkVal() {
        return this.deliveryOrderId;
    }

}
