package com.yelink.dfs.entity.statement.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.utils.converter.DoubleToPercentConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2024/2/29 11:00
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderOverviewDTO {
    /**
     * 工单
     */
    @ExcelProperty(value = "生产工单号")
    private String workOrderNumber;
    @ExcelIgnore
    private Integer state;
    @ExcelProperty(value = "状态")
    private String stateName;
    @ExcelProperty(value = "物料编码")
    private String materialCode;
    @ExcelProperty(value = "物料名称")
    private String materialName;

    @ExcelProperty(value = "车间")
    private String gridName;
    @ExcelProperty(value = "产线")
    private String lineName;
    @ExcelIgnore
    private Integer lineId;
    @ExcelProperty(value = "班组")
    private String teamName;
    @ExcelIgnore
    private Integer teamId;
    @ExcelProperty(value = "设备")
    private String deviceName;
    /**
     * 关联资源
     */
    @ExcelProperty(value = "关联资源")
    private String relevanceName;

    /**
     * 生产订单号
     */
    @ExcelProperty(value = "生产订单号")
    private String productOrderNumber;
    /**
     * 销售订单号
     */
    @ExcelProperty(value = "销售订单号")
    private String saleOrderNumber;

    /**
     * 计划数量
     */
    @ExcelProperty(value = "计划数量")
    private Double planQuantity;

    /**
     * 计划开始时间
     */
    @ExcelProperty(value = "计划开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planStartDate;
    /**
     * 计划完成时间
     */
    @ExcelProperty(value = "计划完成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planEndDate;
    /**
     * 实际开始时间
     */
    @ExcelProperty(value = "实际开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualStartDate;
    /**
     * 实际完成时间
     */
    @ExcelProperty(value = "实际完成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualEndDate;

    /**
     * 投入数
     */
    @ExcelProperty(value = "投入数")
    private Double inputTotal;
    /**
     * 产出数
     */
    @ExcelProperty(value = "产出数")
    private Double produceQuantity;
    /**
     * 不良数
     */
    @ExcelProperty(value = "不良数")
    private Double unqualifiedQuantity;
    /**
     * 不良项记录数量
     */
    @ExcelProperty(value = "不良项记录数量")
    private Double unqualifiedRecordItemQuantity;
    /**
     * 不良品记录数量
     */
    @ExcelProperty(value = "不良品记录数量")
    private Double unqualifiedRecordQuantity;

    /**
     * 维修品数，返修数
     */
    @ExcelProperty(value = "维修品数")
    private Double repairQuantity;

    /**
     * 单品理论工时
     */
    @ExcelProperty(value = "单品理论工时")
    private Double theoryHour;
    /**
     * 产出理论工时
     */
    @ExcelProperty(value = "产出理论工时")
    private Double produceTheoryHour;

    /**
     * 合格率
     */
    @ExcelProperty(value = "合格率", converter = DoubleToPercentConverter.class)
    private Double qualifiedRate;
    /**
     * 完成率
     */
    @ExcelProperty(value = "完成率", converter = DoubleToPercentConverter.class)
    private Double finishRate;

}
