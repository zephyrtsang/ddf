package com.yelink.dfs.open.v2.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author AI Assistant
 * @description 生产工单用料清单物料行批量删除DTO
 * @Date 2025-08-26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderMaterialListMaterialBatchDeleteDTO {

    /**
     * 生产工单用料清单物料行ID列表
     */
    @Schema(description = "生产工单用料清单物料行ID列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "生产工单用料清单物料行ID列表不能为空")
    private List<Integer> materialIds;

}
