package com.yelink.dfscommon.dto.wms;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class StockMaterialDetailListDTO {
    // 主键id
    @Schema(description = "主键id")
    private Integer stockMaterialDetailId;
    // 出库物料表主键
    @Schema(description = "出库物料表主键")
    private Integer stockMaterialId;
    // 实际数量
    @Schema(description = "实际数量")
    private Double realNum;
    // 库存明细表表主键
    @Schema(description = "库存明细表表主键")
    private Integer inventoryDetailId;

    @Schema(description = "物料品质 0-不合格 1-合格")
    @TableField(exist = false)
    private String materialQuality;

    @Schema(description = "仓库编码")
    @TableField(exist = false)
    private String warehouseCode;
}
