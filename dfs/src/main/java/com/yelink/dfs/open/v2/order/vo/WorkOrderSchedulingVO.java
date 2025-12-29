package com.yelink.dfs.open.v2.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 工单关联的排程对象
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class WorkOrderSchedulingVO {

    /**
     * 排程顺序
     */
    @Schema(description = "排程顺序")
    private Integer schedulingSequence;

    /**
     * 排程状态
     */
    @Schema(description = "排程状态(0-不可排、1-待排产、2-已排产、3-已完成、4-已取消、5-部分排产)")
    private Integer schedulingState;

    /**
     * 排程状态名称
     */
    @Schema(description = "排程状态名称")
    private String schedulingStateName;

    /**
     * 排程数量
     */
    @Schema(description = "排程数量")
    private Double schedulingCount;

}
