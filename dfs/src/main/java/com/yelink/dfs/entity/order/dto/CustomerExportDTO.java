package com.yelink.dfs.entity.order.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.order.CustomerAddressEntity;
import com.yelink.dfs.entity.order.CustomerEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2024/5/21 9:51
 */
@Slf4j
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CustomerExportDTO {
    /**
     * 客户编码
     */
    @ExcelProperty(value = "客户编码")
    private String customerCode;

    /**
     * 客户名称
     */
    @ExcelProperty(value = "客户名称")
    private String customerName;

    /**
     * 状态名称
     */
    @ExcelProperty(value = "状态")
    private String stateName;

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
     * 开户行
     */
    @ExcelProperty(value = "开户行")
    private String bankAccount;

    /**
     * 账号
     */
    @ExcelProperty(value = "账号")
    private String bankNumber;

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

    /**
     * 企业全称
     */
    @ExcelProperty(value = "企业全称")
    private String companyFullName;

    /**
     * 业务员
     */
    @ExcelProperty(value = "业务员")
    private String cusNickName;
//    /**
//     * 客户状态（创建1 生效2 停用3)
//     */
//    @ExcelIgnore
//    private Integer cusState;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 创建人名称
     */
    @ExcelProperty(value = "创建人")
    private String createByName;

    /**
     * 审核人名字
     */
    @ExcelProperty(value = "审批人")
    private String approverName;

    /**
     * 实际审批人名字
     */
    @ExcelProperty(value = "实际审批人名字")
    private String actualApproverName;

    /**
     * 审批状态名称
     */
    @ExcelProperty(value = "审批状态名称")
    private String approvalStatusName;

    /**
     * 审批建议
     */
    @ExcelProperty(value = "审批建议")
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    @ExcelProperty(value = "审批时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

//    /**
//     * 等级 A类、B类、C类
//     */
//    @ExcelProperty(value = "等级")
//    private String level;

    /**
     * 地址联系人
     */
    @ExcelProperty(value = "地址联系人")
    private String addressContactPerson;

    /**
     * 地址联系方式
     */
    @ExcelProperty(value = "地址联系方式")
    private String addressPhone;

    /**
     * 省份名称
     */
    @ExcelProperty(value = "省份名称")
    private String provinceName;

    /**
     * 城市名称
     */
    @ExcelProperty(value = "城市名称")
    private String cityName;

    /**
     * 区域名称
     */
    @ExcelProperty(value = "区域名称")
    private String areaName;

    /**
     * 详细地址
     */
    @ExcelProperty(value = "详细地址")
    private String detailAddress;

    /**
     * 是否为默认地址
     */
    @ExcelProperty(value = "是否为默认地址")
    private String isDefaultStr;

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

    @ExcelProperty(value = "客户邮箱")
    private String customerEmail;

    /**
     * 转换为导出DTO，包含地址信息
     * @param customer 客户信息
     * @param address 地址信息，可以为null
     * @return 导出DTO
     */
    public static CustomerExportDTO convertToExportWithAddress(CustomerEntity customer, CustomerAddressEntity address) {
        CustomerExportDTOBuilder builder = CustomerExportDTO.builder()
                .customerCode(customer.getCustomerCode())
                .customerName(customer.getCustomerName())
                .customerMobile(customer.getCustomerMobile())
                .cusNickName(customer.getSalesmanNickName())
                .stateName(customer.getStateName())
                .createTime(customer.getCreateTime())
                .createByName(customer.getCreateByName())
                .approverName(customer.getApproverName())
                .actualApproverName(customer.getActualApproverName())
                .approvalStatusName(customer.getApprovalStatusName())
                .approvalSuggestion(customer.getApprovalSuggestion())
                .approvalTime(customer.getApprovalTime())
                .customerContacts(customer.getCustomerContacts())
                .dutyParagraph(customer.getDutyParagraph())
                .companyAddress(customer.getCompanyAddress())
                .bankAccount(customer.getBankAccount())
                .bankNumber(customer.getBankNumber())
                .companyNumber(customer.getCompanyNumber())
                .companyFullName(customer.getCompanyFullName())
                .remark(customer.getRemark())
                .customerPriority(customer.getCustomerPriority())
                .companyType(customer.getCompanyType())
                .companyScale(customer.getCompanyScale())
                .customerExtendFieldOne(customer.getCustomerExtendFieldOne())
                .customerExtendFieldTwo(customer.getCustomerExtendFieldTwo())
                .customerExtendFieldThree(customer.getCustomerExtendFieldThree())
                .customerExtendFieldFour(customer.getCustomerExtendFieldFour())
                .customerExtendFieldFive(customer.getCustomerExtendFieldFive())
                .customerExtendFieldSix(customer.getCustomerExtendFieldSix())
                .customerExtendFieldSeven(customer.getCustomerExtendFieldSeven())
                .customerExtendFieldEight(customer.getCustomerExtendFieldEight())
                .customerExtendFieldNine(customer.getCustomerExtendFieldNine())
                .customerExtendFieldTen(customer.getCustomerExtendFieldTen())
                .customerEmail(customer.getCustomerEmail());

        // 如果有地址信息，则填充地址相关字段
        if (address != null) {
            builder.detailAddress(address.getDetailAddress())
                    .addressContactPerson(address.getContactPerson())
                    .addressPhone(address.getPhone())
                    .isDefaultStr(Boolean.TRUE.equals(address.getIsDefault()) ? "是" : "否")
                    .provinceName(address.getProvinceName())
                    .cityName(address.getCityName())
                    .areaName(address.getAreaName());
        }
        return builder.build();
    }
}
