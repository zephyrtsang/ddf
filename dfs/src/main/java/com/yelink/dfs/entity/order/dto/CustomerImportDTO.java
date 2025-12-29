package com.yelink.dfs.entity.order.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author shenzm
 * @Date 2022-11-03 21:00
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CustomerImportDTO {

    /**
     * 客户编码
     */
    @ExcelProperty(value = "客户编码*")
    private String customerCode;

    /**
     * 客户名称
     */
    @ExcelProperty(value = "客户名称*")
    private String customerName;

    /**
     * 状态名称
     */
    @ExcelProperty(value = "状态*")
    private String stateName;

    /**
     * 客户状态（创建1-批准2)
     */
    @ExcelIgnore
    private Integer cusState;

    /**
     * 客户联系人
     */
    @ExcelProperty(value = "客户联系人")
    private String customerContacts;

    /**
     * 客户联系方式
     */
    @ExcelProperty(value = "客户联系方式")
    private String customerMobile;

    //    /**
    //     * 客户地址
    //     */
    //    @ExcelProperty(value = "客户地址")
    //    private String customerAddr;

    /**
     * 客户优先级
     */
    @ExcelProperty(value = "客户优先级")
    private String customerPriority;

    //    /**
    //     * 客户类别
    //     */
    //    @ExcelProperty(value = "客户类别")
    //    private String customerCategory;

    /**
     * 业务员
     */
    @ExcelIgnore
    private String salesman;

    /**
     * 业务员姓名
     */
    @ExcelProperty(value = "业务员")
    private String salesmanName;

    /**
     * 审核人
     */
    @ExcelIgnore
    private String approver;

    /**
     * 实际审批人
     */
    @ExcelIgnore
    private String actualApprover;

    /**
     * 审核人名字
     */
    @ExcelProperty(value = "审批人")
    private String approverName;

    /**
     * 审核状态
     */
    @ExcelIgnore
    private Integer ApprovalStatus;

    /**
     * 开户行
     */
    @ExcelProperty(value = "开户行")
    private String bankAccount;

    /**
     * 账号
     */
    @ExcelProperty(value = "账号")
    private String bankNumber;

    //    /**
    //     * 公司联系人, 手填
    //     */
    //    @ExcelProperty(value = "公司联系人")
    //    private String companyContactPerson;

    /**
     * 电话
     */
    @ExcelProperty(value = "电话")
    private String companyNumber;

    /**
     * 注册地址
     */
    @ExcelProperty(value = "注册地址")
    private String companyAddress;

    //    /**
    //     * 公司网址
    //     */
    //    @ExcelProperty(value = "公司网址")
    //    private String companyWebsite;

    /**
     * 公司类型
     */
    @ExcelProperty(value = "公司类型")
    private String companyType;

    //    /**
    //     * 公司性质
    //     */
    //    @ExcelProperty(value = "公司性质")
    //    private String companyProperty;
    /**
     * 公司规模
     */
    @ExcelProperty(value = "公司规模")
    private String companyScale;

    //    /**
    //     * 传真
    //     */
    //    @ExcelProperty(value = "传真")
    //    private String email;

    /**
     * 纳税人识别号
     */
    @ExcelProperty(value = "纳税人识别号")
    private String dutyParagraph;

    /**
     * 企业全称
     */
    @ExcelProperty(value = "企业全称")
    private String companyFullName;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * 客户档案扩展字段1
     */
    @ExcelProperty(value = "客户档案扩展字段1")
    private String customerExtendFieldOne;

    /**
     * 客户档案扩展字段2
     */
    @ExcelProperty(value = "客户档案扩展字段2")
    private String customerExtendFieldTwo;

    /**
     * 客户档案扩展字段3
     */
    @ExcelProperty(value = "客户档案扩展字段3")
    private String customerExtendFieldThree;

    /**
     * 客户档案扩展字段4
     */
    @ExcelProperty(value = "客户档案扩展字段4")
    private String customerExtendFieldFour;

    /**
     * 客户档案扩展字段5
     */
    @ExcelProperty(value = "客户档案扩展字段5")
    private String customerExtendFieldFive;

    /**
     * 客户档案扩展字段6
     */
    @ExcelProperty(value = "客户档案扩展字段6")
    private String customerExtendFieldSix;

    /**
     * 客户档案扩展字段7
     */
    @ExcelProperty(value = "客户档案扩展字段7")
    private String customerExtendFieldSeven;

    /**
     * 客户档案扩展字段8
     */
    @ExcelProperty(value = "客户档案扩展字段8")
    private String customerExtendFieldEight;

    /**
     * 客户档案扩展字段9
     */
    @ExcelProperty(value = "客户档案扩展字段9")
    private String customerExtendFieldNine;

    /**
     * 客户档案扩展字段10
     */
    @ExcelProperty(value = "客户档案扩展字段10")
    private String customerExtendFieldTen;

    @ExcelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 导出结果
     */
    @ExcelProperty(value = "导出结果")
    private String result;

}
