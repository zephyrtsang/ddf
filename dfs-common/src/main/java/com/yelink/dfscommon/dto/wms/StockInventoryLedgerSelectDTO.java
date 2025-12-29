package com.yelink.dfscommon.dto.wms;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author sunwu
 * @Date 2024/1/27 18:21
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class StockInventoryLedgerSelectDTO {
    /**
     * 物料编号
     */
    private String productCode;

    private Integer skuId;

    /**
     * 物料编号多个编码
     */
    private List<String> materialCodes;

    /**
     * 仓库编号
     */
    @Schema(description = "仓库编号")
    private String warehouseCode;
    /**
     * 多个仓库编号
     */
    @Schema(description = "多个仓库编号")
    private List<String> warehouseCodes;

    @Schema(description = "业务单元编码")
    private String businessUnitCode;
}
