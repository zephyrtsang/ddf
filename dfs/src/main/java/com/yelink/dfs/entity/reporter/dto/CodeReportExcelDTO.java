package com.yelink.dfs.entity.reporter.dto;

import com.asyncexcel.core.annotation.DynamicExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.util.Date;

/**
 * 扫码报工记录列表 DTO
 */
@Data
@SuperBuilder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CodeReportExcelDTO {

    /**
     * 生产流水码
     */
    @DynamicExcelProperty
    private String productFlowCode;

    /**
     * 上报工序
     */
    @DynamicExcelProperty
    private String craftProcedureName;

    /**
     * 是否计入报工
     */
    @DynamicExcelProperty
    private String isReport;

    /**
     * 是否计入不良
     */
    @DynamicExcelProperty
    private String isUnqualified;

    /**
     * 是否计入投入
     */
    @DynamicExcelProperty
    private String isInput;

    /**
     * 上报人
     */
    @DynamicExcelProperty
    private String reportByName;

    /**
     * 上报时间
     */
    @DynamicExcelProperty
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date reportTime;

    /**
     * 不良上报人
     */
    @DynamicExcelProperty
    private String unqualifiedByName;

    /**
     * 不良时间
     */
    @DynamicExcelProperty
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date unqualifiedTime;

    /**
     * 工作中心
     */
    @DynamicExcelProperty
    private String workCenterName;

    /**
     * 生产基本单元类型
     */
    @DynamicExcelProperty
    private String workCenterTypeName;

    /**
     * 生产基本单元
     */
    @DynamicExcelProperty
    private String productionBasicUnitName;

    /**
     * 上报位置
     */
    @DynamicExcelProperty
    private String fname;

    /**
     * 工单编号
     */
    @DynamicExcelProperty
    private String workOrderNumber;

    /**
     * 物料编码
     */
    @DynamicExcelProperty
    private String materialCode;

    /**
     * 物料名称
     */
    @DynamicExcelProperty
    private String materialName;

    /**
     * 工单计划数
     */
    @DynamicExcelProperty
    private Double planQuantity;

    /**
     * 工单完成数
     */
    @DynamicExcelProperty
    private Double finishCount;

    /**
     * 工单不合格数
     */
    @DynamicExcelProperty
    private Double unqualified;

    /**
     * 工单投入数
     */
    @DynamicExcelProperty
    private Double inputTotal;

    /**
     * 工单报工系数
     */
    @DynamicExcelProperty
    private Double coefficient;

    /**
     * 工单状态
     */
    @DynamicExcelProperty
    private String stateName;

    /**
     * 关联生产订单号
     */
    @DynamicExcelProperty
    private String productOrderNumber;

    /**
     * 关联销售订单号
     */
    @DynamicExcelProperty
    private String saleOrderNumber;
}
