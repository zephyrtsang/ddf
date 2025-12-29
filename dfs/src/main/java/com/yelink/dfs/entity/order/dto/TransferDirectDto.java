package com.yelink.dfs.entity.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 直接调拨单
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TransferDirectDto {

    /**
     * 销售订单编码
     */
    private String saleOrderCode;

    /**
     * 客户订单编号
     */
    private String customerOrderNumber;

    /**
     * 物料编码
     */
    private String productCode;

    /**
     * 数量
     */
    private Double count;
}
