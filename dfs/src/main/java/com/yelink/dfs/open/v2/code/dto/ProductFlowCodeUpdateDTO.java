package com.yelink.dfs.open.v2.code.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.constant.dfs.code.ProductFlowCodeTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author yangyang
 * @Description 单品码表
 * @Date 2022/3/31 14:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductFlowCodeUpdateDTO {

    @Schema(hidden = true)
    private static final long serialVersionUID = 1L;

    /**
     * 条码
     */
    @Schema(description = "条码", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "product_flow_code")
    private String productFlowCode;

    /**
     * 状态
     */
    @Schema(description = "状态")
    @TableField(value = "state")
    private Integer state;

    /**
     * 维修状态
     */
    @Schema(description = "维修状态")
    @TableField(value = "maintain_state")
    private Integer maintainState;

    /**
     * 质检状态
     */
    @Schema(description = "质检状态")
    @TableField(value = "quality_state")
    private Integer qualityState;

    /**
     * 条码类型
     * {@link ProductFlowCodeTypeEnum}
     */
    @Schema(description = """
            条码类型
            1--生产流水码
            2--生产成品码
            4--订单流水码
            6--包装成品码
            15--不良追溯码
            """)
    private Integer type;

    /**
     * 关联单号
     */
    @Schema(description = "关联单号")
    @TableField(value = "relation_number")
    private String relationNumber;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 投入时间
     */
    @Schema(description = "投入时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "start_time")
    private Date startTime;

    /**
     * 产出时间
     */
    @Schema(description = "产出时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "end_time")
    private Date endTime;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    @TableField(value = "sku_id")
    private Integer skuId;

    /**
     * 是否已打印
     */
    @Schema(description = "是否已打印")
    @TableField(value = "is_print")
    private Boolean isPrint;

    /**
     * 关联批次
     */
    @Schema(description = "关联批次")
    @TableField(value = "batch")
    private String batch;

    /**
     * 供应商编码
     */
    @Schema(description = "供应商编码")
    @TableField(value = "supplier_code")
    private String supplierCode;

    /**
     * 采购时间
     */
    @Schema(description = "采购时间")
    @TableField(value = "purchase_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date purchaseTime;

    /**
     * 客户编号
     */
    @Schema(description = "客户编号")
    @TableField(value = "customer_code")
    private String customerCode;

    /**
     * 客户名称
     */
    @Schema(description = "客户名称")
    @TableField(value = "customer_name")
    private String customerName;

    /**
     * 客户物料编码
     */
    @Schema(description = "客户物料编码")
    @TableField(value = "customer_material_code")
    private String customerMaterialCode;

    /**
     * 客户物料名称
     */
    @Schema(description = "客户物料名称")
    @TableField(value = "customer_material_name")
    private String customerMaterialName;

    /**
     * 客户物料规格
     */
    @Schema(description = "客户物料规格")
    @TableField(value = "customer_specification")
    private String customerSpecification;

    /**
     * 供应商物料编码
     */
    @Schema(description = "供应商物料编码")
    @TableField(value = "supplier_material_code")
    private String supplierMaterialCode;

    /**
     * 供应商物料名称
     */
    @Schema(description = "供应商物料名称")
    @TableField(value = "supplier_material_name")
    private String supplierMaterialName;

    /**
     * 供应商物料规格
     */
    @Schema(description = "供应商物料规格")
    @TableField(value = "supplier_specification")
    private String supplierSpecification;

    /**
     * 内部扩展信息
     */
    @Schema(description = "内部扩展信息")
    private ProductFlowCodeExtendDTO codeExtendEntity;

}
