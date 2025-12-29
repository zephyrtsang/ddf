package com.yelink.dfs.entity.order;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfs.constant.user.CustomerStateEnum;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.dfscommon.dto.dfs.GenerateRuleDetailDTO;
import com.yelink.oplog.formatter.DateFormatter;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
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
@TableName("dfs_customer")
// @LogTag(bean = "customerServiceImpl", method = "detail", param = "customerId")
public class CustomerEntity extends Model<CustomerEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 客户id
     */
    @Schema(description = "客户id")
    @TableId(value = "customer_id", type = IdType.AUTO)
    @NotNull(groups = {Update.class}, message = "客户id不能为空")
    @ExcelIgnore
    private Integer customerId;

    /**
     * 客户编码
     */
    @Schema(description = "客户编码")
    @TableField(value = "customer_code")
    @ExcelProperty(value = "客户编码")
    @OpLogField(name = "客户编码", isKey = true)
    private String customerCode;

    /**
     * 客户名称
     */
    @Schema(description = "客户名称")
    @TableField(value = "customer_name")
    @NotBlank(groups = {Insert.class}, message = "客户名称不能为空")
    @ExcelProperty(value = "客户名称")
    @OpLogField(name = "客户名称")
    private String customerName;

    /**
     * 客户联系方式
     */
    @Schema(description = "客户联系方式")
    @TableField(value = "customer_mobile")
    // @LogTag(name = "客户联系方式")
    @OpLogField(name = "客户联系方式")
    @ExcelProperty(value = "客户联系方式")
    private String customerMobile;

