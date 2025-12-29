package com.yelink.dfs.entity.screen.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * 大屏组件生产工单详情
 *
 * @author shuang
 * @Date 2021-03-17 11:59
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderEntityVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 工单id
     */
    private Integer workOrderId;

    /**
     * 工单号
     */
    private String workOrderNumber;

    /**
     * 工单名称
     */
    private String workOrderName;


    /**
     * 生产订单id
     */
    private Integer orderId;

    /**
     * 生产订单编号
     */
    private String orderNumber;

    /**
     * 状态
     * 1-创建、2-发放、3-投入、4-挂起、5-完成、6-关闭、7-取消
     */
    private Integer state;

    /**
     * 截止时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endDate;

    /**
     * 物料编号
     */
    private String materialCode;

    /**
     * 物料名称
     */
    private String materialName;

    /**
     * 计划数量
     */
    private Double planQuantity;

    private Double finishCount;

    private Double inStockCount;

    private Double actualWorkingHours;

    private Double progress;

    private String procedureName;

    private String deviceCode;

    private Integer deviceId;

    /**
     * 流转时长
     */
    private Double circulationDuration;

    /**
     * 计划工时
     */
    private Double plannedWorkingHours;

}
