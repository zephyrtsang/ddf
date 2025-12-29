package com.yelink.dfscommon.dto.wms;

import com.yelink.dfscommon.constant.wms.StockChangeTypeEnum;
import com.yelink.dfscommon.dto.CommSelectPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Map;

/**
 * @author sunwu
 * 刷新库存数量DTO
 * @Date 2022/8/4 20:12
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class RefreshStockInventoryDTO extends CommSelectPageDTO {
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
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * 关联单据id
     */
    private Integer relatedId;

    /**
     * 进销存枚举
     */
    private StockChangeTypeEnum typeEnum;

    /**
     * 物料数量map
     */
    private Map<String, Double> materialAmount;

}
