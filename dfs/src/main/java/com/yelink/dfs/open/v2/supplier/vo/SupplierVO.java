package com.yelink.dfs.open.v2.supplier.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.supplier.SupplierCategoryEnum;
import com.yelink.dfs.constant.supplier.SupplierStateEnum;
import io.swagger.v3.oas.annotations.media.Schema;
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
public class SupplierVO {

    /**
     * 供应商ID
     */
    @Schema(description = "供应商ID")
    private Integer id;

    /**
     * 供应商编码
     */
    @Schema(description = "供应商编码")
    private String code;

    /**
     * 供应商名称
     */
    @Schema(description = "供应商名称")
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
    @Schema(description = "地址")
    private String addr;

    @Schema(description = "类型（合格供应商：1001，导入供应商：1002，临时供应商：1003，非合格供应商：1004 委外供应商：1005）")
    private String type;

    @Schema(description = "供应类别编码(PURCHASE:采购  SUBCONTRACT:委外  COMPREHENSIVE:综合)")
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
     * 联系人名称
     */
    @Schema(description = "联系人名称")
    private String contactsName;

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
     * 创建人名称
     */
    @Schema(description = "创建人名称")
    private String createByName;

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
     * 审核人
     */
    @Schema(description = "审核人")
    private String approver;

    /**
     * 审核人名字
     */
    @Schema(description = "审核人名字")
    private String approverName;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    private String actualApprover;

    /**
     * 实际审批人签名地址
     */
    @Schema(description = "实际审批人签名地址")
    private String actualApproverSignatureUrl;

    /**
     * 实际审批人名字
     */
    @Schema(description = "实际审批人名字")
    private String actualApproverName;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    private Integer approvalStatus;

    /**
     * 审批状态名称
     */
    @Schema(description = "审批状态名称")
    private String approvalStatusName;

    /**
     * 审批建议
     */
    @Schema(description = "审批建议")
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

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
     * 本厂对接人姓名
     */
    @Schema(description = "本厂对接人姓名")
    private String counterpartName;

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

}
