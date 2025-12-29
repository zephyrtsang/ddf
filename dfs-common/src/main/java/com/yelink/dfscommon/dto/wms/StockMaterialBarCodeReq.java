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
public class StockMaterialBarCodeReq {
    @Schema(description = "条码号/标签号")
    private String barCode;
    @Schema(description = "出入库数量")
    private Double count;
    @Schema(description = "备注")
    private String remark;
}
