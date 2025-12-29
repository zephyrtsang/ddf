package com.yelink.dfs.entity.order.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 判断生产工单 生产订单VO
 * @author: Chensn
 * @create:
 **/
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class JudgeOrderVO {

    /**
     * 工单订单类型
     */
    private String orderType;

    /**
     * 工单订单编码
     */
    private String orderNumber;

    /**
     * 工单订单id
     */
    private Integer orderId;


}
