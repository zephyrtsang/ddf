package com.yelink.dfs.open.v1.production.dto;

import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import com.yelink.dfscommon.common.sort.SortField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author sunwu
 * @Date 2022/8/4 19:31
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CustomerSelectDTO extends BaseSortPageDTO {
    /**
     * 客户编码
     */
    @SortField(column = "customer_code")
    @Schema(description = "客户编码")
    private String customerCode;
    /**
     * 多个客户编码
     */
    @Schema(description = "客户编码")
    private List<String> customerCodes;
    /**
     * 客户名称
     */
    @SortField(column = "customer_name")
    @Schema(description = "客户名称")
    private String customerName;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    private String approvalStatus;

    /**
     * 客户状态（创建1 生效2 停用3)
     */
    @Schema(description = "客户状态（创建1 生效2 停用3)")
    private String cusState;

    /**
     * 客户联系人
     */
    @Schema(description = "客户联系人")
    private String customerContacts;

    /**
     * 业务员
     */
    @SortField(column = "salesman")
    @Schema(description = "业务员")
    private String salesman;

    /**
     * 业务员简称
     */
    @Schema(description = "业务员简称")
    private String salesmanNickName;

    /**
     * 业务员手机号
     */
    @Schema(description = "业务员手机号")
    private String salesmanMobile;

    /**
     * 本厂对接人（已废弃，请使用salesman字段）
     * @deprecated 请使用 salesman 字段
     */
    @Deprecated
    @Schema(description = "本厂对接人（已废弃，请使用salesman字段）", hidden = true)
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
     * 客户联系方式
     */
    @Schema(description = "客户联系方式")
    private String customerMobile;

//    /**
//     * 客户地址
//     */
//    @Schema(description = "客户地址")
//    private String customerAddr;

    /**
     * 传真
     */
    @Schema(description = "传真")
    private String email;

    /**
     * 客户优先级
     */
    @SortField(column = "customer_priority")
    @Schema(description = "客户优先级")
    private String customerPriority;

//    /**
//     * 客户类别
//     */
//    @Schema(description = "客户类别")
//    private String customerCategory;

    /**
     * 公司类型
     */
    @Schema(description = "公司类型")
    private String companyType;
    /**
     * 公司性质
     */
    @Schema(description = "公司性质")
    private String companyProperty;

    /**
     * 注册地址
     */
    @Schema(description = "注册地址")
    private String companyAddress;

    /**
     * 电话
     */
    @Schema(description = "电话")
    private String companyNumber;

    /**
     * 开户行
     */
    @Schema(description = "开户行")
    private String bankAccount;

    /**
     * 账号
     */
    @Schema(description = "账号")
    private String bankNumber;

    /**
     * 纳税人识别号
     */
    @Schema(description = "纳税人识别号")
    private String dutyParagraph;

    /**
     * 企业全称
     */
    @Schema(description = "企业全称")
    private String companyFullName;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 创建时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "创建时间 yyyy-MM-dd HH:mm:ss")
    private String createStartTime;
    /**
     * 创建时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "创建时间 yyyy-MM-dd HH:mm:ss")
    private String createEndTime;

    /**
     * 创建时间
     */
    @SortField(column = "create_time")
    @Schema(description = "创建时间，可对该字段排序（create_time）")
    private Date createTime;

    /**
     * 更新时间
     */
    @SortField(column = "update_time")
    @Schema(description = "更新时间，可对该字段排序（update_time）")
    private Date updateTime;

    /**
     * 公司规模
     */
    @Schema(description = "公司规模")
    private String companyScale;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createByName;

    /**
     * 客户档案扩展字段1
     */
    @Schema(description = "客户档案扩展字段1")
    private String customerExtendFieldOne;

    /**
     * 客户档案扩展字段2
     */
    @Schema(description = "客户档案扩展字段2")
    private String customerExtendFieldTwo;

    /**
     * 客户档案扩展字段3
     */
    @Schema(description = "客户档案扩展字段3")
    private String customerExtendFieldThree;

    /**
     * 客户档案扩展字段4
     */
    @Schema(description = "客户档案扩展字段4")
    private String customerExtendFieldFour;

    /**
     * 客户档案扩展字段5
     */
    @Schema(description = "客户档案扩展字段5")
    private String customerExtendFieldFive;

    /**
     * 客户档案扩展字段6
     */
    @Schema(description = "客户档案扩展字段6")
    private String customerExtendFieldSix;

    /**
     * 客户档案扩展字段7
     */
    @Schema(description = "客户档案扩展字段7")
    private String customerExtendFieldSeven;

    /**
     * 客户档案扩展字段8
     */
    @Schema(description = "客户档案扩展字段8")
    private String customerExtendFieldEight;

    /**
     * 客户档案扩展字段9
     */
    @Schema(description = "客户档案扩展字段9")
    private String customerExtendFieldNine;

    /**
     * 客户档案扩展字段10
     */
    @Schema(description = "客户档案扩展字段10")
    private String customerExtendFieldTen;
    /**
     * 客户邮箱
     */
    @Schema(description = "客户邮箱")
    private String customerEmail;

}
