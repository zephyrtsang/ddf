package com.yelink.dfscommon.entity.wms;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 物料台账表
 *
 * @author PY
 * @Date 2023-05-08 11:01
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class StockInventoryLedgerEntity {
    /**
     * 主键
     */
    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 物料编号
     */
    @Schema(description = "物料编号")
    @TableField(value = "product_code")
    private String productCode;

    @Schema(description = "skuId")
    @TableField(value = "sku_id")
    private Integer skuId;

    @Schema(description = "sku编码(特征参数)")
    @TableField(value = "sku_code")
    private String skuCode;

    @Schema(description = "sku名称")
    @TableField(value = "sku_name")
    private String skuName;

    /**
     * 总库存数
     */
    @Schema(description = "总库存数")
    @TableField(value = "inventory_total")
    private Double inventoryTotal;

    /**
     * 可用库存数
     */
    @Schema(description = "可用库存数")
    @TableField(value = "inventory_available")
    private Double inventoryAvailable;

    /**
     * 即时库存数
     */
    @Schema(description = "即时库存数")
    @TableField(value = "inventory_immediately")
    private Double inventoryImmediately;

    /**
     * 占用库存数(待出库数)
     */
    @Schema(description = "占用库存数(待出库数)")
    @TableField(value = "inventory_occupy")
    private Double inventoryOccupy;

    /**
     * 待入库数
     */
    @Schema(description = "待入库数")
    @TableField(value = "inventory_pendingEntry")
    private Double inventoryPendingEntry;

    /**
     * 待上架数
     */
    @Schema(description = "待上架数")
    @TableField(value = "inventory_pending_listing")
    private Double inventoryPendingListing;

    /**
     * 安全库存上限
     */
    @Schema(description = "安全库存上限")
    @TableField(value = "stock_upper_limit")
    private Double stockUpperLimit;

    /**
     * 安全库存下限
     */
    @Schema(description = "安全库存下限")
    @TableField(value = "stock_lower_limit")
    private Double stockLowerLimit;

    /**
     * 库房id
     */
    @Schema(description = "库房id")
    @TableField(value = "warehouse_id")
    private Integer warehouseId;

    /**
     * 库房编号
     */
    @Schema(description = "库房编号")
    @TableField(value = "warehouse_code")
    private String warehouseCode;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remarks")
    private String remarks;

    @Schema(description = "移位待出数")
    @TableField(value = "shift_out_number")
    private Double shiftOutNumber;

    @Schema(description = "移位待入数")
    @TableField(value = "shift_in_number")
    private Double shiftInNumber;

    @Schema(description = "调整待出数")
    @TableField(value = "adjust_out_number")
    private Double adjustOutNumber;

    @Schema(description = "调整待入数")
    @TableField(value = "adjust_in_number")
    private Double adjustInNumber;

    @Schema(description = "盘盈待入数")
    @TableField(value = "stocktaking_make_number")
    private Double stocktakingMakeNumber;

    @Schema(description = "盘亏待出数")
    @TableField(value = "stocktaking_loss_number")
    private Double stocktakingLossNumber;

    @Schema(description = "调拨待出数")
    @TableField(value = "allot_out_number")
    private Double allotOutNumber;

    @Schema(description = "调拨待入数")
    @TableField(value = "allot_in_number")
    private Double allotInNumber;

    @Schema(description = "业务单元编码")
    @TableField(value = "business_unit_code")
    private String businessUnitCode;

    @Schema(description = "业务单元名称")
    @TableField(value = "business_unit_name")
    private String businessUnitName;

}
