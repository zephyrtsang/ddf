package com.yelink.dfs.entity.statement.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.Constant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @author sunwu
 * @Date 2023/7/28 9:51
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkOrderDayPlanVO {

    private String workOrderNumber;
    /**
     * 状态
     */
    private Integer state;
    private String stateName;
    /**
     * 工作中心
     */
    private Integer workCenterId;
    private String workCenterName;

    /**
     * 工作中心类型
     */
    private String productionBasicUnitType;

    /**
     * 生产基本单元id
     */
    private Integer productionBasicUnitId;

    /**
     * 生产基本单元名称
     */
    private String productionBasicUnitName;

    private String materialCode;
    private String materialName;
    /**
     * 计划数量
     */
    private Double planQuantity;
    /**
     * 完成数量
     */
    private Double finishQuantity;

    /**
     * 计划开始时间：这个工单的日计划，最开始的时间，不是工单的计划开始时间字段
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date planStartTime;
    /**
     * 计划完成时间：这个工单的日计划，最后的时间，不是工单的计划完成时间字段
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date planEndTime;

    /**
     * 要货日期：取生产工单的计划完成时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date requireTime;

    private List<WorkOrderPlanDTO> workOrderPlans;

    public String buildBasicCode() {
        return workOrderNumber
                + Constant.UNDERLINE + productionBasicUnitType
                + Constant.UNDERLINE + productionBasicUnitId
                ;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WorkOrderPlanDTO {
        /**
         * 工单号
         */
        private String workOrderNumber;
        /**
         * 时间
         */
        @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
        @DateTimeFormat(pattern = "yyyy-MM-dd")
        private Date time;

        /**
         * 今日计划数量
         */
        private Double planQuantity;
        /**
         * 今日完成数量
         */
        private Double finishQuantity;
    }

}
