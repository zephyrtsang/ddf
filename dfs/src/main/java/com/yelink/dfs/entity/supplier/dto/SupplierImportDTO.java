package com.yelink.dfs.entity.supplier.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.supplier.SupplierCategoryEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;


/**
 * @author zm
 * @Date 2022-11-03 10:08
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SupplierImportDTO {

    /**
     * 供应商编码
     */
    @ExcelProperty(value = "供应商编码*")
    private String code;

    /**
     * 供应商名称
     */
    @ExcelProperty(value = "供应商名称*")
    private String name;

    /**
     * 联系方式
     */
    @ExcelProperty(value = "供应商联系方式")
    private String phone;

    /**
     * 地址
     */
    @ExcelProperty(value = "供应商地址")
    private String addr;

    /**
     * 类型（合格供应商：1001，导入供应商：1002，临时供应商：1003，非合格供应商：1004 委外供应商：1005）
     */
    @ExcelProperty(value = "供应商类型*")
    private String type;

    @ExcelProperty(value = "供应类别*")
    private String categoryName;

    @ExcelIgnore
    private SupplierCategoryEnum category;

    /**
     * 状态名称
     */
    @ExcelProperty(value = "状态*")
    private String stateName;

    /**
     * 联系人名称
     */
    @ExcelProperty(value = "供应商联系人")
    private String contacts;

    /**
     * 审核状态
     */
    @ExcelIgnore
    private Integer ApprovalStatus;

    /**
     * 审核人名字
     */
    @ExcelProperty(value = "审批人")
    private String approverName;

    /**
     * 综合评价
     */
    @ExcelProperty(value = "综合评价")
    private String comprehensiveEvaluation;

    /**
     * 质量评价
     */
    @ExcelProperty(value = "质量评价")
    private String qualityEvaluation;

    /**
     * 交付评价
     */
    @ExcelProperty(value = "交付评价")
    private String deliveryEvaluation;

    /**
     * 价格水平评价
     */
    @ExcelProperty(value = "价格水平评价")
    private String priceLevelEvaluation;

    /**
     * 服务评价
     */
    @ExcelProperty(value = "服务评价")
    private String serviceEvaluation;

    /**
     * 管理能力评价
     */
    @ExcelProperty(value = "管理能力评价")
    private String manageEvaluation;


    /**
     * 本厂对接人姓名
     */
    @ExcelProperty(value = "本厂对接人")
    private String counterpartName;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;


    /**
     * 本厂对接人
     */
    @ExcelIgnore
    private String counterpart;

    /**
     * 审批人
     */
    @ExcelIgnore
    private String approver;

    /**
     * 实际审批人
     */
    @ExcelIgnore
    private String actualApprover;

    /**
     * 状态
     */
    @ExcelIgnore
    private Integer state;

    @ExcelProperty(value = "扩展字段1")
    private String supplierExtendFieldOne;

    @ExcelProperty(value = "扩展字段2")
    private String supplierExtendFieldTwo;

    @ExcelProperty(value = "扩展字段3")
    private String supplierExtendFieldThree;

    @ExcelProperty(value = "扩展字段4")
    private String supplierExtendFieldFour;

    @ExcelProperty(value = "扩展字段5")
    private String supplierExtendFieldFive;

    @ExcelProperty(value = "扩展字段6")
    private String supplierExtendFieldSix;

    @ExcelProperty(value = "扩展字段7")
    private String supplierExtendFieldSeven;

    @ExcelProperty(value = "扩展字段8")
    private String supplierExtendFieldEight;

    @ExcelProperty(value = "扩展字段9")
    private String supplierExtendFieldNine;

    @ExcelProperty(value = "扩展字段10")
    private String supplierExtendFieldTen;

    @ExcelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @ExcelProperty(value = "简称")
    private String shortName;

    /**
     * 导入结果
     */
    @ExcelProperty(value = "导入结果")
    private String result;


}
