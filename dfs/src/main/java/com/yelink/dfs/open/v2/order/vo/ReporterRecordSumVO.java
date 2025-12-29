package com.yelink.dfs.open.v2.order.vo;


import com.yelink.dfscommon.common.unit.config.UnitFormatColumn;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 报工表VO
 *
 * @author liangyurong
 * @date 2022-08-24
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReporterRecordSumVO {

    /**
     * 完成数量 - 对应报工表的reportCount字段
     */
    @Schema(description = "完成数量 - 对应报工表的reportCount字段")
    @UnitFormatColumn
    private Double finishCountTwo;

    /**
     * 不合格数量 - 对应报工表的reportUnqualified字段
     */
    @Schema(description = "不合格数量 - 对应报工表的reportUnqualified字段")
    @UnitFormatColumn
    private Double unqualifiedTwo;

    /**
     * 上报工时
     */
    @Schema(description = "上报工时")
    private Double effectiveHours;

    /**
     * 计划数量
     */
    @Schema(description = "计划数量")
    @UnitFormatColumn
    private Double planQuantity;

    /**
     * 投入数量
     */
    @Schema(description = "投入数量")
    @UnitFormatColumn
    private Double inputTotal;

    /**
     * 已完成数量
     */
    @Schema(description = "已完成数量")
    @UnitFormatColumn
    private Double finishCount;
    /**
     * 不合格量
     */
    @Schema(description = "不合格量")
    @UnitFormatColumn
    private Double unqualified;
    /**
     * 计划工时
     */
    @Schema(description = "计划工时")
    private Double plannedWorkingHours;

    /**
     * 生产时长
     */
    @Schema(description = "生产时长")
    private Double actualWorkingHours;
    /**
     * 流转时长
     */
    @Schema(description = "流转时长")
    private Double circulationDuration;
}

