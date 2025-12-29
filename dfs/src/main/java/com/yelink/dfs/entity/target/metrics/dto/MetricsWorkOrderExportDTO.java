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
public class MetricsWorkOrderExportDTO {
    // 工单编号	计划数量	产出数量	不良数量	实际产能	实际投入工时	理论产出工时	停线时长	达成率	合格率	生产效率	绩效	返修数
    // 返修良品数	返修率	记录日期	最新统计时间

    @ExcelProperty("工单编号")
    private String workOrderNumber;

    /**
     * 计划数量
     */
    @ExcelProperty("计划数量")
    private Double planQuantity;

    /**
     * 产出数量
     */
    @ExcelProperty("产出数量")
    private Double produceQuantity;

    /**
     * 不良数量
     */
    @ExcelProperty("不良数量")
    private Double unqualifiedQuantity;

    /**
     * 实际产能 = 工单产出数 / 实际投入工时
     */
    @ExcelProperty("实际产能")
    private Double actualCapacity;

    /**
     * 实际投入工时
     */
    @ExcelProperty("实际投入工时")
    private Double actualWorkingHour;

    /**
     * 理论产出工时 = 工单产出数 / 标准产能 * 理论生产人数
     */
    @ExcelProperty("理论产出工时")
    private Double theoryWorkingHour;

    /**
     * 停线时长
     */
    @ExcelProperty("停线时长")
    private Double stopLineHour;

    /**
     * 达成率 = 工单产出数 / 工单计划数 * 100%
     */
    @ExcelProperty(value = "达成率", converter = DoubleToPercentConverter.class)
    private Double finishRate;

    /**
     * 合格率 = 工单产出数 / (工单产出数 + 工单不良数) * 100%
     */
    @ExcelProperty(value = "合格率", converter = DoubleToPercentConverter.class)
    private Double qualifiedRate;

    /**
     * 生产效率 = 实际产出工时 / 理论投入工时 * 100%
     */
    @ExcelProperty(value = "生产效率", converter = DoubleToPercentConverter.class)
    private Double productEfficiencyRate;

    /**
     * 绩效 = 生产效率 - 1
     */
    @ExcelProperty(value = "绩效", converter = DoubleToPercentConverter.class)
    private Double achievements;

    /**
     * 返修数： 单品去重计数
     */
    @ExcelProperty("返修数")
    private Double repairQuantity;

    /**
     * 返修良品数（维修判定: 不报废的单品计数）
     */
    @ExcelProperty("返修良品数")
    private Double repairQualifiedQuantity;

    /**
     * 返修率 = 返修数 / (工单产出数 + 返修数 - 返修良品数)
     */
    @ExcelProperty(value = "返修率", converter = DoubleToPercentConverter.class)
    private Double repairQuantityRate;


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

}
