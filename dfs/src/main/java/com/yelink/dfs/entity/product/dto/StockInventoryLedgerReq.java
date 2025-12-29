package com.yelink.dfs.entity.product.dto;

import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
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
public class StockInventoryLedgerReq extends Model<StockInventoryLedgerReq> {

    /**
     * 主键
     */
    @Schema(description = "主键")
    private Integer id;

    /**
     * 物料编号
     */
    @Schema(description = "物料编号")
    private String productCode;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String materialName;

    /**
     * 物料规格
     */
    @Schema(description = "物料规格")
    private String standard;

    @Schema(description = "物料单位")
    private String materialUnit;

    @Schema(description = "物料单价")
    private Double materialPrice;

    @Schema(description = "计量单位")
    private String unit;

    @Schema(description = "换算系数")
    private Double scaleFactor;

    @Schema(description = "精度")
    private Integer scale;

    @Schema(description = "skuId")
    private Integer skuId;

    @Schema(description = "sku编码(特征参数)")
    private String skuCode;

    @Schema(description = "sku名称")
    private String skuName;

    /**
     * 总库存数
     */
    @Schema(description = "总库存数")
    private Double inventoryTotal;

    /**
     * 可用库存数
     */
    @Schema(description = "可用库存数")
    private Double inventoryAvailable;

    /**
     * 即时库存数
     */
    @Schema(description = "即时库存数")
    private Double inventoryImmediately;

    @Schema(description = "待出库数")
    private Double inventoryOccupy;

    /**
     * 待入库数
     */
    @Schema(description = "待入库数")
    private Double inventoryPendingEntry;

    /**
     * 待上架数
     */
    @Schema(description = "待上架数")
    private Double inventoryPendingListing;

    /**
     * 安全库存上限
     */
    @Schema(description = "安全库存上限")
    private Double stockUpperLimit;

    /**
     * 安全库存下限
     */
    @Schema(description = "安全库存下限")
    private Double stockLowerLimit;


    /**
     * 预警阈值
     */
    @Schema(description = "预警阈值")
    private Double stockThresholdLimit;


    /**
     * 库房id
     */
    @Schema(description = "库房id")
    private Integer warehouseId;

    @Schema(description = "仓库编号")
    private String warehouseCode;

    /**
     * 仓库名称
     */
    @Schema(description = "仓库名称")
    private String warehouseName;

    /**
     * 仓库类型
     */
    @Schema(description = "仓库类型")
    private String warehouseType;

    /**
     * 仓库类型
     */
    @Schema(description = "仓库类型")
    private String warehouseTypeName;

    /**
     * 物料实体
     */
    @Schema(description = "物料实体")
    private MaterialEntity materialEntity;

    /**
     * 提醒
     */
    @Schema(description = "提醒")
    private String remind;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    private String updateBy;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remarks;

    @Schema(description = "移位待出数")
    private Double shiftOutNumber;

    @Schema(description = "移位待入数")
    private Double shiftInNumber;

    @Schema(description = "调整待出数")
    private Double adjustOutNumber;

    @Schema(description = "调整待入数")
    private Double adjustInNumber;

    @Schema(description = "盘盈待入数")
    private Double stocktakingMakeNumber;

    @Schema(description = "盘亏待出数")
    private Double stocktakingLossNumber;

    @Schema(description = "调拨待出数")
    private Double allotOutNumber;

    @Schema(description = "调拨待入数")
    private Double allotInNumber;

    @Schema(description = "总库存数(计量单位)")
    private Double calcInventoryTotal;

    @Schema(description = "可用库存数(计量单位)")
    private Double calcInventoryAvailable;

    @Schema(description = "即时库存数(计量单位)")
    private Double calcInventoryImmediately;

    @Schema(description = "待出库数(计量单位)")
    private Double calcInventoryOccupy;

    @Schema(description = "待入库数(计量单位)")
    private Double calcInventoryPendingEntry;

    @Schema(description = "待上架数(计量单位)")
    private Double calcInventoryPendingListing;

    @Schema(description = "特征参数属性值")
    private String skuStats;

    @Schema(description = "业务单元编码")
    private String businessUnitCode;

    @Schema(description = "业务单元名称")
    private String businessUnitName;
}
