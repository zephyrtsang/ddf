package com.yelink.dfscommon.dto.ams.purchase;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author sunwu
 * @Date 2023/6/1 18:23
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseReceiptMaterialQuantityDTO {
    /**
     * 采购收料单号
     */
    private String receiptCode;
    /**
     * 关联的采购收料单物料行ID
     */
    private Integer relateReceiptMaterialId;
    /**
     * 检验合格数量
     */
    private Double qualifiedQuantity;
    /**
     * 检验不合格数量
     */
    private Double unqualifiedQuantity;
}
