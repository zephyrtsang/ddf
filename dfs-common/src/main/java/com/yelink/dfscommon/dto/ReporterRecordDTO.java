package com.yelink.dfscommon.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 作业工单报工记录-请求DTO
 * @author liangyurong
 * @date 2022-08-30 10:23
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReporterRecordDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    // 工单表
    /**
     * 生产工单编号
     */
    @Schema(description = "生产工单编号")
    private String workOrderNumber;
    /**
     * 状态
     */
    @Schema(description = "状态")
    private String state;
    /**
     * 物料编号
     */
    @Schema(description = "物料编号")
    private String materialCode;
    /**
     * 工序名称
     */
    @Schema(description = "工序名称")
    private String craftName;
    /**
     * 制造单元模型名称
     */
    @Schema(description = "制造单元模型名称")
    private String lineModelName;
    /**
     * 制造单元模型名称
     */
    @Schema(description = "制造单元模型名称，多个按英文逗号分隔")
    private String lineModelNames;
    /**
     * 产线名称
     */
    @Schema(description = "产线名称")
    private String lineName;
    /**
     * 产线名称
     */
    @Schema(description = "产线名称，多个按英文逗号分隔")
    private String lineNames;
    /**
     * 开始时间-开始
     */
    @Schema(description = "开始时间-开始")
    private String startDateStart;
    /**
     * 开始时间-结束
     */
    @Schema(description = "开始时间-结束")
    private String startDateEnd;
    /**
     * 截止时间-开始
     */
    @Schema(description = "截止时间-开始")
    private String endDateStart;
    /**
     * 截止时间-结束
     */
    @Schema(description = "截止时间-结束")
    private String endDateEnd;
    /**
     * 实际开始时间-开始时间
     */
    @Schema(description = "实际开始时间-开始时间")
    private String actualStartDateStart;
    /**
     * 实际开始时间-结束时间
     */
    @Schema(description = "实际开始时间-结束时间")
    private String actualStartDateEnd;
    /**
     * 实际结束时间-开始时间
     */
    @Schema(description = "实际结束时间-开始时间")
    private String actualEndDateStart;
    /**
     * 实际结束时间-结束时间
     */
    @Schema(description = "实际结束时间-结束时间")
    private String actualEndDateEnd;
    /**
     * 生产订单号
     */
    @Schema(description = "生产订单号")
    private String orderNumber;

    /**
     * 生产订单号：精准查询
     */
    @Schema(description = "生产订单号")
    private String fullOrderNumber;
    /**
     * 生产订单号,精确查询
     */
    @Schema(description = "生产订单号")
    private String productOrderNumber;
    /**
     * 销售订单号
     */
    @Schema(description = "销售订单号")
    private String saleOrderNumber;

    /**
     * 作业工单号 - 作业工单表
     */
    @Schema(description = "作业工单号 - 作业工单表")
    private String operationNumber;

    // 报工表
    /**
     * 上报方式
     */
    @Schema(description = "上报方式")
    private String type;
    /**
     * 批次
     */
    @Schema(description = "批次")
    private String batch;
    /**
     * 载具号
     */
    @Schema(description = "载具号")
    private String vehicleCode;
    /**
     * 班次名称
     */
    @Schema(description = "班次名称")
    private String shiftType;
    /**
     * 不良描述
     */
    @Schema(description = "不良描述")
    private String defectDesc;
    /**
     * 报工时间-开始时间
     */
    @Schema(description = "报工时间-开始时间")
    private String reportDateStartDate;
    /**
     * 报工时间-结束时间
     */
    @Schema(description = "报工时间-结束时间")
    private String reportDateEndDate;
    /**
     * 操作员
     */
    @Schema(description = "操作员")
    private String operator;
    /**
     * 上报人
     */
    @Schema(description = "上报人")
    private String userNickname;
    /**
     * 上报时间-开始时间
     */
    @Schema(description = "上报时间-开始时间")
    private String createTimeStartDate;
    /**
     * 上报时间-结束时间
     */
    @Schema(description = "上报时间-结束时间")
    private String createTimeEndDate;

    // 物料表
    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String materialName;

    // 其他
    /**
     * 当前页
     */
    @Schema(description = "当前页")
    private Integer current;
    /**
     * 当前页展示数量
     */
    @Schema(description = "当前页展示数量")
    private Integer size;

    /**
     * 工作中心id
     */
    @Schema(description = "工作中心id")
    private String workCenterId;

    /**
     * 工序Id(多个逗号分割)
     */
    @Schema(description = "工序Id(多个逗号分割)")
    private String procedureIds;


    /**
     * 客户名称
     */
    @Schema(description = "客户名称")
    private String customerName;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private MaterialEntitySelectDTO materialFields = new MaterialEntitySelectDTO();;

    @Schema(description = "工单的上报类型")
    private String orderReportType;

    @Schema(description = "委外供应商编码")
    private String supplierCode;
    @Schema(description = "委外供应商名称")
    private String supplierName;

}


