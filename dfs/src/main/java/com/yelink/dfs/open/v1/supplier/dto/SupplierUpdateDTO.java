package com.yelink.dfs.open.v1.supplier.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.supplier.SupplierCategoryEnum;
import com.yelink.dfs.constant.supplier.SupplierStateEnum;
import com.yelink.dfs.constant.supplier.SupplierTypeEnum;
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
 * @author zhuangweiqin
 * @Date 2021-04-08 10:08
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SupplierUpdateDTO {

    /**
     * 供应商ID
     */
    @Schema(description = "供应商ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer id;

    /**
     * 供应商编码
     */
    @Schema(description = "供应商编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "供应商编码不能为空")
    private String code;

    /**
     * 供应商名称
     */
    @Schema(description = "供应商名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "名称不能为空")
    private String name;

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
    private String addr;

    /**
     * 类型（合格供应商：1001，导入供应商：1002，临时供应商：1003，非合格供应商：1004 委外供应商：1005）
     * {@link SupplierTypeEnum}
     */
    @Schema(description = "类型（合格供应商：1001，导入供应商：1002，临时供应商：1003，非合格供应商：1004 委外供应商：1005）")
    private String type;

    /**
     * 状态
     * {@link SupplierStateEnum}
     */
    @Schema(description = "状态  (1-创建 2-生效 3-停用)", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer state;

    /**
     * 联系人
     */
    @Schema(description = "联系人")
    private String contacts;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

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
     * 等级 A类、B类、C类
     */
    @Schema(description = "等级 A类、B类、C类")
    private String level;

    @Schema(description = "扩展字段1")
    private String supplierExtendFieldOne;

    @Schema(description = "扩展字段2")
    private String supplierExtendFieldTwo;

    @Schema(description = "扩展字段3")
    private String supplierExtendFieldThree;

    @Schema(description = "扩展字段4")
    private String supplierExtendFieldFour;

    @Schema(description = "扩展字段5")
    private String supplierExtendFieldFive;

    @Schema(description = "扩展字段6")
    private String supplierExtendFieldSix;

    @Schema(description = "扩展字段7")
    private String supplierExtendFieldSeven;

    @Schema(description = "扩展字段8")
    private String supplierExtendFieldEight;

    @Schema(description = "扩展字段9")
    private String supplierExtendFieldNine;

    @Schema(description = "扩展字段10")
    private String supplierExtendFieldTen;

    @Schema(description = "供应类别编码, 枚举值：PURCHASE--采购、 SUBCONTRACT--委外、 COMPREHENSIVE--综合")
    private SupplierCategoryEnum category;
}
