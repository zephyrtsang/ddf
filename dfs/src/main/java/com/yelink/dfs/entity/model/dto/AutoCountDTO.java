package com.yelink.dfs.entity.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.target.record.ReportDayCountEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;


/**
 * @Description: 输入工单产量前显示采集器数量
 * @Author: zengzhengfu
 * @Date: 2021/9/11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AutoCountDTO {

    /**
     * 计数器上报数量
     */
    @Schema(description = "计数器上报数量")
    private Double autoCount;

    /**
     * 计数器上报不良数
     */
    @Schema(description = "计数器上报不良数")
    private Double autoUnqualified;
    /**
     * 上次点击报工按钮的时间
     */
    @Schema(description = "上次点击报工按钮的时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date autoCountRecordTime;

    /**
     * 有效工时
     */
    @Schema(description = "有效工时")
    private Double effectiveHours;
    /**
     * 参考工时
     */
    @Schema(description = "参考工时")
    private Double referenceHours;

    /**
     * 工单已完成数量
     */
    @Schema(description = "工单已完成数量")
    private Double workOrderFinishCount;

    /**
     * 工单不良数量
     */
    @Schema(description = "工单不良数量")
    private Double workOrderUnqualified;

    /**
     * 工单已报有效工时
     */
    @Schema(description = "工单已报有效工时")
    private Double workOrderEffectiveHours;

    /**
     * 今日产线已完成数量
     */
    @Schema(description = "今日产线已完成数量")
    private Double lineFinishCount;

    /**
     * 今日产线不良数量
     */
    @Schema(description = "今日产线不良数量")
    private Double lineUnqualified;

    /**
     * 今日产线已报有效工时
     */
    @Schema(description = "今日产线已报有效工时")
    private Double lineEffectiveHours;

    /**
     * 本次报工计数器每日累加值
     */
    @Schema(description = "本次报工计数器每日累加值")
    private List<ReportDayCountEntity> reportDayCountList;

}
