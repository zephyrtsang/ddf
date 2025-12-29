package com.yelink.dfs.entity.order.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.product.MaterialEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 实时生产数据小程序 - 获取工单信息
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrder10minOrderInfoVO {
    /**
     * 工单号
     */
    private String workOrderNumber;

    /**
     * 工单名称
     */
    private String workOrderName;
    /**
     * 关联销售订单
     */
    private String saleOrderNumber;
    /**
     * 完成时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date finishTime;

    private Double planQuantity;

    private Double produceQuantity;
    /**
     * 不良数量
     */
    private Double unqualifiedQuantity;
    /**
     * 不良记录数量
     */
    private Double unqualifiedRecordQuantity;

    /**
     * 维修总数
     */
    private Double maintainRecordQuantity;

    /**
     * 直通数
     */
    private Double directAccessQuantity;

    /**
     * 直通率 = 直通数/(产出数+不良数量)
     */
    private Double directAccessRate;
    /**
     * 投入总工时
     */
    private Double inputWorkHours;

    private MaterialEntity material;

    private Double achievements;

    private Double productEfficiencyRate;

}
