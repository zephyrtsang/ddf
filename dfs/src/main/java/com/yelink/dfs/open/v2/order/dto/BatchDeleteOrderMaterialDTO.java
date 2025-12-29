package com.yelink.dfs.open.v2.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 销售订单实体
 * @author zhuangweiqin
 * @Date 2022-08-22 15:15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BatchDeleteOrderMaterialDTO {

    /**
     * 单据物料行id
     */
    @Schema(description = "单据编码",requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "单据编码不能为空")
    private String deleteOrderNumber;


    /**
     * 单据物料行id
     */
    @Schema(description = "单据物料行id",requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "单据物料行id不能为空")
    private Integer deleteLineMaterialId;

}
