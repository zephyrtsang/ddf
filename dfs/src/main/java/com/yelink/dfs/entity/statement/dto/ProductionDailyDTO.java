package com.yelink.dfs.entity.statement.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 生产日报DTO
 *
 * @author sunwu
 * @LocalDateTime 2022/6/20 9:18
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductionDailyDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 全局配置时间段
     */
    private TimeRange globalConfigTime;

    /**
     * 生产工单：实际开始时间、实际完成时间
     */
    private ProductionWorkOrderReq productionWorkOrderReq;

    /**
     * 生产工单特殊参数, 至美日报需求
     */
    private ProductionWorkSpecialReq productionWorkSpecialReq;

    /**
     * 工单出入库：入仓时间
     */
    private WorkOrderInOutReq workOrderInOutReq;

    /**
     * 销售订单：计划交货时间
     */
    private SaleOrderReq saleOrderReq;

    /**
     * 生产订单：计划完成时间
     */
    private ProductionOrderReq productionOrderReq;

    /**
     * 生产工单异常：上报时间、恢复时间
     */
    private ProductionWorkOrderErrorReq productionWorkOrderErrorReq;

    /**
     * 生产工单调机：调机开始、调机结束时间
     */
    private ProductionWorkMonotonerReq productionWorkMonotonerReq;

    /**
     * 作业工单：实际开始时间、实际完成时间
     */
    private OperationOrderReq operationOrderReq;

    /**
     * 班次：开始时间、结束时间
     */
    private ShiftReq shiftReq;

    /**
     * 生产工单报工：上报时间、更新时间
     */
    private ProductionWorkOrderReportReq productionWorkOrderReportReq;

    /**
     * 作业工单报工：上报时间、更新时间
     */
    private OperationOrderReportReq operationOrderReportReq;

    /**
     * 生产工单上料记录
     */
    private ProductionWorkFeedReq productionWorkFeedReq;

    /**
     * 人员计件计时
     */
    private StaffPieceWorkTimeReq staffPieceWorkTimeReq;

    /**
     * 产线产量
     */
    private ProductionLineOutputReq productionLineOutputReq;

    /**
     * 设备运行情况
     */
    private DeviceRunReq deviceRunReq;

    /**
     * 设备用电
     */
    private DeviceUseElectricityReq deviceUseElectricityReq;

    /**
     * 工单每日生产表
     */
    private WorkOrderDailyProductReq workOrderDailyProductReq;
    /**
     * 员工每日生产表
     */
    private EmployeeDailyProductReq employeeDailyProductReq;
    /**
     * 工位质检-检测报表
     */
    private FacDetectionReq facDetectionReq;
    /**
     * 质检返工-返工报表
     */
    private InspectReworkReq inspectReworkReq;

    @Data
    public static class FacDetectionReq {
        /**
         * 生产日期
         */
        private TimeRange productTime;
    }

    @Data
    public static class EmployeeDailyProductReq {
        /**
         * 生产日期
         */
        private TimeRange productTime;
    }

    @Data
    public static class InspectReworkReq {
        /**
         * 上报日期
         */
        private TimeRange reportTime;
    }

    @Data
    public static class WorkOrderDailyProductReq {
        /**
         * 产出时间
         */
        private TimeRange productTime;
    }

    @Data
    public static class ProductionWorkOrderReq {
        private TimeRange actualStartTime;

        private TimeRange actualCompletionTime;
    }

    @Data
    public static class ProductionWorkSpecialReq {

    }

    @Data
    public static class WorkOrderInOutReq {
        private TimeRange warehousingTime;
    }

    @Data
    public static class SaleOrderReq {
        private TimeRange plannedDeliveryTime;
    }

    @Data
    public static class ProductionOrderReq {
        private TimeRange planCompletionTime;
    }

    @Data
    public static class ProductionWorkOrderErrorReq {
        private TimeRange reportTime;
        private TimeRange recoveryTime;
    }

    @Data
    public static class ProductionWorkMonotonerReq {
        private TimeRange startTime;
        private TimeRange endTime;
    }

    @Data
    public static class OperationOrderReq {
        private TimeRange actualStartTime;

        private TimeRange actualCompletionTime;
    }

    @Data
    public static class ShiftReq {

    }

    @Data
    public static class ProductionWorkOrderReportReq {
        private TimeRange reportTime;

        private TimeRange updateTime;
    }

    @Data
    public static class OperationOrderReportReq {
        private TimeRange reportTime;

        private TimeRange updateTime;
    }

    @Data
    public static class ProductionLineOutputReq {
        // 生产日期
        private TimeRange time;
    }

    @Data
    public static class ProductionWorkFeedReq {
        private TimeRange feedTime;
    }

    @Data
    public static class StaffPieceWorkTimeReq {
        private TimeRange productionTime;
    }

    /**
     * 设备运行情况
     */
    @Data
    public static class DeviceRunReq {
        // 日期
        private TimeRange time;
    }

    /**
     * 车间用电
     */
    @Data
    public static class DeviceUseElectricityReq {
        // 日期
        private TimeRange time;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TimeRange {
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
        private Date startTime;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
        private Date endTime;
    }

}
