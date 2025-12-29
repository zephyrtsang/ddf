package com.yelink.dfscommon.dto.wms;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Schema
@Data
@Builder
public class StockSaleNumberReq {
    @Schema(description = "类型 salesIssueDoc:销售出库单 salesReturnReceiptDoc:销售退货入库单", requiredMode = Schema.RequiredMode.REQUIRED)
    private String type;
    @Schema(description = "销售出入库单号",requiredMode = Schema.RequiredMode.REQUIRED)
    private String orderNo;
}
