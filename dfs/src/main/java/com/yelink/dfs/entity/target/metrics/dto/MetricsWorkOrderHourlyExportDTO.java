package com.yelink.dfs.entity.target.metrics.dto;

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
 * @Date 2023/8/15 16:43
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MetricsWorkOrderHourlyExportDTO {
    // 工单编号	产出数量	检测数量	不良数量	投入数量	在制数量	合格率	是否累加	记录时间	最新统计时间

    @ExcelProperty("工单编号")
    private String workOrderNumber;

    /**
     * 产出数量
     */
    @ExcelProperty("产出数量")
    private Double produceQuantity;

    /**
     * 检测数量
     */
    @ExcelProperty("检测数量")
    private Double inspectionQuantity;

    /**
     * 不良数量
     */
    @ExcelProperty("不良数量")
    private Double unqualifiedQuantity;

    /**
     * 投入数量
     */
    @ExcelProperty("投入数量")
    private Double inputQuantity;

    /**
     * 在制数量
     */
    @ExcelProperty("在制数量")
    private Double makingQuantity;


    /**
     * 合格率 = 工单产出数 / (工单产出数 + 工单不良数) * 100%
     */
    @ExcelProperty(value = "合格率", converter = DoubleToPercentConverter.class)
    private Double qualifiedRate;

    ///**
    // * 是否累加之前的
    // */
    //@ExcelProperty(value = "是否累加", converter = AddOrDelBooleanConverter.class)
    //private Boolean isSum;

    /**
     * 记录时间(取整点) 统计包含整个小时内的
     */
    @ExcelProperty("记录时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date recordTime;

    /**
     * 最新统计时间
     */
    @ExcelProperty("最新统计时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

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
     * 直通数 = 流水码标记为产出的 - (维修记录在此批流水码中且去重)
     */
    @ExcelProperty("直通数")
    private Double directAccessQuantity;
}
