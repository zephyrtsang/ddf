package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.constant.user.CustomerStateEnum;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.filter.orm.annotations.FieldConfigMapping;
import com.yelink.filter.orm.annotations.Many2One;
import com.yelink.filter.orm.annotations.NameSearch;
import com.yelink.filter.orm.annotations.OrmField;
import com.yelink.filter.orm.annotations.OrmTable;
import com.yelink.filter.orm.annotations.Selection;
import com.yelink.filter.orm.metadata.FieldType;

import java.util.Date;

/**
 * 客户查询模型，对应视图 dfs_customer
 * 用于字段定义与动态筛选。
 * @author cwp
 * @date 2025/8/11 11:00
 */
@OrmTable(name = "dfs_customer", alias = "cus", modelName = QueryConstants.ModelNames.CUSTOMER)
@NameSearch(
	searchFields = {"customer_code", "customer_name", "customer_mobile"},
	recName = "customer_name",
	displayNameTemplate = "[{customer_code}] {customer_name}",
	enableCache = true,
	cacheExpiry = 600
)
@FieldConfigMapping(fullPathCode = "customer.list")
public class CustomerQueryModel {

    // ========== 主表字段 ==========

    @OrmField(type = FieldType.INTEGER, column = "customer_id", string = "客户ID", searchable = true, sortable = true, primaryKey = true)
    private Integer customerId;

    @OrmField(type = FieldType.CHAR, column = "customer_code", string = "客户代号", searchable = true, sortable = true)
    private String customerCode;

    @OrmField(type = FieldType.CHAR, column = "customer_name", string = "客户名称", searchable = true, sortable = true)
    private String customerName;

    @OrmField(type = FieldType.CHAR, column = "customer_mobile", string = "客户联系方式", searchable = true, sortable = true)
    private String customerMobile;

    @OrmField(type = FieldType.CHAR, column = "customer_addr", string = "客户地址", searchable = true, sortable = true)
    private String customerAddr;

    @OrmField(type = FieldType.ONE2ONE, string = "业务员", searchable = true, sortable = false)
    @Many2One(joinCondition = "cus_successor=user_name")
    private UserQueryModel cusSuccessor;

    @Selection(enumClass = CustomerStateEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "cus_state", string = "客户状态", searchable = true, sortable = true)
    private Integer cusState;

    @OrmField(type = FieldType.DATETIME, column = "create_time", string = "创建时间", searchable = true, sortable = true)
    private Date createTime;

    @OrmField(type = FieldType.DATETIME, column = "update_time", string = "更新时间", searchable = true, sortable = true)
    private Date updateTime;

    @OrmField(type = FieldType.ONE2ONE, string = "创建人", searchable = true, sortable = false)
    @Many2One(joinCondition = "create_by=user_name")
    private UserQueryModel createBy;

    @OrmField(type = FieldType.ONE2ONE, string = "修改人", searchable = true, sortable = false)
    @Many2One(joinCondition = "update_by=user_name")
    private UserQueryModel updateBy;
    
    @Selection(enumClass = ApprovalStatusEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "approval_status", string = "审批状态", searchable = true, sortable = true)
    private Integer approvalStatus;

    @OrmField(type = FieldType.TEXT, column = "approval_suggestion", string = "审批建议", searchable = true, sortable = false)
    private String approvalSuggestion;

    @OrmField(type = FieldType.DATETIME, column = "approval_time", string = "审批时间", searchable = true, sortable = true)
    private Date approvalTime;

    @OrmField(type = FieldType.CHAR, column = "approver", string = "审批人", searchable = true, sortable = true)
    private String approver;

    @OrmField(type = FieldType.CHAR, column = "actual_approver", string = "实际审批人", searchable = true, sortable = true)
    private String actualApprover;

    @OrmField(type = FieldType.CHAR, column = "customer_contacts", string = "客户联系人", searchable = true, sortable = true)
    private String customerContacts;

    @OrmField(type = FieldType.CHAR, column = "email", string = "传真", searchable = true, sortable = true)
    private String email;

