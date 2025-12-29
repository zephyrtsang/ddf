package com.yelink.dfscommon.dto.dfs;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author sunwu
 * @Date 2023/2/1 10:56
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomRawMaterialsQuantityDTO {

    @Schema(description = "BomRawMaterial的Id")
    private Integer bomRawMaterialId;

    @Schema(description = "BomRawMaterial的物料code")
    private String bomRawMaterialCode;

    /**
     * 领料申请数量
     */
    @Schema(description = "领料申请数量")
    private Double applyQuantity;
    /**
     * 领料数量
     */
    @Schema(description = "领料数量")
    private Double takeOutQuantity;
    /**
     * 退料数量
     */
    @Schema(description = "退料数量")
    private Double returnQuantity;
    /**
     * 当前领用数量
     */
    @Schema(description = "当前领用数量")
    private Double curUseQuantity;

    @Schema(description = "特征参数ID")
    private Integer skuId;
}
