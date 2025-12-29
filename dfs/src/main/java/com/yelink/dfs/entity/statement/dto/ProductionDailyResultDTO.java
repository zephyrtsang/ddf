package com.yelink.dfs.entity.statement.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author sunwu
 * @Date 2022/6/20 14:32
 */
@Data
public class ProductionDailyResultDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 工单出入库-原始数据
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WorkOrderInOutRecord {
        /**
         * 工单
         */
        private String workOrderNumber;
        /**
         * 仓库名称
         */
        private String warehouseName;
        /**
         * 物料编码
         */
        private String productCode;
        /**
         * 入仓时间
         */
        private Date warehousingTime;
        /**
         * 入仓数量
         */
        private Double actualAmount;
    }

    /**
     * 销售订单-原始数据
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SaleOrderRecord {
        /**
         * id
         */
        private Integer orderId;
        /**
         * 销售订单号
         */
        private String orderNumber;
        /**
         * 订单状态
         */
        private Integer state;
        /**
         * 物料Id
         */
        private Integer materialId;
        /**
         * 物料编码
         */
        private String materialCode;
        /**
         * 计划交货日期
         */

        private Date plannedDeliveryTime;
        /**
         * 客户编号
         */
        private String customerCode;
        /**
         * 备注
         */
        private String remark;
    }

    /**
     * 生产订单-原始数据
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductionOrderRecord {
        /**
         * 生产订单号
         */
        private String orderNumber;
        /**
         * 订单状态
         */
        private String state;
        /**
         * 计划完成时间
         */
        private Date planCompletionTime;
        /**
         * 产线组
         */
        private String gridCode;

        /**
         * 销售订单号
         */
        private String saleOrderNumber;

        /**
         * 客户编号
         */
        private String customerCode;
        /**
         * 备注
         */
        private String remark;
    }

    /**
     * 班次-原始数据
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShiftRecord {
        /**
         * 班次
         */
        private String name;
        /**
         * 开始时间
         */
        private String start;
        /**
         * 结束时间
         */
        private String end;
    }

    /**
     * 生产工单-原始数据
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductionWorkOrderRecord {
        /**
         * 生产工单
         */
        private String workOrderNumber;
        /**
         * 订单状态
         */
        private String state;
        /**
         * 产品编码
         */
        private String productionCode;
        /**
         * 产品名称
         */
        private String productionName;
        /**
         * 实际生产数量
         */
        private Double actualProductionQuantity;
        /**
         * 计划生产数量
         */
        private Double planQuantity;
        /**
         * 不良数量
         */
        private Double unqualified;
        /**
         * 计划完成时间
         */
        private Date planCompletionTime;
        /**
         * 实际开始时间
         */
        private Date actualStartTime;
        /**
         * 实际完成时间
         */
        private Date actualCompletionTime;
        /**
         * 主单位
         */
        private String unit;
        /**
         * 副单位
         */
        private String unit2;

        /**
         * 产线组
         */
        private String gName;
        /**
         * 产线
         */
        private String lineName;
        /**
         * 生产订单号
         */
        private String productionOrderNumber;
        /**
         * 销售订单号
         */
        private String saleOrderNumber;
        /**
         * 备注
         */
        private String remark;
    }

    /**
     * 生产工单报工-原始数据
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductionWorkOrderReportRecord {
        /**
         * 报工方式
         */
        private String reportType;
        /**
         * 产线
         */
        private Integer lineId;
        /**
         * 产线
         */
        private String lineName;
        /**
         * 生产工单
         */
        private String workOrderNumber;
        /**
         * 完成数量
         */
        private Double finishCount;
        /**
         * 不合格数量
         */
        private Double unqualified;
        /**
         * 上报人姓名
         */
        private String reportUserName;
        /**
         * 批次
         */
        private String batch;
        /**
         * 班次
         */
        private Integer shiftId;
        /**
         * 班次
         */
        private String shiftName;
        /**
         * 有效工时
         */
        private Double effectiveHours;
        /**
         * 上报时间
         */

        private Date reportDate;
        /**
         * 更新时间
         */

        private Date updateTime;
        /**
         * 操作员
         */
        private String operatorName;
        /**
         * 设备编号
         */
        private String deviceCode;
        /**
         * 载具号
         */
        private String vehicleCode;
        /**
         * 入库状态
         */
        private String storeState;
    }

    /**
     * 生产工单异常-原始数据
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductionWorkOrderErrorRecord {
        /**
         * 生产工单
         */
        private String workOrderNumber;
        /**
         * 异常事件
         */
        private String alarmDes;
        /**
         * 上报时间
         */

        private Date reportDate;
        /**
         * 恢复时间
         */

        private Date recoveryTime;
    }


    /**
     * 生产工单调机-原始数据
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductionWorkMonotonerRecord {
        /**
         * 生产工单
         */
        private String workOrderNumber;

        /**
         * 调机事件
         */
        private String eventDefinitionName;
        /**
         * 调机开始时间
         */

        private Date startTime;
        /**
         * 调机结束时间
         */

        private Date endTime;
    }

    /**
     * 生产工单特殊参数, 至美日报需求
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductionWorkSpecialRecord {
        /**
         * 生产工单
         */
        private String workOrderNumber;
        /**
         * 产线
         */
        private String lineName;
        /**
         * 调机车速，即运转车速
         */
        private Double speed;
    }

    /**
     * 作业工单-原始数据
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OperationOrderRecord {
        /**
         * 作业工单
         */
        private String operationNumber;
        /**
         * 作业工单状态
         */
        private String state;
        /**
         * 生产工单
         */
        private String workOrderNumber;
        /**
         * 实际开始时间
         */

        private Date actualStartTime;
        /**
         * 实际完成时间
         */

        private Date actualCompletionTime;
        /**
         * 产线组
         */
        private String gName;
        /**
         * 产线
         */
        private String lineName;
        /**
         * 班次
         */
        private Integer shiftId;
        /**
         * 班次
         */
        private String shiftName;
        /**
         * 产品编码
         */
        private String productionCode;
        /**
         * 产品名称
         */
        private String productionName;
        /**
         * 产品规格
         */
        private String productionStandard;
        /**
         * 主单位
         */
        private String unit;
        /**
         * 副单位
         */
        private String unit2;
        /**
         * 计划生产数量
         */
        private Double planQuantity;
        /**
         * 实际生产数量
         */
        private Double actualProductionQuantity;
        /**
         * 不良数量
         */
        private Double unqualified;
        /**
         * 备注
         */
        private String remark;
    }


    /**
     * 作业工单报工-原始数据
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OperationOrderReportRecord {
        /**
         * 报工方式
         */
        private String reportType;
        /**
         * 产线
         */
        private Integer lineId;
        /**
         * 产线
         */
        private String lineName;
        /**
         * 作业工单号
         */
        private String operationNumber;
        /**
         * 完成数量
         */
        private Double finishCount;
        /**
         * 不合格数量
         */
        private Integer unqualified;
        /**
         * 上报人姓名
         */
        private String reportUserName;
        /**
         * 批次
         */
        private String batch;
        /**
         * 班次
         */
        private Integer shiftId;
        /**
         * 班次
         */
        private String shiftName;
        /**
         * 有效工时
         */
        private Double effectiveHours;
        /**
         * 上报时间
         */
        private Date reportDate;
        /**
         * 更新时间
         */
        private Date updateTime;
        /**
         * 操作员
         */
        private String operator;
        /**
         * 不良描述
         */
        private String defectDesc;
    }

    /**
     * 生产工单上料记录-
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductionWorkFeedRecord {
        /**
         * 生产工单
         */
        private String workOrderNumber;
        /**
         * 产线
         */
        private String lineName;
        /**
         * 工位名称
         */
        private String facName;
        /**
         * 物料编码
         */
        private String materialCode;
        /**
         * 物料名称
         */
        private String materialName;
        /**
         * 数量
         */
        private Double count;
        /**
         * 批次
         */
        private String batch;
        /**
         * 供应商
         */
        private String supplier;
        /**
         * 上料时间
         */
        private Date feedTime;
        /**
         * 上料员
         */
        private String operator;
    }

    /**
     *
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StaffPieceWorkTimeRecord {
        /**
         * 员工账号
         */
        private String employeeCode;
        /**
         * 员工名称
         */
        private String employeeName;
        /**
         * 班次
         */
        private String shift;
        /**
         * 生产工单
         */
        private String workOrderNumber;
        /**
         * 作业工单
         */
        private String operationNumber;
        /**
         * 生产数量
         */
        private Double productionCount;
        /**
         * 工时
         */
        private Double workingHours;
        /**
         * 生产日期
         */
        private Date productionTime;
        /**
         * 上报时间
         */
        private Date reportTime;
    }


    /**
     * 产线产量 - 原始数据
     *
     * @author liangyurong
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ProductionLineOutputRecord {

        /**
         * 产线产量主键id
         */
        private Integer id;

        /**
         * 生产日期
         */
        @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
        private Date time;

        /**
         * 车间名称
         */
        private String gName;

        /**
         * 产线名称 - 对应dfs_production_line表的name字段
         */
        private String name;

        /**
         * 产量
         */
        private Double count;

        /**
         * 不合格数
         */
        private Double unqualified;

    }

    /**
     * 设备运行信息 - 原始数据
     *
     * @author liangyurong
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DeviceRunRecord {

        /**
         * 设备主键id -  dfs_device表的device_id
         */
        private Integer deviceId;

        /**
         * 日期 - dfs_record_device_oee表的record_date
         */
        @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
        private Date recordDate;

        /**
         * 车间名称 - dfs_grid表的gname
         */
        private String gName;

        /**
         * 产线名称 - dfs_production_line表的name
         */
        private String lineName;


        /**
         * 设备名称 -  dfs_device表的device_name
         */
        private String deviceName;

        /**
         * 待机时长 - dfs_record_device_pause表的pause
         */
        private Integer pause;


        /**
         * 停机时长 - dfs_record_device_stop表的stop
         */
        private Integer stop;

        /**
         * 运行时长 - dfs_record_device_run表的running
         */
        private Integer running;


        /**
         * oee - dfs_record_device_oee表的oee
         */
        private Double oee;


        /**
         * 合格率 - dfs_record_device_oee表的yield
         */
        private Double yield;


        /**
         * 性能效率 - dfs_record_device_oee表的performance
         */
        private Double performance;


        /**
         * 时间效率 - dfs_record_device_oee表的time_efficiency
         */
        private Double timeEfficiency;


    }

    /**
     * 车间用电 - 原始数据
     *
     * @author liangyurong
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DeviceUseElectricityRecord {
        /**
         * 设备主键id -  dfs_device表的device_id
         */
        private Integer deviceId;
        /**
         * 日期 - dfs_device_time_period_energy_consumption表的record_date
         */
        @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
        private Date recordDate;
        /**
         * 车间名称 - dfs_grid表的gname
         */
        private String gName;
        /**
         * 用电总计 - dfs_device_time_period_energy_consumption表，计算方式：某个日期所有尖峰平谷的总和
         */
        private BigDecimal consumption;
        /**
         * 尖 - 自定义字段,从dfs_device_time_period_energy_consumption表中统计
         */
        private BigDecimal jian;
        /**
         * 峰 - 自定义字段,从dfs_device_time_period_energy_consumption表中统计
         */
        private BigDecimal feng;
        /**
         * 平 - 自定义字段,从dfs_device_time_period_energy_consumption表中统计
         */
        private BigDecimal ping;
        /**
         * 谷 - 自定义字段,从dfs_device_time_period_energy_consumption表中统计
         */
        private BigDecimal gu;

    }

    /**
     * 工单每日生产表-原始数据
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class WorkOrderDailyProductRecord {
        /**
         * 日期（产出时间）	制造单元名称	生产工单号	产品编码	产品名称	分日计划	完成数量	不良总数	维修数量	单位	客户	客户地址
         */
        private Date productTime;

        private String lineName;

        private String workOrderNumber;

        private String materialCode;
        private String materialName;

        /**
         * 工单分日计划
         */
        private Double workOrderPlan;

        private Double finishCount;

        private Double unqualifiedCount;

        private Double maintainCount;

        private String comp;

        /**
         * 客户
         */
        private String customerName;
        /**
         * 客户地址
         */
        private String customerAddress;
    }

    /**
     * 员工每日生产表-原始数据
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class EmployeeDailyProductRecord {
        /**
         * 生产日期	员工姓名	生产工单号	产品编码	工单分日计划	制造单元类型	制造单元名称	工位	完成数量	完成数量
         */
        private Date productTime;
        private String employeeName;

        private String workOrderNumber;
        private String materialCode;
        /**
         * 工单分日计划
         */
        private Double workOrderPlan;

        private String modelTypeName;
        private String lineName;

        private String facName;

        private Double finishCount;

        private String comp;
    }

    /**
     * 检测报表-原始数据
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class FacDetectionRecord {
        /**
         * 生产工单号	工单名称	关联生产订单	关联销售订单	物料编码	物料名称	物料规格	工厂型号	制造单元名称	工位名称
         * 班别	已检查数	良品数	直通率	不良总数	总不良率	返修良品数	最终良品数	最终良率	生产日期
         */
        private String workOrderNumber;
        private String workOrderName;

        private String saleOrderNumber;

        private String productOrderNumber;

        private String materialCode;

        private String materialName;

        private String standard;

        private String factoryModel;

        private String lineName;

        private String facName;

        private String shiftType;
        /**
         * 已检查数量
         */
        private Integer checkedQuantity;
        /**
         * 良品数
         */
        private Integer qualifiedNumber;
        /**
         * 直通率
         */
        private Double directRate;
        /**
         * 不良品数量
         */
        private Integer defectiveQuantity;
        /**
         * 总不良率
         */
        private Double defectiveRate;
        /**
         * 返修良品数
         */
        private Integer repairQualifiedNumber;
        /**
         * 最终良品数
         */
        private Integer finalQualifiedNumber;
        /**
         * 最终良率
         */
        private Double finalQualifiedRate;

        private Date recordDate;
    }

    /**
     * 返工报表-原始数据
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class InspectReworkRecord {
        /**
         * 生产工单号	 工单名称 关联生产订单	关联销售订单	物料编码	物料名称	物料规格	工厂型号
         * 制造单元名称	工位名称	完成数量	维修数量	上报日期
         */
        private String workOrderNumber;
        private String workOrderName;

        private String saleOrderNumber;

        private String productOrderNumber;

        private String materialCode;

        private String materialName;

        private String standard;

        private String factoryModel;

        private String lineName;

        private String facName;

        private Double finishCount;

        private Integer maintainCount;

        private String reportDate;
    }

}
