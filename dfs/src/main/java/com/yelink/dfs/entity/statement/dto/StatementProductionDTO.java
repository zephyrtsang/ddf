package com.yelink.dfs.entity.statement.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.common.sort.SortDTO;
import com.yelink.dfscommon.dto.CommSelectPageDTO;
import com.yelink.dfscommon.utils.converter.DoubleToPercentConverter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 报表中心-生产报表查询类
 *
 * @author sunwu
 * @Date 2023/3/10 9:23
 */
@Data
public class StatementProductionDTO {


    @EqualsAndHashCode(callSuper = true)
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static  class SelectDTO extends CommSelectPageDTO {
        @Schema(description = "日期,时间段")
        private ProductionDailyDTO.TimeRange timeRange;

        @Schema(description = "生产工单编号")
        private String workOrderNumber;
        @Schema(description = "产品编码")
        private String materialCode;
        @Schema(description = "产品名称")
        private String materialName;
        @Schema(description = "产品规格")
        private String materialStandard;
        @Schema(description = "车间名称")
        private String gridName;
        @Schema(description = "工作中心")
        private String workCenterName;
        @Schema(description = "基本生产单元")
        private String productionBasicUnit;
        @Schema(description = "销售订单号")
        private String saleOrderNumber;
        @Schema(description = "生产订单号")
        private String productOrderNumber;
        @Schema(description = "客户编码")
        private String customerCode;
        @Schema(description = "客户名称")
        private String customerName;

        @Schema(description = "销售订单号s")
        private List<String> saleOrderNumbers;
        @Schema(description = "lineIds")
        private List<Integer> lineIds;
        @Schema(description = "生产工单ids")
        private List<Integer> workOrderIds;
        @Schema(description = "工作中心ids")
        private List<Integer> workCenterIds;
        @Schema(description = "物料codes")
        private List<String> materialCodes;

        @Schema(description = "负责人")
        private String magName;
        /**
         * 导出模板的id
         */
        @Schema(description = "导出模板的id")
        private Integer templateId;

        /**
         * 导出模板要填充数据的sheetName
         */
        @Schema(description = "导出模板要填充数据的sheetName")
        private String templateSheetName;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static  class StatementProductionVO {
        @ExcelIgnore
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
        private Date dateTime;
        @ExcelIgnore
        private ProductionDailyDTO.TimeRange timeRange;
        /**
         * 需要导出的日期字段
         */
        @ExcelProperty(value = "生产日期")
        private String productionTime;

        @ExcelProperty(value = "生产工单编号")
        private String workOrderNumber;
        @ExcelProperty(value = "产品编码")
        private String materialCode;
        @ExcelProperty(value = "产品名称")
        private String materialName;
        @ExcelProperty(value = "产品规格")
        private String materialStandard;
        @ExcelProperty("单位")
        private String unit;

        @ExcelProperty("计划数量")
        private Double planQuantity;
        @ExcelProperty("生产数量")
        private Double productQuantity;
        @ExcelProperty("不良数量")
        private Double unqualified;
        @ExcelProperty("合格率")
        private Double passRate;
        @ExcelIgnore
        private Integer lineId;
        @ExcelProperty("车间名称")
        private String gridName;
        @ExcelIgnore
        private Integer deviceId;
        @ExcelIgnore
        private Integer teamId;
        @ExcelIgnore
        private Integer workCenterId;
        @ExcelProperty("工作中心")
        private String workCenterName;
        @ExcelProperty("基本生产单元")
        private String productionBasicUnit;
        @ExcelProperty("负责人")
        private String magName;

        @ExcelProperty("工单计划数量")
        private Double workOrderPlanQuantity;
        @ExcelProperty("工单完成数量")
        private Double workOrderFinishQuantity;
        @ExcelProperty("工单不良数量")
        private Double workOrderUnqualified;
        @ExcelProperty(value = "工单完成率", converter = DoubleToPercentConverter.class)
        private Double workOrderProgress;
        @ExcelProperty(value = "工单合格率", converter = DoubleToPercentConverter.class)
        private Double workOrderPassRate;
        @ExcelProperty("生产订单号")
        private String productOrderNumber;
        @ExcelProperty("销售订单号")
        private String saleOrderNumber;

        @ExcelProperty("客户编码")
        private String customerCode;
        @ExcelProperty("客户名称")
        private String customerName;
        @ExcelProperty("客户地址")
        private String customerAddress;
    }


    /**
     * 生产报表-生产绩效
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WorkOrderEfficiencySelectDTO extends CommSelectPageDTO {
        private ProductionDailyDTO.TimeRange timeRange;
        private String states;

        private String workOrderNumber;
        private String workOrderName;
        private String workCenterName;

        private String materialCode;
        private String materialName;
        private String materialStandard;
        private String lineName;
        private String teamName;
        private String deviceName;
        /**
         * 合格率
         */
        private String passRate;
        /**
         * 绩效
         */
        private String productionEfficiency;

        private List<SortDTO> sortList;

        private String workCenterIds;
        private List<Integer> lineIds;
        private List<Integer> deviceIds;
        private List<Integer> teamIds;
        private List<String> materialCodes;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WorkOrderEfficiencyVO {
        @ExcelProperty("日期")
        @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
        private Date dateTime;
        /**
         * 工单编号
         */
        @ExcelProperty("工单号")
        private String workOrderNumber;
        @ExcelProperty("工单名称")
        private String workOrderName;
        /**
         * 状态
         */
        @ExcelIgnore
        private Integer state;
        @ExcelProperty("状态")
        private String stateName;
        /**
         * 物料编码
         */
        @ExcelProperty("物料编码")
        private String materialCode;
        @ExcelProperty("物料名称")
        private String materialName;
        @ExcelProperty("物料规格")
        private String materialStandard;
        @ExcelIgnore
        private Integer workCenterId;
        @ExcelProperty("工作中心")
        private String workCenterName;
        @ExcelIgnore
        private Integer lineId;
        @ExcelProperty("产线")
        private String lineName;
        @ExcelIgnore
        private String teamId;
        @ExcelProperty("班组")
        private String teamName;
        @ExcelIgnore
        private String deviceId;
        @ExcelProperty("设备")
        private String deviceName;

        @ExcelProperty("标准产能")
        private Double uph;
        @ExcelProperty("理论生产人数")
        private Double hc;
        /**
         * 打卡人数
         */
        @ExcelProperty("在岗人数")
        private Long attendanceNum;

        @ExcelProperty("计划数量")
        private Double planQuantity;

        @ExcelProperty("生产数量")
        private Double finishCount;
        @ExcelIgnore
        private Double unqualified;
        /**
         * 完成率
         */
        @ExcelProperty(value = "达成率", converter = DoubleToPercentConverter.class)
        private Double completionRate;
        /**
         * 合格率
         */
        @ExcelProperty(value = "合格率", converter = DoubleToPercentConverter.class)
        private Double passRate;
        /**
         * 当日计划数
         */
        @ExcelProperty("当日计划数")
        private Double todayPlanQuantity;
        /**
         * 当日生产数
         */
        @ExcelProperty("当日生产数")
        private Double todayFinishCount;
        /**
         * 产出工时, H
         */
        @ExcelProperty("理论产出工时")
        private Double outputHours;
        /**
         * 投入工时==实际产出工时, H
         */
        @ExcelProperty("实际产出工时")
        private Double inputHours;
        /**
         * 绩效
         */
        @ExcelProperty("绩效")
        private Double productionEfficiency;

        /**
         * 不良品记录数量: 流水码去重
         */
        @ExcelProperty("不良品记录数量")
        private Double unqualifiedRecordQuantity;

        /**
         * 不良项记录数量: 流水码不去重
         */
        @ExcelProperty("不良项记录数量")
        private Double unqualifiedRecordItemQuantity;
    }

    /**
     * 销售报表-当前订单明细
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SaleOrderDetailSelectDTO extends CommSelectPageDTO{
        /**
         * 客户名称
         */
        private String customerName;

        private String saleOrderNumber;

        private String salesmanCode;
        private String salesmanName;

        private String materialCode;

        private String materialName;

        private String states;

        /**
         * 导出模板的id
         */
        private Integer templateId;

        /**
         * 导出模板要填充数据的sheetName
         */
        private String templateSheetName;
        /**
         * 下单日期开始时间 yyyy-MM-dd HH:mm:ss
         */
        @Schema(description = "下单日期开始时间 yyyy-MM-dd HH:mm:ss")
        private String orderStartTime;
        /**
         * 下单日期结束时间 yyyy-MM-dd HH:mm:ss
         */
        @Schema(description = "下单日期结束时间 yyyy-MM-dd HH:mm:ss")
        private String orderEndTime;
    }

