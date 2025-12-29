package com.yelink.dfscommon.dto.wms;

import com.baomidou.mybatisplus.annotation.TableField;
import com.yelink.dfscommon.entity.wms.SaleMaterialDetailEntity;
import com.yelink.dfscommon.entity.wms.StockInventoryDetailEntity;
import com.yelink.dfscommon.entity.wms.StockInventoryRecordEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * Description :
 *
 * @author : zcz
 * Create Date : 2022/11/8 0008 下午 23:54
 **/
@Schema
@Data
public class SaleMaterialRes {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "关联销售订单物料行ID")
    private Integer relateOrderMaterialId;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String code;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String name;

    /**
     * 物料规格
     */
    @Schema(description = "物料规格")
    private String standard;

    /**
     * 计划数量
     */
    @Schema(description = "计划数量")
    private BigDecimal planNum;

    /**
     * 实际数量
     */
    @Schema(description = "实际数量")
    private BigDecimal actualNum;

    /**
     * 物料单位
     */
    @Schema(description = "物料单位")
    private String company;

    /**
     * 仓库有无物料 0-无 1-有
     */
    @Schema(description = "仓库有无物料 0-无 1-有")
    private Integer warehouseHaveMaterial;

    /**
     * 物料扩展字段
     */
    @Schema(description = "物料扩展字段")
    private String extend;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 是否有批次 0-无 1-有
     */
    @Schema(description = "是否有批次 0-无 1-有")
    private Integer isBatchMag;

    @Schema(description = "物料批次")
    private List<StockInventoryRecordEntity> barcodeList;



    /**
     * 行号
     */
    @Schema(description = "行号")
    private String rowIndex;

    @Schema(description = "skuId")
    private Integer skuId;
    @Schema(description = "sku编码")
    private String skuCode;
    @Schema(description = "sku名称")
    private String skuName;

    List<SaleMaterialDetailEntity> saleMaterialDetaiList;

    @TableField(exist = false)
    Double stockLocationQuantitys;

    @Schema(description = "库存明细")
    private List<StockInventoryDetailEntity> stockInventoryDetailEntities;

    private String orderNo;
    private Integer warehouseId;

}
