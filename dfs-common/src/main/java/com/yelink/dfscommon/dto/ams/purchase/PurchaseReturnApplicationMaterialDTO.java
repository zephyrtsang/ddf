package com.yelink.dfscommon.dto.ams.purchase;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.yelink.dfscommon.annotation.LogTag;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author Chensn
 *
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseReturnApplicationMaterialDTO {

    /**
     * id
     */
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 采购退料申请单号
     */
    @LogTag(name = "采购退料申请单号")
    @TableField(value = "purchase_return_number")
    private String purchaseReturnNumber;

    /**
     * 收货单号
     */
    @LogTag(name = "收货单号")
    @TableField(value = "receipt_code")
    private String receiptCode;

    /**
     * 采购订单号
     */
    @LogTag(name = "采购订单号")
    @TableField(value = "purchase_code")
    private String purchaseCode;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 物料id
     */
    @Schema(description = "物料id")
    @TableField(value = "material_id")
    private Integer materialId;

    /**
     * 申请退料数量
     */
    @Schema(description = "申请退料数量")
    @TableField(value = "return_count")
    private Double returnCount;

    /**
     * 物料退料原因
     */
    @Schema(description = "物料退料原因")
    @TableField(value = "material_return_reason")
    private String materialReturnReason;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    @TableField(value = "sku_id")
    private Integer skuId;

}
