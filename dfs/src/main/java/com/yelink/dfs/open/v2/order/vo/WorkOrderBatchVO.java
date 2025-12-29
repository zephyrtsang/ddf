package com.yelink.dfs.open.v2.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description: 工单批次对象
 * @Author: zengzhengfu
 * @Date: 2022/10/27
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class WorkOrderBatchVO {

    @Schema(description = "计划批数")
    private Double plannedBatches;

    @Schema(description = "每批计划数")
    private Double plansPerBatch;

    @Schema(description = "实际批数")
    private Double actualBatches;

    @Schema(description = "关联的批次计划总数")
    private Double relatedBarCodePlanSum;

}
