package com.yelink.dfs.open.v2.customer.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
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
 * @description 客户档案字段详情VO
 * @Date 2025-07-25
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class CustomerFieldDetailVO {

    /**
     * 客户ID
     */
    @Schema(description = "客户ID")
    protected Integer customerId;

    /**
     * 客户编码
     */
    @Schema(description = "客户编码")
    protected String customerCode;

    /**
     * 客户名称
     */
    @Schema(description = "客户名称")
    protected String customerName;

    /**
     * 客户联系方式
     */
    @Schema(description = "客户联系方式")
    protected String customerMobile;

    /**
     * 客户联系人
     */
    @Schema(description = "客户联系人")
    protected String customerContacts;

    /**
     * 业务员
     */
    @Schema(description = "业务员")
    protected String salesman;

    /**
     * 业务员简称
     */
    @Schema(description = "业务员简称")
    protected String salesmanNickName;

    /**
     * 业务员联系方式
     */
    @Schema(description = "业务员联系方式")
    protected String salesmanMobile;

    /**
     * 客户状态（创建1 生效2 停用3)
     */
    @Schema(description = "客户状态（创建1 生效2 停用3)")
    protected Integer cusState;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    protected String stateName;

    /**
     * 纳税人识别号
     */
    @Schema(description = "纳税人识别号")
    protected String dutyParagraph;

    /**
     * 注册地址
     */
    @Schema(description = "注册地址")
    protected String companyAddress;

    /**
     * 开户行
     */
    @Schema(description = "开户行")
    protected String bankAccount;

    /**
     * 账号
     */
    @Schema(description = "账号")
    protected String bankNumber;

    /**
     * 电话
     */
    @Schema(description = "电话")
    protected String companyNumber;

    /**
     * 企业全称
     */
    @Schema(description = "企业全称")
    protected String companyFullName;

    /**
     * 备注
     */
    @Schema(description = "备注")
    protected String remark;

    /**
     * 客户优先级
     */
    @Schema(description = "客户优先级")
    protected String customerPriority;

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
     * 客户档案扩展字段1
     */
    @Schema(description = "客户档案扩展字段1")
    protected String customerExtendFieldOne;

    /**
     * 客户档案扩展字段2
     */
    @Schema(description = "客户档案扩展字段2")
    protected String customerExtendFieldTwo;

    /**
     * 客户档案扩展字段3
     */
    @Schema(description = "客户档案扩展字段3")
    protected String customerExtendFieldThree;

    /**
     * 客户档案扩展字段4
     */
    @Schema(description = "客户档案扩展字段4")
    protected String customerExtendFieldFour;

    /**
     * 客户档案扩展字段5
     */
    @Schema(description = "客户档案扩展字段5")
    protected String customerExtendFieldFive;

    /**
     * 客户档案扩展字段6
     */
    @Schema(description = "客户档案扩展字段6")
    protected String customerExtendFieldSix;

    /**
     * 客户档案扩展字段7
     */
    @Schema(description = "客户档案扩展字段7")
    protected String customerExtendFieldSeven;

    /**
     * 客户档案扩展字段8
     */
    @Schema(description = "客户档案扩展字段8")
    protected String customerExtendFieldEight;

    /**
     * 客户档案扩展字段9
     */
    @Schema(description = "客户档案扩展字段9")
    protected String customerExtendFieldNine;

    /**
     * 客户档案扩展字段10
     */
    @Schema(description = "客户档案扩展字段10")
    protected String customerExtendFieldTen;

    /**
     * 客户关联地址
     */
    @Schema(description = "客户关联地址")
    private List<CustomerAddressVO> customerAddressList;
    /**
     * 客户邮箱
     */
    @Schema(description = "客户邮箱")
    private String customerEmail;

}
