package com.yelink.dfs.entity.statistics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yejiarun
 * @date 2021/3/29 14:11
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderOfLineDTO {


    /**
     * 厂区id
     */
    private Integer areaId;

    /**
     * 厂区名称
     */
    private String areaName;

    /**
     * 车间id
     */
    private Integer gridId;

    /**
     * 车间名称
     */
    private String gridName;

    /**
     * 产线id
     */
    private Integer lindId;

    /**
     * 产线名称
     */
    private String productionLineName;

    /**
     * 产线编号
     */
    private String productionLineCode;

    /**
     * 产线状态
     */
    private Integer state;

    /**
     * 产线状态中文
     */
    private String stateName;
    /**
     * 产线负责人
     */
    private String lineMagName;
    /**
     * 产线负责人电话
     */
    private String lineMagPhone;

    /**
     * 产品编号
     */
    private String productCode;

    /**
     * 工单号
     */
    private String workOrder;

    /**
     * 工单状态
     */
    private Integer workOrderState;

    /**
     * 工单状态中文
     */
    private String workOrderStateName;

    /**
     * 关联订单号
     */
    private String order;

    /**
     * 计划总数量
     */
    private Double planCount;

    /**
     * 已完成数量
     */
    private Double finishCount;

    /**
     * 不良数量
     */
    private Double unqualifiedCount;

    /**
     * 进度
     */
    private Double finishRate;

    /**
     * 平均加工时长
     */
    private String averageProductProcessTimes;

    /**
     * 不良率
     */
    private Double unqualifiedRate;

}
