package com.yelink.dfs.open.v1.production.dto;

import com.yelink.dfs.constant.user.CustomerStateEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author xiong
 * @Date 2021-04-06 21:00
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CustomerAddressDTO {
    /**
     * 客户编码
     */
    private String customerCode;
    /**
     * 客户名称
     */
    private String customerName;
    /**
     * 客户联系方式
     */
    private String customerMobile;
    /**
     * 业务员
     */
    private String salesman;

    /**
     * 本厂对接人（已废弃，请使用salesman字段）
     * @deprecated 请使用 salesman 字段
     */
    @Deprecated
    public String getCusSuccessor() {
        return this.salesman;
    }

    /**
     * 本厂对接人（已废弃，请使用salesman字段）
     * @deprecated 请使用 salesman 字段
     */
    @Deprecated
    public void setCusSuccessor(String cusSuccessor) {
        this.salesman = cusSuccessor;
    }

    /**
     * 客户状态（创建1 生效2 停用3)
     * {@link CustomerStateEnum}
     */
    private Integer cusState;
    private String cusStateName;
    /**
     * 公司联系方式
     */
    private String companyNumber;
    //    /**
    //     * 公司联系人, 手填
    //     */
    //    private String companyContactPerson;
    /**
     * 客户联系人
     */
    private String customerContacts;
    /**
     * 客户优先级
     */
    private String customerPriority;
    //    /**
    //     * 客户类别
    //     */
    //    private String customerCategory;
    //    /**
    //     * 公司网址
    //     */
    //    private String companyWebsite;
    /**
     * 公司类型
     */
    private String companyType;
    //    /**
    //     * 公司性质
    //     */
    //    private String companyProperty;
    /**
     * 公司规模
     */
    private String companyScale;

    /**
     * 企业全称
     */
    private String companyFullName;

    /**
     * 省份id
     */
    private Integer provinceId;
    /**
     * 省份名称
     */
    private String provinceName;
    /**
     * 城市id
     */
    private Integer cityId;
    /**
     * 城市名称
     */
    private String cityName;
    /**
     * 区域id
     */
    private Integer areaId;
    /**
     * 区域名称
     */
    private String areaName;
    /**
     * 详细地址
     */
    private String detailAddress;
    /**
     * 联系人
     */
    private String contactPerson;
    /**
     * 联系方式
     */
    private String phone;
    /**
     * 电子邮箱
     */
    private String email;
    /**
     * 是否为默认地址
     */
    private Boolean isDefault;
}
