package com.yelink.dfscommon.dto.wms;

import com.yelink.dfscommon.constant.wms.StockInputOrOutputTypeEnum;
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
public class StockReq {
    @Schema(description = "出入库单据ID")
    private Integer orderId;
    @Schema(description = "出入库单据编号")
    private String orderNo;
    @Schema(description = "出入库单据类型")
    private StockInputOrOutputTypeEnum orderType;
    @Schema(description = "仓库ID")
    private Long warehouseId;
    @Schema(description = "操作人（当前用户）")
    private String username;
    @Schema(description = "物料列表")
    private List<StockMaterialReq> materialList;
}
