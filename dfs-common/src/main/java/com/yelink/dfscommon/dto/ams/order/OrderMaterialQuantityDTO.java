package com.yelink.dfscommon.dto.ams.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderMaterialQuantityDTO {

    /**
     * 关联的物料行ID
     */
    private Integer relateOrderMaterialId;

    /**
     * 出库数量
     */
    private Double outStockQuantity;
    /**
     * 退货数量
     */
    private Double returnQuantity;

}