    @Data
    @Builder
    public static class SaleOrderDetailVO {
        /**
         * 客户名称
         */
        @ExcelProperty("客户")
        private String customerName;
        /**
         * 销售订单号
         */
        @ExcelProperty("销售订单编码")
        private String saleOrderNumber;
        @ExcelIgnore
        private Integer state;
        @ExcelProperty("状态")
        private String stateName;
        /**
         * 销售员
         */
        @ExcelProperty("销售员")
        private String salesmanName;

        @ExcelProperty(value = "产品编码")
        private String materialCode;
        @ExcelProperty(value = "产品名称")
        private String materialName;
        @ExcelProperty(value = "产品规格")
        private String materialStandard;
        /**
         * 销售数量
         */
        @ExcelProperty("销售数量")
        private Double saleQuantity;
        /**
         * 下单日期
         */
        @ExcelProperty("下单日期")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
        private Date orderDate;

        /**
         * 当前库存
         */
        @ExcelProperty("当前库存")
        private Double stockQuantity;
        /**
         * 采购数量 ：销售订单关联的采购需求单（非创建取消状态）
         */
        @ExcelProperty("采购数量")
        private Double purchaseQuantity;
        /**
         * 计划生产数量
         */
        @ExcelProperty("计划生产数量")
        private Double planProductionQuantity;
        /**
         * 排产数量
         */
        @ExcelProperty("排产数量")
        private Double scheduledProductionQuantity;
        /**
         * 已生产数量
         */
        @ExcelProperty("已生产数量")
        private Double productionQuantity;
        /**
         * 不合格数
         */
        @ExcelProperty("不合格数")
        private Double unqualifiedQuantity;
        /**
         * 出货申请数量
         */
        @ExcelProperty("出货申请数量")
        private Double appliedShipmentQuantity;
        /**
         * 已发货数量
         */
        @ExcelProperty("已发货数量")
        private Double appliedQuantity;
        /**
         * 未发货数量
         */
        @ExcelProperty("未发货数量")
        private Double notDeliveredQuantity;
        /**
         * 延期数量: 销售订单物料数量-销售订单关联的出货申请物料数量（出货申请非创建和取消态，且出货时间小于销售订单的要货时间）
         */
        @ExcelProperty("延期数量")
        private Double deferredQuantity;
    }

