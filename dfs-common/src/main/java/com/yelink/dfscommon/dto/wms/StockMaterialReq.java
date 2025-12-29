package com.yelink.dfscommon.dto.wms;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Schema
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StockMaterialReq {
    @Schema(description = "物料编号")
    private String materialCode;
    @Schema(description = "物料批次")
    private List<StockMaterialBarCodeReq> barcodeList;
}
