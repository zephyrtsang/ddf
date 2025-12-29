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
public class MetricsWorkOrderDailyExportDTO {
    //工单编号	当日计划数量	当日产出数量	当日不良数量	当日入库数量	当日直通数量	当日开工时间
    // 当日在岗人数	实际投入工时	理论产出工时	当日合格率	生产效率	绩效
    //当日返修数	当日返修良品数	当日返修率	记录日期	最新统计时间

    @ExcelProperty("工单编号")
    private String workOrderNumber;

    @ExcelProperty("当日计划数量")
    private Double planQuantity;

    @ExcelProperty("当日产出数量")
    private Double produceQuantity;

    /**
     * 不良数量
     */
    @ExcelProperty("当日不良数量")
    private Double unqualifiedQuantity;


    /**
     * 直通数量
     */
    @ExcelProperty("当日直通数量")
    private Double directAccessQuantity;



    /**
     * 当日在岗人数
     */
    @ExcelProperty("当日在岗人数")
    private Double workingPeopleQuantity;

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
     * 当日合格率 = 工单产出数 / (工单产出数 + 工单不良数) * 100%
     */
    @ExcelProperty(value = "当日合格率", converter = DoubleToPercentConverter.class)
    private Double qualifiedRate;

    /**
     * 生产效率 = 实际产出工时 / 理论投入工时 * 100%
     */
    @ExcelProperty(value = "生产效率", converter = DoubleToPercentConverter.class)
    private Double productEfficiencyRate;

    /**
     * 绩效 = 生产效率 - 1
     */
    @ExcelProperty("绩效")
    private Double achievements;

    /**
     * 返修数： 单品去重计数
     */
    @ExcelProperty("当日返修数")
    private Double repairQuantity;

    /**
     * 返修良品数（维修判定: 不报废的单品计数）
     */
    @ExcelProperty("当日返修良品数")
    private Double repairQualifiedQuantity;

//    /**
//     * 当日返修率 = 返修数 / (工单产出数 + 返修数 - 返修良品数)
//     */
//    @ExcelProperty(value = "当日返修率", converter = DoubleToPercentConverter.class)
//    private Double repairQuantityRate;


    /**
     * 记录日期
     */
    @ExcelProperty("记录日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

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
