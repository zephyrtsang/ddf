package com.yelink.dfs.open.v1.production.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.user.CustomerStateEnum;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @author xiong
 * @Date 2021-04-06 21:00
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CustomerInsertOrUpdateDTO {

    /**
     * 客户编码
     */
    @Schema(description = "客户编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "客户编码不能为空")
    private String customerCode;
    /**
     * 客户名称
     */
    @Schema(description = "客户名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "客户名称不能为空")
    private String customerName;

    /**
     * 客户联系方式
     */
    @Schema(description = "客户联系方式")
    // @LogTag(name = "客户联系方式")
    @OpLogField(name = "客户联系方式")
    private String customerMobile;

    //    /**
    //     * 客户地址
    //     */
    //    @Schema(description = "客户地址")
    //    @LogTag(name = "客户地址")
    //    private String customerAddr;

    /**
     * 业务员
     */
    @Schema(description = "业务员")
    // @LogTag(name = "业务员", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "业务员")
    private String salesman;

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
     * 客户状态（创建1 生效2 停用3)
     * {@link CustomerStateEnum}
     */
    @Schema(description = "客户状态（创建1 生效2 停用3)")
    private Integer cusState;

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
     * 客户联系人
     */
    @Schema(description = "客户联系人")
    private String customerContacts;

    //    /**
    //     * 传真
    //     */
    //    @Schema(description = "传真")
    //    private String email;

    /**
     * 纳税人识别号
     */
    @Schema(description = "纳税人识别号")
    private String dutyParagraph;

    /**
     * 注册地址
     */
    @Schema(description = "注册地址")
    private String companyAddress;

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
     * 电话
     */
    @Schema(description = "电话")
    private String companyNumber;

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

//    /**
//     * 等级 A类、B类、C类
//     */
//    @Schema(description = "等级 A类、B类、C类")
//    private String level;

    /**
     * 客户关联地址
     */
    @Schema(description = "客户关联地址")
    private List<CustomerAddressUpsertEntity> customerAddressList;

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
