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
public class PurchaseMaterialQuantityDTO {
    /**
     * 采购订单
     */
    private String purchaseCode;
    /**
     * 关联的采购订单物料行ID
     */
    private Integer relatePurchaseMaterialId;
    /**
     * 检验合格数量
     */
    private Double qualifiedQuantity;
    /**
     * 检验不合格数量
     */
    private Double unqualifiedQuantity;
}