    /**
     * 订单进度
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SaleOrderProgressSelectDTO
            extends CommSelectPageDTO{
        /**
         * 客户名称
         */
        private String customerName;

        private String saleOrderNumber;

        private String states;

        /**
         * 销售员
         */
        private String salesmanCode;
        private String salesmanName;

        private String materialCode;

        private String workOrderNumber;

        /**
         * 导出模板的id
         */
        private Integer templateId;

        /**
         * 导出模板要填充数据的sheetName
         */
        private String templateSheetName;
    }

    @Data
    @Builder
    public static class SaleOrderProgressVO {
        /**
         * 客户名称
         */
        @ExcelProperty("客户")
        private String customerName;
        /**
         * 销售订单号
         */
        @ExcelProperty("销售订单编码")
        private String saleOrderNumber;
        @ExcelIgnore
        private Integer state;
        @ExcelProperty("状态")
        private String stateName;
        /**
         * 销售员
         */
        @ExcelProperty("销售员")
        private String salesmanName;

        @ExcelProperty(value = "产品编码")
        private String materialCode;
        //@ExcelProperty(value = "产品名称")
        //private String materialName;
        //@ExcelProperty(value = "产品规格")
        //private String materialStandard;

        @ExcelProperty("生产工单")
        private String workOrderNumber;
        /**
         * 工单
         * 计划生产数量
         */
        @ExcelProperty("计划生产数量")
        private Double planProductionQuantity;
        /**
         * 已生产数量
         */
        @ExcelProperty("已生产数量")
        private Double productionQuantity;
        /**
         * 不合格数
         */
        @ExcelProperty("不合格数")
        private Double unqualifiedQuantity;
        /**
         * 入库数量
         */
        @ExcelProperty("入库数量")
        private Double inputCount;
        /**
         * 达成率
         */
        @ExcelProperty(value = "达成率", converter = DoubleToPercentConverter.class)
        private Double completionRate;
        /**
         * 合格率
         */
        @ExcelProperty(value = "合格率", converter = DoubleToPercentConverter.class)
        private Double passRate;
    }


    /**
     * 销售报表	订单质量追踪
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class SaleOrderQualityTraceSelectDTO  extends CommSelectPageDTO{
        private ProductionDailyDTO.TimeRange timeRange;

        private String saleOrderNumber;
        private String states;

        private String workCenterId;
        private String workCenterName;
        private String lineName;
        private String materialCode;
        private String workOrderNumber;

        /**
         * 导出模板的id
         */
        private Integer templateId;

        /**
         * 导出模板要填充数据的sheetName
         */
        private String templateSheetName;
    }

    @Data
    @Builder
    public static class SaleOrderQualityTraceVO {
        @ExcelProperty("日期")
        @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
        private Date dateTime;
        /**
         * 销售订单编码
         */
        @ExcelProperty("销售订单编码")
        private String saleOrderNumber;
        @ExcelIgnore
        private Integer state;
        @ExcelProperty("状态")
        private String stateName;

        @ExcelProperty("工作中心")
        private String workCenterName;
        @ExcelProperty("产线")
        private String lineName;

        @ExcelProperty(value = "产品编码")
        private String materialCode;
        //@ExcelProperty(value = "产品名称")
        //private String materialName;
        @ExcelProperty(value = "产品规格")
        private String materialStandard;

        /**
         * 工单编号
         */
        @ExcelProperty("工单编号")
        private String workOrderNumber;

        /**
         * 产出数
         */
        @ExcelProperty("产出数")
        private Double outputCount;
        /**
         * 产线开工时间
         */
        @ExcelProperty("产线开工时间")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
        private Date lineProductionStartTime;

        /**
         * 不良品记录数量: 流水码去重
         */
        @ExcelProperty("不良品记录数量")
        private Double unqualifiedRecordQuantity;
        /**
         * 不良项记录数量: 流水码不去重
         */
        @ExcelProperty("不良项记录数量")
        private Double unqualifiedRecordItemQuantity;

        /**
         * 第一个小时合格率
         */
        @ExcelProperty(value = "第1个小时合格率", converter = DoubleToPercentConverter.class)
        private Double oneHourPassRate;
        /**
         * 第2个小时合格率
         */
        @ExcelProperty(value = "第2个小时合格率", converter = DoubleToPercentConverter.class)
        private Double twoHourPassRate;
        /**
         * 第3个小时合格率
         */
        @ExcelProperty(value = "第3个小时合格率", converter = DoubleToPercentConverter.class)
        private Double threeHourPassRate;
        /**
         * 第4个小时合格率
         */
        @ExcelProperty(value = "第4个小时合格率", converter = DoubleToPercentConverter.class)
        private Double fourHourPassRate;
        /**
         * 第5个小时合格率
         */
        @ExcelProperty(value = "第5个小时合格率", converter = DoubleToPercentConverter.class)
        private Double fiveHourPassRate;
        /**
         * 第6个小时合格率
         */
        @ExcelProperty(value = "第6个小时合格率", converter = DoubleToPercentConverter.class)
        private Double sixHourPassRate;
        /**
         * 第7个小时合格率
         */
        @ExcelProperty(value = "第7个小时合格率", converter = DoubleToPercentConverter.class)
        private Double sevenHourPassRate;
        /**
         * 第8个小时合格率
         */
        @ExcelProperty(value = "第8个小时合格率", converter = DoubleToPercentConverter.class)
        private Double eightHourPassRate;
        /**
         * 第9个小时合格率
         */
        @ExcelProperty(value = "第9个小时合格率", converter = DoubleToPercentConverter.class)
        private Double nineHourPassRate;
        /**
         * 第10个小时合格率
         */
        @ExcelProperty(value = "第10个小时合格率", converter = DoubleToPercentConverter.class)
        private Double tenHourPassRate;
        /**
         * 第11个小时合格率
         */
        @ExcelProperty(value = "第11个小时合格率", converter = DoubleToPercentConverter.class)
        private Double elevenHourPassRate;
        /**
         * 第12个小时合格率
         */
        @ExcelProperty(value = "第12个小时合格率", converter = DoubleToPercentConverter.class)
        private Double twelveHourPassRate;
    }
}
