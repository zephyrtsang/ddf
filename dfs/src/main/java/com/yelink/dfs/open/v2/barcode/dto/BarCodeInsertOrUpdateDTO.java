package com.yelink.dfs.open.v2.barcode.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author AI Assistant
 * @description 批次新增或更新DTO
 * @Date 2025-08-15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BarCodeInsertOrUpdateDTO {

    /**
     * 条码号/标签号
     */
    @Schema(description = "条码号/标签号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "条码号不能为空")
    private String barCode;

    /**
     * 关联单据类型
     */
    @Schema(description = "关联单据类型")
    private String ruleType;

    /**
     * 关联单号
     */
    @Schema(description = "关联单号")
    private String relateNumber;

    /**
     * 关联物料行Id
     */
    @Schema(description = "关联物料行Id")
    private Integer relateMaterialId;

    /**
     * 物料编号
     */
    @Schema(description = "物料编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "物料编号不能为空")
    private String materialCode;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private Integer state;

    /**
     * 数量
     */
    @Schema(description = "数量")
    private Double count;

    /**
     * 条码组成信息
     */
    @Schema(description = "条码组成信息")
    private String codeInfo;

    /**
     * 生产日期
     */
    @Schema(description = "生产日期")
    private Date productionDate;

    /**
     * 有效期
     */
    @Schema(description = "有效期")
    private Date expirationDate;

    /**
     * 供应商名称
     */
    @Schema(description = "供应商名称")
    private String supplier;

    /**
     * 供应商编码
     */
    @Schema(description = "供应商编码")
    private String supplierCode;

    /**
     * 等级
     */
    @Schema(description = "等级")
    private String grade;

    /**
     * 批次规格
     */
    @Schema(description = "批次规格")
    private Double batchSpecs;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    private Integer skuId;

    /**
     * 是否已打印
     */
    @Schema(description = "是否已打印")
    private Boolean isPrint;

    /**
     * 生产数量
     */
    @Schema(description = "生产数量")
    private Double finishCount;

    /**
     * 不良数量
     */
    @Schema(description = "不良数量")
    private Double unqualified;

    /**
     * 入库数量
     */
    @Schema(description = "入库数量")
    private Double inventoryQuantity;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remarks;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    private Date updateTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

}
