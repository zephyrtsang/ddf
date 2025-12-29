package com.yelink.dfscommon.dto.ams.open.purchase;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author zhuangweiqin
 * @Date 2021-04-08 15:06
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseRequestMaterialDTO {

    /**
     * 需求表ID
     */
    @Schema(description = "需求表ID")
    @TableField(value = "request_id")
    private Integer requestId;

    /**
     * 需求表编号
     */
    @Schema(description = "需求表编号")
    @TableField(value = "request_num")
    private String requestNum;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "code")
    @LogTag(isKey = true, name = "物料编码")
    private String code;

    /**
     * 物料id
     */
    @Schema(description = "物料id")
    @TableField(value = "material_id")
    private Integer materialId;

    /**
     * 计划数量
     */
    @Schema(description = "计划数量")
    @TableField(value = "num")
    @LogTag(name = "计划数量")
    private Double num;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "material_remark")
    private String materialRemark;

    /**
     * 采购数量(关联的采购订单数量，计划数量之和)
     */
    @Schema(description = "采购数量(关联的采购订单数量，计划数量之和)")
    @TableField(value = "purchase_request_num")
    private Double purchaseRequestNum;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    private Integer skuId;

    /**
     * 要货日期
     */
    @Schema(description = "要货日期")
    @TableField(value = "purchase_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date purchaseDate;

    /**
     * 建议供应商
     */
    @Schema(description = "建议供应商")
    @TableField(value = "suggested_supplier")
    private String suggestedSupplier;

}
