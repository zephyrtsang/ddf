package com.yelink.dfscommon.dto.ams.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description: 销售订单物料相关数量实体类
 * @Author: zhuang
 * @Date: 2022/3/3
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SaleOrderMaterialQuantityDTO {

    /**
     * 关联的销售订单物料行ID
     */
    private Integer relateSaleOrderMaterialId;

    /**
     * 排产数量
     */
    private Double scheduledProductionQuantity;
    /**
     * 生产数量
     */
    private Double productionQuantity;
    /**
     * 不合格数量
     */
    private Double unqualifiedQuantity;
    /**
     * 出货申请数量
     */
    private Double appliedShipmentQuantity;
    /**
     * 出货数量
     */
    private Double appliedQuantity;
    /**
     * 出库数量
     */
    private Double outStockQuantity;
    /**
     * 退货数量
     */
    private Double returnQuantity;

}
