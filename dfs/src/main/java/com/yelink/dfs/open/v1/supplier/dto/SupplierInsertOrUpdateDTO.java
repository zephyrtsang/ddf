package com.yelink.dfs.open.v1.supplier.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.supplier.SupplierCategoryEnum;
import com.yelink.dfs.constant.supplier.SupplierStateEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author AI Assistant
 * @description 供应商档案新增或更新DTO
 * @Date 2025-07-29
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SupplierInsertOrUpdateDTO {

    /**
     * 供应商编码
     */
    @Schema(description = "供应商编码", required = true)
    @NotBlank(message = "供应商编码不能为空")
    private String code;

    /**
     * 供应商名称
     */
    @Schema(description = "供应商名称", required = true)
    @NotBlank(message = "供应商名称不能为空")
    private String name;

    /**
     * 简称
     */
    @Schema(description = "简称")
    private String shortName;

    /**
     * 联系方式
     */
    @Schema(description = "联系方式")
    private String phone;

    /**
     * 地址
     */
    @Schema(description = "地址")
    private String addr;

    /**
     * 类型（合格供应商：1001，导入供应商：1002，临时供应商：1003，非合格供应商：1004 委外供应商：1005）
     */
    @Schema(description = "类型（合格供应商：1001，导入供应商：1002，临时供应商：1003，非合格供应商：1004 委外供应商：1005）")
    private String type;

    /**
     * 供应类别编码(PURCHASE:采购  SUBCONTRACT:委外  COMPREHENSIVE:综合)
     */
    @Schema(description = "供应类别编码(PURCHASE:采购  SUBCONTRACT:委外  COMPREHENSIVE:综合)", required = true)
    private SupplierCategoryEnum category;

    /**
     * 状态
     * {@link SupplierStateEnum}
     */
    @Schema(description = "状态  (1-创建 2-生效 3-停用)")
    private Integer state;

    /**
     * 联系人
     */
    @Schema(description = "联系人")
    private String contacts;

    /**
     * 联系人电话
     */
    @Schema(description = "联系人电话")
    private String contactsPhone;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 综合评价
     */
    @Schema(description = "综合评价")
    private String comprehensiveEvaluation;

    /**
     * 质量评价
     */
    @Schema(description = "质量评价")
    private String qualityEvaluation;

    /**
     * 交付评价
     */
    @Schema(description = "交付评价")
    private String deliveryEvaluation;

    /**
     * 价格水平评价
     */
    @Schema(description = "价格水平评价")
    private String priceLevelEvaluation;

    /**
     * 服务评价
     */
    @Schema(description = "服务评价")
    private String serviceEvaluation;

    /**
     * 管理能力评价
     */
    @Schema(description = "管理能力评价")
    private String manageEvaluation;

    /**
     * 本厂对接人
     */
    @Schema(description = "本厂对接人")
    private String counterpart;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 供应商档案扩展字段1
     */
    @Schema(description = "供应商档案扩展字段1")
    private String supplierExtendFieldOne;

    /**
     * 供应商档案扩展字段2
     */
    @Schema(description = "供应商档案扩展字段2")
    private String supplierExtendFieldTwo;

    /**
     * 供应商档案扩展字段3
     */
    @Schema(description = "供应商档案扩展字段3")
    private String supplierExtendFieldThree;

    /**
     * 供应商档案扩展字段4
     */
    @Schema(description = "供应商档案扩展字段4")
    private String supplierExtendFieldFour;

    /**
     * 供应商档案扩展字段5
     */
    @Schema(description = "供应商档案扩展字段5")
    private String supplierExtendFieldFive;

    /**
     * 供应商档案扩展字段6
     */
    @Schema(description = "供应商档案扩展字段6")
    private String supplierExtendFieldSix;

    /**
     * 供应商档案扩展字段7
     */
    @Schema(description = "供应商档案扩展字段7")
    private String supplierExtendFieldSeven;

    /**
     * 供应商档案扩展字段8
     */
    @Schema(description = "供应商档案扩展字段8")
    private String supplierExtendFieldEight;

    /**
     * 供应商档案扩展字段9
     */
    @Schema(description = "供应商档案扩展字段9")
    private String supplierExtendFieldNine;

    /**
     * 供应商档案扩展字段10
     */
    @Schema(description = "供应商档案扩展字段10")
    private String supplierExtendFieldTen;

}
