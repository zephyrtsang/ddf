package com.yelink.dfscommon.dto.wms;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.wms.StockMaterialDetailListEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * 物料明细记录表
 * @author zengzhengfu
 * @Date 2021-04-08 14:15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class StockMaterialDetailDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 出入库单主键
     */
    @Schema(description = "出入库单主键")
    @TableField(value = "inventory_order_id")
    private Integer inventoryOrderId;

    /**
     * 出入库单号
     */
    @Schema(description = "出入库单号")
    @TableField(value = "inventory_order_number")
    private String inventoryOrderNumber;

    /**
     * 库房id
     */
    @Schema(description = "库房id")
    @TableField(value = "warehouse_id")
    private Integer warehouseId;

    /**
     * 库存变化类型
     */
    @Schema(description = "库存变化类型")
    @TableField(value = "inventory_change_type")
    private String inventoryChangeType;

    /**
     * 库存变化子类型
     */
    @Schema(description = "库存变化子类型")
    @TableField(value = "inventory_change_sub_type")
    private String inventoryChangeSubType;

    /**
     * 物料id
     */
    @Schema(description = "物料id")
    @TableField(value = "productId")
    private String productId;

    /**
     * 物料编号
     */
    @Schema(description = "物料编号")
    @TableField(value = "product_code")
    private String productCode;

    /**
     * skuId
     */
    @Schema(description = "skuId")
    @TableField(value = "sku_id")
    private Integer skuId;

    /**
     * 计划数量（系统推荐数量）
     */
    @Schema(description = "计划数量（系统推荐数量）")
    @TableField(value = "plan_amount")
    private Double planAmount;

    /**
     * 实际数量（用户填写的计划数量）
     */
    @Schema(description = "实际数量（用户填写的计划数量）")
    @TableField(value = "actual_amount")
    private Double actualAmount;

    /**
     * 最终出库数量（出库小程序填写的出库数量）
     */
    @Schema(description = "最终出库数量（出库小程序填写的出库数量）")
    @TableField(value = "last_amount")
    private Double lastAmount;

    /**
     * 物料备注
     */
    @Schema(description = "物料备注")
    @TableField(value = "material_remark")
    private String materialRemark;

    /**
     * 记录创建时间
     */
    @Schema(description = "记录创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 关联单号
     */
    @Schema(description = "关联单号")
    @TableField(exist = false)
    private String relateNumber;

    /**
     * 关联销售订单物料
     */
    @Schema(description = "关联销售订单物料")
    @TableField(value = "relate_order_material_id")
    private Integer relateOrderMaterialId;

    @Schema(description = "物料批次信息")
    private List<StockMaterialDetailListEntity> stockMaterialDetaiList;
}