    @OrmField(type = FieldType.CHAR, column = "duty_paragraph", string = "税号", searchable = true, sortable = true)
    private String dutyParagraph;

    @OrmField(type = FieldType.CHAR, column = "bank_account", string = "银行账户", searchable = true, sortable = true)
    private String bankAccount;

    @OrmField(type = FieldType.CHAR, column = "bank_number", string = "银行账号", searchable = true, sortable = true)
    private String bankNumber;

    @OrmField(type = FieldType.CHAR, column = "company_number", string = "公司联系方式", searchable = true, sortable = true)
    private String companyNumber;

    @OrmField(type = FieldType.CHAR, column = "company_address", string = "公司地址", searchable = true, sortable = true)
    private String companyAddress;

    @OrmField(type = FieldType.CHAR, column = "company_contact_person", string = "公司联系人", searchable = true, sortable = true)
    private String companyContactPerson;

    @OrmField(type = FieldType.TEXT, column = "remark", string = "备注", searchable = true, sortable = false)
    private String remark;

    @Selection(options = {
	    @Selection.Option(value = "A", label = "A类"),
	    @Selection.Option(value = "B", label = "B类"),
	    @Selection.Option(value = "C", label = "C类")
    })
    @OrmField(type = FieldType.SELECTION, column = "level", string = "等级", searchable = true, sortable = true)
    private String level;

    @OrmField(type = FieldType.CHAR, column = "customer_priority", string = "客户优先级", searchable = true, sortable = true)
    private String customerPriority;

    @OrmField(type = FieldType.CHAR, column = "customer_category", string = "客户类别", searchable = true, sortable = true)
    private String customerCategory;

    @OrmField(type = FieldType.CHAR, column = "company_website", string = "公司网址", searchable = true, sortable = true)
    private String companyWebsite;

    @OrmField(type = FieldType.CHAR, column = "company_type", string = "公司类型", searchable = true, sortable = true)
    private String companyType;

    @OrmField(type = FieldType.CHAR, column = "company_property", string = "公司性质", searchable = true, sortable = true)
    private String companyProperty;

    @OrmField(type = FieldType.CHAR, column = "company_scale", string = "公司规模", searchable = true, sortable = true)
    private String companyScale;

    // ========== 拓展字段 ==========

    @OrmField(type = FieldType.CHAR, column = "work_order_extend_field_one", string = "客户扩展字段1", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseExtendField")
    private String customerExtendFieldOne;

    @OrmField(type = FieldType.CHAR, column = "work_order_extend_field_two", string = "客户扩展字段2", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseExtendField")
    private String customerExtendFieldTwo;

    @OrmField(type = FieldType.CHAR, column = "work_order_extend_field_three", string = "客户扩展字段3", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseExtendField")
    private String customerExtendFieldThree;

    @OrmField(type = FieldType.CHAR, column = "work_order_extend_field_four", string = "客户扩展字段4", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseExtendField")
    private String customerExtendFieldFour;

    @OrmField(type = FieldType.CHAR, column = "work_order_extend_field_five", string = "客户扩展字段5", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseExtendField")
    private String customerExtendFieldFive;

    @OrmField(type = FieldType.CHAR, column = "work_order_extend_field_six", string = "客户扩展字段6", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseExtendField")
    private String customerExtendFieldSix;

    @OrmField(type = FieldType.CHAR, column = "work_order_extend_field_seven", string = "客户扩展字段7", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseExtendField")
    private String customerExtendFieldSeven;

    @OrmField(type = FieldType.CHAR, column = "work_order_extend_field_eight", string = "客户扩展字段8", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseExtendField")
    private String customerExtendFieldEight;

    @OrmField(type = FieldType.CHAR, column = "work_order_extend_field_nine", string = "客户扩展字段9", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseExtendField")
    private String customerExtendFieldNine;

    @OrmField(type = FieldType.CHAR, column = "work_order_extend_field_ten", string = "客户扩展字段10", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseExtendField")
    private String customerExtendFieldTen;

}
