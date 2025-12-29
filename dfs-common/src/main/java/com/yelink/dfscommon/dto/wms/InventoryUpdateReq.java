package com.yelink.dfscommon.dto.wms;

import com.yelink.dfscommon.constant.wms.StockChangeTypeEnum;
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
public class InventoryUpdateReq {
    @Schema(description = "仓库ID")
    private Double warehouseId;
    @Schema(description = "库位编码")
    private String stockLocationNum;
    @Schema(description = "物料编码")
    private String materialCode;
    @Schema(description = "数量")
    private Double amount;
    @Schema(description = "关联单据ID")
    private String relateId;
    @Schema(description = "变更类型")
    private StockChangeTypeEnum changeType;

    public Double getAmount() {
        return amount == null ? 0.0 : amount;
    }
}
