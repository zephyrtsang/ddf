package com.yelink.dfs.open.v2.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 工单关联的仓库字段
 *
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderWarehouseRelationUpdateDTO {

    /**
     * 物料当前库存
     */
    @Schema(description = "物料当前库存")
    private Double currentInventory;

    /**
     * 已领料数
     */
    @Schema(description = "已领料数")
    private Double pickingQuantity;

    /**
     * 已入库数
     */
    @Schema(description = "已入库数")
    private Double inventoryQuantity;



}