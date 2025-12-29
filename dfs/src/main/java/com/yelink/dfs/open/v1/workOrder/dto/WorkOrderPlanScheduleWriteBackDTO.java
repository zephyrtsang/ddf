package com.yelink.dfs.open.v1.workOrder.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 工单计划的排程回写
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderPlanScheduleWriteBackDTO {

    @Valid
    @NotNull
    private List<WorkOrderPlanScheduleWriteBackDetailDTO> detail;
}
