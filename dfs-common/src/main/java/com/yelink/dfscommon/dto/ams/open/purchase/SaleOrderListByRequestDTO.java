package com.yelink.dfscommon.dto.ams.open.purchase;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/9/24
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SaleOrderListByRequestDTO {

    /**
     * 采购需求单号
     */
    @Schema(description = "采购需求单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> requestNumbers;

    /**
     * 关联单据类型（销售订单-- saleOrder  生产订单-- productOrder）
     */
    @Schema(description = "关联单据类型（销售订单-- saleOrder  生产订单-- productOrder）")
    private String relateType;

}
