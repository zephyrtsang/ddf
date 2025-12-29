package com.yelink.dfscommon.dto.ams.open.subcontract;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author shenzm
 * @Date 2022-12-28 20:01
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SubcontractReceiptDetailDTO {

    /**
     * 主键
     */
    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 收货单号ID
     */
    @Schema(description = "收货单号ID")
    @TableField(value = "receipt_id")
    private Integer receiptId;

    /**
     * 收货单号
     */
    @Schema(description = "收货单号")
    @TableField(value = "receipt_number")
    private String receiptNumber;

    /**
     * 委外订单号
     */
    @Schema(description = "委外订单号")
    @TableField(value = "subcontract_order")
    private String subcontractOrder;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "material_code")
    private String materialCode;


    /**
     * 收货数量
     */
    @Schema(description = "收货数量")
    @TableField(value = "receipt_quantity")
    private Double receiptQuantity;

    /**
     * 入库数量
     */
    @Schema(description = "入库数量")
    @TableField(value = "input_quantity")
    private Double inputQuantity;

}
