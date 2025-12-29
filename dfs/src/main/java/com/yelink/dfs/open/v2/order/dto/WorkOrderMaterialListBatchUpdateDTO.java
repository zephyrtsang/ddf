package com.yelink.dfs.open.v2.order.dto;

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
 * @description 生产工单用料清单批量更新DTO
 *
 * 子物料处理说明：
 * - 支持混合操作：同一个用料清单可以同时包含更新和新增的子物料
 * - 有ID的子物料：进行更新操作，保留现有数据中未传入的字段
 * - 无ID的子物料：进行新增操作，作为新的子物料行处理
 * - 数据保护：现有子物料的未更新字段会被自动保留，避免数据丢失
 * - 重复编码：支持相同物料编码但不同SKU的子物料处理
 *
 * @Date 2025-08-26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderMaterialListBatchUpdateDTO {

    /**
     * 生产工单用料清单列表
     */
    @Schema(description = """
            生产工单用料清单列表，支持批量更新操作。
            每个用料清单的子物料支持混合更新和新增操作：
            - 子物料有ID：更新现有物料，保留未传入的字段
            - 子物料无ID：新增物料行
            """, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "生产工单用料清单列表不能为空")
    @Valid
    private List<WorkOrderMaterialListUpdateInsertDTO> materialLists;

}
