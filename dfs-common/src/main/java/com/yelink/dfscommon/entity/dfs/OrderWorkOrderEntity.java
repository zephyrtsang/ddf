package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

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
public class OrderWorkOrderEntity extends Model<OrderWorkOrderEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    private Integer id;

    /**
     * 工单id
     */
    private Integer workOrderId;

    /**
     * 订单id
     */
    private Integer orderId;

    /**
     * 主动关联类型
     */
    private String type;

    /**
     * 关联订单类型
     * saleOrder
     * productOrder
     */
    private String orderType;

    /**
     * 关联的单据物料行号
     */
    private Integer relatedMaterialLineNumber;

}
