package com.yelink.dfscommon.entity.wms;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@TableName("wms_stock_material_detail_list")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StockMaterialDetailListEntity  {
    private static final long serialVersionUID = -1L;

    // 主键id
    @Schema(description = "主键id")
    @TableId(value = "stock_material_detail_id", type = IdType.AUTO)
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

    //condition
    // 1:aa 2:bb 3:cc
    @TableField(exist = false)
    private Integer dataType;

    @TableField(exist = false)
    StockInventoryDetailEntity stockInventoryDetailEntity;



    @TableField(exist = false)
    String materialCode;


    @TableField(exist = false)
    Double stockLocationQuantity;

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

    @Schema(description = "仓库code")
    @TableField(exist = false)
    private String warehouseCode;

    @Schema(description = "是否是推荐过来")
    @TableField(exist = false)
    private Boolean isCommon;

    @Schema(description = "单号")
    @TableField(exist = false)
    private String orderNo;

}
