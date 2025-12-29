package com.yelink.dfs.entity.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * 采购退料单物料分页统计DTO
 *
 * @author cwp  
 * @date 2025/8/27
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderMaterialListPageDTO {

    /**
     * 总计划数量
     */
    private BigDecimal totalPlanQuantity = BigDecimal.ZERO;

    /**
     * 总实际数量
     */
    private BigDecimal totalActualQuantity = BigDecimal.ZERO;

    /**
     * 总领用数量
     */
    private BigDecimal totalPickQuantity = BigDecimal.ZERO;

    /**
     * 总退料数量
     */
    private BigDecimal totalReturnQuantity = BigDecimal.ZERO;

    /**
     * 总累计计划数量
     */
    private BigDecimal totalAccumulatePlanQuantity = BigDecimal.ZERO;

    /**
     * 总累计领用数量
     */
    private BigDecimal totalAccumulatePickQuantity = BigDecimal.ZERO;

    /**
     * 总未领数量
     */
    private BigDecimal totalUnpickedQuantity = BigDecimal.ZERO;
}