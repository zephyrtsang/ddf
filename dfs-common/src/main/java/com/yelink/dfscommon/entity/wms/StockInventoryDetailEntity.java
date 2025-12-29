package com.yelink.dfscommon.entity.wms;

import com.baomidou.mybatisplus.annotation.TableField;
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
 * @author zengzhengfu
 * @Date 2021-04-08 11:01
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class StockInventoryDetailEntity {

    /**
     * 主键
     */
    @Schema(description = "主键")
    private Integer inventoryDetailId;

    /**
     * 库房id
     */
    @Schema(description = "库房id")
    private Integer warehouseId;

    /**
     * 库房编号
     */
    @Schema(description = "库房编号")
    private String warehouseCode;
    /**
     * 仓库名
     */
    @Schema(description = "仓库名")
    private String warehouseName;
    /**
     * 仓库类型
     */
    @Schema(description = "仓库类型")
    private String warehouseTypeName;

    /**
     * 物料编号
     */
    @Schema(description = "物料编号")
    private String productCode;

    /**
     * 物料在当前仓库内的总库存
     */
    @Schema(description = "物料在当前仓库内的总库存")
    private Double inventoryQuantity;

    /**
     * 库存更新时间
     */
    @Schema(description = "库存更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 物料在库房中是否存在
     */
    @Schema(description = "物料在库房中是否存在")
    private Boolean warehouseExist;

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
     * 物料在当前位置下的库存数量（非库位或者在某个库位上）
     */
    @Schema(description = "物料在当前位置下的库存数量（非库位或者在某个库位上）")
    private Double stockLocationQuantity;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private MaterialEntity materialFields;

    @Schema(description = "批次号")
    private String barCode;

    @Schema(description = "物料品质")
    @TableField(value = "material_quality")
    private String materialQuality;

    @Schema(description = "采购批次号")
    @TableField(value = "purchase_batch_no")
    private String purchaseBatchNo;

    @Schema(description = "供应商名称")
    @TableField(value = "supplier")
    private String supplier;

    @Schema(description = "赠品库存数")
    @TableField(value = "gift_inv_num")
    private Integer giftInvNum;

    @Schema(description = "入库时间")
    @TableField(value = "warehousing_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date warehousingDate;

    @Schema(description = "生产批次号")
    @TableField(value = "produce_batch_no")
    private String produceBatchNo;

    @Schema(description = "生产时间")
    @TableField(value = "produce_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date produceTime;

    @Schema(description = "批次类型")
    @TableField(value = "rule_type")
    private String ruleType;

    @Schema(description = "关联单号")
    @TableField(value = "relate_number")
    private String relateNumber;

    @Schema(description = "来源批次")
    @TableField(value = "source_batch")
    private String sourceBatch;

    @Schema(description = "是否跨库位")
    @TableField(value = "is_cross_location")
    private Integer isCrossLocation;

    // 状态
    @Schema(description = "状态")
    private Integer state;
    // 条码组成信息
    @Schema(description = "条码组成信息")
    private String codeInfo;
    // 打印时间
    @Schema(description = "打印时间")
    private Date printTime;
    // 出库日期
    @Schema(description = "出库日期")
    private Date deliveryDate;
    // 当前库存
    @Schema(description = "当前库存")
    private Double currentInventory;

    @Schema(description = "打印次数")
    private Integer printNum;

    // 出库数量
    @Schema(description = "出库数量")
    private Double outboundQuantity;
    // 入库数量
    @Schema(description = "入库数量")
    private Double receiptQuantity;
    // 批次默认数
    @Schema(description = "批次默认数")
    private Double count;
    // 备注
    @Schema(description = "备注")
    private String remark;
    // 等级
    @Schema(description = "等级")
    private String grade;
    @Schema(description = "是否已上架")
    @TableField(value = "is_stack")
    private Integer isStack;

    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    @Schema(description = "修改人")
    @TableField(value = "update_by")
    private String updateBy;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    @Schema(description = "是否可上架 0 不能上架  1 可以上架")
    @TableField(value = "is_onlocation")
    private Integer isOnlocation;

    @Schema(description = "可用库存数")
    @TableField(value = "available_stock")
    private Double availableStock;
    @Schema(description = "待出库数")
    @TableField(value = "stay_delivery_stock")
    private Double stayDeliveryStock;

    @Schema(description = "货主编码")
    @TableField(value = "shipper_code")
    private String shipperCode;
    @Schema(description = "货主名称")
    @TableField(value = "shipper_name")
    private String shipperName;

    @Schema(description = "待入库数")
    @TableField(value = "inventory_pendingEntry")
    private Double inventoryPendingEntry;

    @Schema(description = "待上架数")
    @TableField(value = "inventory_pending_listing")
    private Double inventoryPendingListing;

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

    /**
     * 物料类型
     */
    @TableField(value = "material_type")
    private String materialType;

    @Schema(description = "客户编码")
    @TableField(value = "customer_code")
    private String customerCode;

    @Schema(description = "客户名称")
    @TableField(value = "customer_name")
    private String customerName;

    @Schema(description = "业务单元编码")
    @TableField(value = "business_unit_code")
    private String businessUnitCode;

    @Schema(description = "业务单元名称")
    @TableField(value = "business_unit_name")
    private String businessUnitName;


}
