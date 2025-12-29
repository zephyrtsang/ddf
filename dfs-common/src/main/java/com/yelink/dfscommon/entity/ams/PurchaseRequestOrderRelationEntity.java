package com.yelink.dfscommon.entity.ams;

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
 * 采购需求关联订单
 *
 * @author Chensn
 * @Date 2022-05-26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("ams_purchase_request_order_relation")
public class PurchaseRequestOrderRelationEntity extends Model<PurchaseRequestOrderRelationEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 采购需求id
     */
    @TableField(value = "request_id")
    private Integer requestId;

    /**
     * 采购需求编号
     */
    @TableField(value = "request_number")
    private String requestNumber;

    /**
     * 关联单据id
     */
    @TableField(value = "order_id")
    private Integer orderId;

    /**
     * 关联单据编号
     */
    @TableField(value = "order_num")
    private String orderNum;

    /**
     * 关联单据类型
     */
    @TableField(value = "order_type")
    private String orderType;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
