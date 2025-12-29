package com.yelink.dfs.entity.stock;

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
import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2021-05-10 10:31
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_delivery_application_stock")
public class DeliveryApplicationStockEntity extends Model<DeliveryApplicationStockEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 销售出货单id
     */
    @TableField(value = "delivery_application_id")
    private Integer deliveryApplicationId;

    /**
     * 销售出货单号
     */
    @TableField(value = "delivery_application_num")
    private String deliveryApplicationNum;

    /**
     * 出库单id
     */
    @TableField(value = "stock_id")
    private Integer stockId;

    /**
     * 出库单号
     */
    @TableField(value = "stock_num")
    private String stockNum;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private Date createTime;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