//    /**
//     * 客户地址
//     */
//    @Schema(description = "客户地址")
//    @TableField(value = "customer_addr")
//    @LogTag(name = "客户地址")
//    @ExcelProperty(value = "客户地址")
//    private String customerAddr;


    /**
     * 业务员
     */
    @Schema(description = "业务员")
    @TableField(value = "salesman")
    // @LogTag(name = "业务员", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "业务员")
    @ExcelIgnore
    private String salesman;

    /**
     * 本厂对接人（已废弃，请使用salesman字段）
     * @deprecated 请使用 salesman 字段
     */
    @Deprecated
    @Schema(description = "本厂对接人（已废弃，请使用salesman字段）", hidden = true)
    @JsonIgnore
    public String getCusSuccessor() {
        return this.salesman;
    }

    /**
     * 本厂对接人（已废弃，请使用salesman字段）
     * @deprecated 请使用 salesman 字段
     */
    @Deprecated
    @JsonIgnore
    public void setCusSuccessor(String cusSuccessor) {
        this.salesman = cusSuccessor;
    }
    /**
     * 业务员姓名
     */
    @Schema(description = "业务员简称")
    @TableField(exist = false)
    @ExcelProperty(value = "业务员简称")
    private String salesmanNickName;
    /**
     * 业务员姓名
     */
    @Schema(description = "业务员联系方式")
    @TableField(exist = false)
    @ExcelProperty(value = "业务员联系方式")
    private String salesmanMobile;
    /**
     * 客户状态（创建1 生效2 停用3)
     */
    @Schema(description = "客户状态（创建1 生效2 停用3)")
    @TableField(value = "cus_state")
    @ExcelIgnore
    @OpLogField(name = "客户状态", enumClass = CustomerStateEnum.class)
    private Integer cusState;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    @TableField(exist = false)
    // @LogTag(name = "状态")
    @ExcelProperty(value = "状态")
    private String stateName;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time")
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time")
    @ExcelIgnore
    private Date updateTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    @ExcelIgnore
    private String createBy;

    /**
     * 创建人名称
     */
    @Schema(description = "创建人名称")
    @TableField(exist = false)
    @ExcelProperty(value = "创建人")
    private String createByName;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    @TableField(value = "update_by")
    @ExcelIgnore
    private String updateBy;

    @Schema(description = "修改人名称")
    @TableField(exist = false)
    @ExcelIgnore
    private String updateByName;

    /**
     * 审核人
     */
    @Schema(description = "审批人")
    @TableField(value = "approver")
    // @LogTag(name = "审核人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "审批人")
    @ExcelIgnore
    private String approver;

    /**
     * 审核人名字
     */
    @Schema(description = "审核人名字")
    @TableField(exist = false)
    @ExcelProperty(value = "审批人")
    private String approverName;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    @TableField(value = "actual_approver")
    // @LogTag(name = "实际审批人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "实际审批人")
    @ExcelIgnore
    private String actualApprover;

    /**
     * 实际审批人签名地址
     */
    @Schema(description = "实际审批人签名地址")
    @TableField(exist = false)
    @ExcelIgnore
    private String actualApproverSignatureUrl;

    /**
     * 实际审批人名字
     */
    @Schema(description = "实际审批人名字")
    @TableField(exist = false)
    @ExcelIgnore
    private String actualApproverName;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    @TableField(value = "approval_status")
    // @LogTag(name = "审批状态")
    @OpLogField(name = "审批状态", enumClass = ApprovalStatusEnum.class)
    @ExcelIgnore
    private Integer approvalStatus;

    /**
     * 审批状态名称
     */
    @Schema(description = "审批状态名称")
    @TableField(exist = false)
    @ExcelProperty(value = "审批状态名称")
    private String approvalStatusName;

    /**
     * 审批建议
     */
    @Schema(description = "审批建议")
    @TableField(value = "approval_suggestion")
    // @LogTag(name = "审批建议")
    @OpLogField(name = "审批建议")
    @ExcelIgnore
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @TableField(value = "approval_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelIgnore
    @OpLogField(name = "审批时间", formatter = DateFormatter.class)
    private Date approvalTime;

    /**
     * 客户联系人
     */
    @Schema(description = "客户联系人")
    @TableField(value = "customer_contacts")
    @ExcelProperty(value = "客户联系人")
    @OpLogField(name = "客户联系人")
    private String customerContacts;

//    /**
//     * 传真
//     */
//    @Schema(description = "传真")
//    @TableField(value = "email")
//    @ExcelProperty(value = "传真")
//    private String email;

    /**
     * 纳税人识别号
     */
    @Schema(description = "纳税人识别号")
    @TableField(value = "duty_paragraph")
    @ExcelProperty(value = "纳税人识别号")
    @OpLogField(name = "纳税人识别号")
    private String dutyParagraph;

    /**
     * 注册地址
     */
    @Schema(description = "注册地址")
    @TableField(value = "company_address")
    @ExcelProperty(value = "注册地址")
    @OpLogField(name = "注册地址")
    private String companyAddress;

    /**
     * 开户行
     */
    @Schema(description = "开户行")
    @TableField(value = "bank_account")
    @ExcelProperty(value = "开户行")
    @OpLogField(name = "开户行")
    private String bankAccount;

    /**
     * 账号
     */
    @Schema(description = "账号")
    @TableField(value = "bank_number")
    @ExcelProperty(value = "账号")
    @OpLogField(name = "账号")
    private String bankNumber;


    /**
     * 电话
     */
    @Schema(description = "电话")
    @TableField(value = "company_number")
    @ExcelProperty(value = "电话")
    @OpLogField(name = "电话")
    private String companyNumber;

    /**
     * 企业全称
     */
    @Schema(description = "企业全称")
    @TableField(value = "company_full_name")
    @ExcelProperty(value = "企业全称")
    @OpLogField(name = "企业全称")
    private String companyFullName;

//    /**
//     * 公司联系人, 手填
//     */
//    @Schema(description = "公司联系人")
//    @TableField(value = "company_contact_person")
//    @ExcelProperty(value = "公司联系人")
//    private String companyContactPerson;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    @ExcelProperty(value = "备注")
    @OpLogField(name = "备注")
    private String remark;

//    /**
//     * 等级 A类、B类、C类
//     */
//    @Schema(description = "等级 A类、B类、C类")
//    @ExcelProperty(value = "等级")
//    @TableField(value = "level")
//    private String level;

    /**
     * 客户优先级
     */
    @Schema(description = "客户优先级")
    @ExcelProperty(value = "客户优先级")
    @TableField(value = "customer_priority")
    @OpLogField(name = "客户优先级")
    private String customerPriority;
    //    /**
    //     * 客户类别
    //     */
    //    @Schema(description = "客户类别")
    //    @ExcelProperty(value = "客户类别")
    //    @TableField(value = "customer_category")
    //    private String customerCategory;
//    /**
//     * 公司网址
//     */
//    @Schema(description = "公司网址")
//    @ExcelProperty(value = "公司网址")
//    @TableField(value = "company_website")
//    private String companyWebsite;
    /**
     * 公司类型
     */
    @Schema(description = "公司类型")
    @ExcelProperty(value = "公司类型")
    @TableField(value = "company_type")
    @OpLogField(name = "公司类型")
    private String companyType;
//    /**
//     * 公司性质
//     */
//    @Schema(description = "公司性质")
//    @ExcelProperty(value = "公司性质")
//    @TableField(value = "company_property")
//    private String companyProperty;
    /**
     * 公司规模
     */
    @Schema(description = "公司规模")
    @ExcelProperty(value = "公司规模")
    @TableField(value = "company_scale")
    private String companyScale;

    /**
     * 客户档案扩展字段1
     */
    @Schema(description = "客户档案扩展字段1")
    @TableField(value = "customer_extend_field_one")
    // @LogTag(name = "客户档案扩展字段1")
    @OpLogField(name = "客户档案扩展字段1")
    private String customerExtendFieldOne;
    /**
     * 客户档案扩展字段2
     */
    @Schema(description = "客户档案扩展字段2")
    @TableField(value = "customer_extend_field_two")
    // @LogTag(name = "客户档案扩展字段2")
    @OpLogField(name = "客户档案扩展字段2")
    private String customerExtendFieldTwo;
    /**
     * 客户档案扩展字段3
     */
    @Schema(description = "客户档案扩展字段3")
    @TableField(value = "customer_extend_field_three")
    // @LogTag(name = "客户档案扩展字段3")
    @OpLogField(name = "客户档案扩展字段3")
    private String customerExtendFieldThree;
    /**
     * 客户档案扩展字段4
     */
    @Schema(description = "客户档案扩展字段4")
    @TableField(value = "customer_extend_field_four")
    // @LogTag(name = "客户档案扩展字段4")
    @OpLogField(name = "客户档案扩展字段4")
    private String customerExtendFieldFour;
    /**
     * 客户档案扩展字段5
     */
    @Schema(description = "客户档案扩展字段5")
    @TableField(value = "customer_extend_field_five")
    // @LogTag(name = "客户档案扩展字段5")
    @OpLogField(name = "客户档案扩展字段5")
    private String customerExtendFieldFive;

    /**
     * 客户档案扩展字段6
     */
    @Schema(description = "客户档案扩展字段6")
    @TableField(value = "customer_extend_field_six")
    // @LogTag(name = "客户档案扩展字段6")
    @OpLogField(name = "客户档案扩展字段6")
    private String customerExtendFieldSix;
    /**
     * 客户档案扩展字段7
     */
    @Schema(description = "客户档案扩展字段7")
    @TableField(value = "customer_extend_field_seven")
    // @LogTag(name = "客户档案扩展字段7")
    @OpLogField(name = "客户档案扩展字段7")
    private String customerExtendFieldSeven;
    /**
     * 客户档案扩展字段8
     */
    @Schema(description = "客户档案扩展字段8")
    @TableField(value = "customer_extend_field_eight")
    // @LogTag(name = "客户档案扩展字段8")
    @OpLogField(name = "客户档案扩展字段8")
    private String customerExtendFieldEight;
    /**
     * 客户档案扩展字段9
     */
    @Schema(description = "客户档案扩展字段9")
    @TableField(value = "customer_extend_field_nine")
    // @LogTag(name = "客户档案扩展字段9")
    @OpLogField(name = "客户档案扩展字段9")
    private String customerExtendFieldNine;
    /**
     * 客户档案扩展字段10
     */
    @Schema(description = "客户档案扩展字段10")
    @TableField(value = "customer_extend_field_ten")
    // @LogTag(name = "客户档案扩展字段10")
    @OpLogField(name = "客户档案扩展字段10")
    private String customerExtendFieldTen;

    /**
     * 客户物料清单
     */
    @TableField(exist = false)
    @Schema(description = "客户物料清单")
    @ExcelIgnore
    private List<CustomerMaterialListEntity> materialList;

    /**
     * 前端传递的编码规则对象
     */
    @TableField(exist = false)
    @ExcelIgnore
    private GenerateRuleDetailDTO generateRuleDetailDTO;

    /**
     * 客户关联地址
     */
    @TableField(exist = false)
    @ExcelIgnore
    private List<CustomerAddressEntity> customerAddressList;

    /**
     * 使用到的编码规则id
     *
     * @param
     * @return
     */
    @TableField(exist = false)
    private Integer numberRuleId;

    /**
     * 客户邮箱
     * @return
     */
    @Schema(description = "客户邮箱")
    @TableField(value = "customer_email")
    @ExcelProperty(value = "客户邮箱")
    private String customerEmail;

    @Override
    public Serializable pkVal() {
        return this.customerId;
    }


    public interface Insert {
    }

    public interface Update {
    }
}
