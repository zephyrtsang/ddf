package com.yelink.dfscommon.dto.wms;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WarehouseDefaultMaterialReq {
    @Schema(description = "仓库编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String warehouseCode;
    @Schema(description = "物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String materialCode;
    @Schema(description = "skuId")
    private Integer skuId;
}
