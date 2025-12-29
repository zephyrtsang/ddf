package com.yelink.dfs.entity.order.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 前端传工单排程总数的实体类
 * @author: zhuangwq
 * @create: 2021-12-16 17:49
 **/
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderScheduleSumVO {

    /**
     * 计划数量总数
     */
    private Double planQuantity;
    /**
     * 物料齐套数量总数
     */
    private Double materialCompleteNum;
    /**
     * 物料欠套数量总数
     */
    private Double materialOweNum;
    /**
     * 下发数量总数
     */
    private Double needProduceQuantity;
    /**
     * 订单数量总数
     */
    private Double productReserveNum;
    /**
     * 完成数量总数
     */
    private Double finishCount;
    /**
     * 不良数量
     */
    private Double unqualified;

}
