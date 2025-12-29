package com.yelink.dfscommon.dto.wms;

import com.yelink.dfscommon.dto.CommMaterialEntitySelectDTO;
import com.yelink.dfscommon.dto.CommSelectPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author sunwu
 * 上架时，刷新库存数量DTO
 * @Date 2022/8/4 20:12
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class RefreshStackInventoryDTO extends CommSelectPageDTO {
    /**
     * 仓库编码
     */
    @Schema(description = "仓库编码")
    private String warehouseCode;
    /**
     * 仓库id
     */
    @Schema(description = "仓库id")
    private Integer warehouseId;
    /**
     * 库位编码
     */
    @Schema(description = "库位编码")
    private String stockLocationNum;
    /**
     * 库位名称
     */
    @Schema(description = "库位名称")
    private String stockLocationName;
    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;
    /**
     * 原库位
     */
    private String rawStockLocationNum;
    /**
     * 上架数
     */
    private Double stackQuantity;
    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private CommMaterialEntitySelectDTO materialFields;

}
