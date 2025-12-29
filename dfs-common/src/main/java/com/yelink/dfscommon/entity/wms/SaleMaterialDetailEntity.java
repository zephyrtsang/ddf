package com.yelink.dfscommon.entity.wms;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SaleMaterialDetailEntity {
	private static final long serialVersionUID = -1L;

    @Schema(description = "主键id")
    @TableId(value = "sale_material_detail_id", type = IdType.AUTO)
    private Integer saleMaterialDetailId;
    // 销售出库单-物料表主键
    @Schema(description = "销售出库单-物料表主键")
    private Long saleMaterialId;
    // 实际数量
    @Schema(description = "实际数量")
    private Double realNum;
    // 库存明细表表主键
    @Schema(description = "库存明细表表主键")
    private Integer inventoryDetailId;

    @TableField(exist = false)
    @Schema(description = "数据类型")
    private Integer dataType;

    @TableField(exist = false)
    @Schema(description = "物料明细")
    private StockInventoryDetailEntity stockInventoryDetailEntity;


    @Schema(description = "物料名称")
    @TableField(exist = false)
    private String materialName;

    @TableField(exist = false)
    @Schema(description = "库位库存数")
    private Double stockLocationQuantity;

    @TableField(exist = false)
    @Schema(description = "物料code")
    private String materialCode;

    /**
     * 物料批次
     */
    @TableField(exist = false)
    private String barCode;

    /**
     * 批次默认库存
     */
    @TableField(exist = false)
    private Double count;

    @Schema(description = "skuId")
    @TableField(exist = false)
    private Integer skuId;

    @Schema(description = "sku编码(特征参数)")
    @TableField(exist = false)
    private String skuCode;

    @Schema(description = "sku名称")
    @TableField(exist = false)
    private String skuName;

    @Schema(description = "物料品质")
    @TableField(exist = false)
    private String materialQuality;

    @Schema(description = "是否新增")
    @TableField(exist = false)
    private Boolean isNewAdd;

    @Schema(description = "仓库code")
    @TableField(exist = false)
    private String warehouseCode;

    @Schema(description = "是否是推荐过来")
    @TableField(exist = false)
    private Boolean isCommon;
    @Schema(description = "单据号")
    @TableField(exist = false)
    private String orderNo;
}
