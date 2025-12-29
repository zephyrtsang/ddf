package com.yelink.dfs.open.v1.workOrder.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/10/27
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class SaleOrderDTO {

    /**
     * 销售订单id
     */
    @Schema(description = "销售订单id")
    private Integer saleOrderId;

    /**
     * 销售订单编号
     */
    @Schema(description = "销售订单编号")
    private String saleOrderNumber;

}
