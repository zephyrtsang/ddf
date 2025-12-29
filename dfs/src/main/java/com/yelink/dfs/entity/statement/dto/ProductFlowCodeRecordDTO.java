package com.yelink.dfs.entity.statement.dto;

import com.yelink.dfs.entity.code.ProductFlowCodeRecordEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author sunwu
 * @Date 2023/5/17 18:32
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ProductFlowCodeRecordDTO extends ProductFlowCodeRecordEntity {
    /**
     * 工单关联-销售订单号
     */
    @Schema(description = "销售订单号")
    private String saleOrderNumber;
    /**
     * 销售订单号-客户名称
     */
    @Schema(description = "客户名称")
    private String customer;

    /**
     * 销售订单号-客户编号
     */
    @Schema(description = "客户编号")
    private String customerCode;
}
