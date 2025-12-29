package com.yelink.dfs.entity.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author 销售订单模板导入实体类
 * @Date 2022/3/2 14:49
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderPageDTO {
    
    /**
     * 计划数量
     */
    private Double planQuantity;

    /**
     * 完成数量（工单同步至订单）
     */
    private Double finishCount;

    /**
     * 流转数量
     */
    private Double inStockCount;

    /**
     * 流转时长
     */
    private Double circulationDuration;

    /**
     * 实际工时
     */
    private Double actualWorkingHours;

    /**
     * 入库数量
     */
    private Double inputCount;





}
