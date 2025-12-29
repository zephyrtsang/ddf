package com.yelink.dfs.open.v2.order.dto;

import com.yelink.dfs.open.v1.workOrder.dto.WorkOrderUpdateInsertDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author AI Assistant
 * @description 生产工单批量新增DTO
 * @Date 2025-08-15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderBatchInsertDTO {

    /**
     * 生产工单列表
     */
    @Schema(description = "生产工单列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "生产工单列表不能为空")
    @Valid
    private List<WorkOrderUpdateInsertDTO> workOrders;

}
