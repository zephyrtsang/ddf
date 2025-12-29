package com.yelink.dfs.open.v1.order.dto;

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
 * @Date: 2022/9/24
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class StockDeliveryDetailDTO {

    /**
     * 发货申请单号
     */
    @Schema(description = "发货申请单号", requiredMode = Schema.RequiredMode.REQUIRED)
    protected String sendNumber;

}
