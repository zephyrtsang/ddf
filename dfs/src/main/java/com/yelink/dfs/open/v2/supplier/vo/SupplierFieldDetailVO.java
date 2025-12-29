package com.yelink.dfs.open.v2.supplier.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.supplier.SupplierCategoryEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @author AI Assistant
 * @description 供应商档案字段详情VO
 * @Date 2025-07-29
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class SupplierFieldDetailVO {

    /**
     * 供应商ID
     */
    @Schema(description = "供应商ID")
    protected Integer id;

    /**
     * 供应商编码
     */
    @Schema(description = "供应商编码")
    protected String code;

    /**
     * 供应商名称
     */
    @Schema(description = "供应商名称")
    protected String name;

    /**
     * 简称
     */
    @Schema(description = "简称")
    protected String shortName;

    /**
     * 联系方式
     */
    @Schema(description = "联系方式")
    protected String phone;

    /**
     * 地址
     */
    @Schema(description = "地址")
    protected String addr;

    /**
     * 类型（合格供应商：1001，导入供应商：1002，临时供应商：1003，非合格供应商：1004 委外供应商：1005）
     */
    @Schema(description = "类型（合格供应商：1001，导入供应商：1002，临时供应商：1003，非合格供应商：1004 委外供应商：1005）")
    protected String type;

    /**
     * 类型名称
     */
    @Schema(description = "类型名称")
    protected String typeName;

    /**
     * 供应类别编码(PURCHASE:采购  SUBCONTRACT:委外  COMPREHENSIVE:综合)
     */
    @Schema(description = "供应类别编码")
    protected SupplierCategoryEnum category;

    /**
     * 供应类别名称
     */
    @Schema(description = "供应类别名称")
    protected String categoryName;

    /**
     * 状态
     */
    @Schema(description = "状态  (1-创建 2-生效 3-停用)")
    protected Integer state;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    protected String stateName;

    /**
     * 联系人
     */
    @Schema(description = "联系人")
    protected String contacts;

    /**
     * 联系人电话
     */
    @Schema(description = "联系人电话")
    protected String contactsPhone;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    protected Integer approvalStatus;

    /**
     * 审批状态名称
     */
    @Schema(description = "审批状态名称")
    protected String approvalStatusName;

    /**
     * 审批人
     */
    @Schema(description = "审批人")
    protected String approver;

    /**
     * 审批人名字
     */
    @Schema(description = "审批人名字")
    protected String approverName;

    /**
     * 实际审批人名字
     */
    @Schema(description = "实际审批人名字")
    protected String actualApproverName;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    protected Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    protected Date updateTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    protected String createBy;

    /**
     * 创建人姓名
     */
    @Schema(description = "创建人姓名")
    protected String createByName;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    protected String updateBy;

    /**
     * 修改人姓名
     */
    @Schema(description = "修改人姓名")
    protected String updateByName;

    /**
     * 综合评价
     */
    @Schema(description = "综合评价")
    protected String comprehensiveEvaluation;

    /**
     * 质量评价
     */
    @Schema(description = "质量评价")
    protected String qualityEvaluation;

    /**
     * 交付评价
     */
    @Schema(description = "交付评价")
    protected String deliveryEvaluation;

    /**
     * 价格水平评价
     */
    @Schema(description = "价格水平评价")
    protected String priceLevelEvaluation;

    /**
     * 服务评价
     */
    @Schema(description = "服务评价")
    protected String serviceEvaluation;

    /**
     * 管理能力评价
     */
    @Schema(description = "管理能力评价")
    protected String manageEvaluation;

    /**
     * 本厂对接人
     */
    @Schema(description = "本厂对接人")
    protected String counterpart;

    /**
     * 本厂对接人名称
     */
    @Schema(description = "本厂对接人名称")
    protected String counterpartName;

    /**
     * 备注
     */
    @Schema(description = "备注")
    protected String remark;

    /**
     * 供应商档案扩展字段1
     */
    @Schema(description = "供应商档案扩展字段1")
    protected String supplierExtendFieldOne;

    /**
     * 供应商档案扩展字段2
     */
    @Schema(description = "供应商档案扩展字段2")
    protected String supplierExtendFieldTwo;

    /**
     * 供应商档案扩展字段3
     */
    @Schema(description = "供应商档案扩展字段3")
    protected String supplierExtendFieldThree;

    /**
     * 供应商档案扩展字段4
     */
    @Schema(description = "供应商档案扩展字段4")
    protected String supplierExtendFieldFour;

    /**
     * 供应商档案扩展字段5
     */
    @Schema(description = "供应商档案扩展字段5")
    protected String supplierExtendFieldFive;

    /**
     * 供应商档案扩展字段6
     */
    @Schema(description = "供应商档案扩展字段6")
    protected String supplierExtendFieldSix;

    /**
     * 供应商档案扩展字段7
     */
    @Schema(description = "供应商档案扩展字段7")
    protected String supplierExtendFieldSeven;

    /**
     * 供应商档案扩展字段8
     */
    @Schema(description = "供应商档案扩展字段8")
    protected String supplierExtendFieldEight;

    /**
     * 供应商档案扩展字段9
     */
    @Schema(description = "供应商档案扩展字段9")
    protected String supplierExtendFieldNine;

    /**
     * 供应商档案扩展字段10
     */
    @Schema(description = "供应商档案扩展字段10")
    protected String supplierExtendFieldTen;

    /**
     * 关联的物料对象
     */
    @Schema(description = "关联的供应商物料清单")
    private List<SupplierMaterialVO> supplierMaterialList;

}
