package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.constant.order.MaterialListTakeOutStateEnum;
import com.yelink.dfscommon.constant.ams.MaterialListStateEnum;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.dfscommon.constant.dfs.MaterialListRelateOrderEnum;
import com.yelink.filter.orm.annotations.DynamicSelection;
import com.yelink.filter.orm.annotations.FieldConfigMapping;
import com.yelink.filter.orm.annotations.FieldPathOverride;
import com.yelink.filter.orm.annotations.FieldPathOverrides;
import com.yelink.filter.orm.annotations.Many2One;
import com.yelink.filter.orm.annotations.NameSearch;
import com.yelink.filter.orm.annotations.OrmField;
import com.yelink.filter.orm.annotations.OrmTable;
import com.yelink.filter.orm.annotations.SearchViewField;
import com.yelink.filter.orm.annotations.Selection;
import com.yelink.filter.orm.metadata.FieldType;
import com.yelink.filter.orm.metadata.QueryOperator;
import com.yelink.filter.orm.metadata.SelectionOption;

import java.util.Date;
import java.util.List;

/**
 * 生产工单用料清单查询模型，定义可筛选的字段
 *
 * @author zwq
 * @date 2025/8/1 14:00
 */
@FieldPathOverrides({
        @FieldPathOverride(
                fieldCode = "businessUnitCode",
                fieldPath = "businessUnitCode",
                moduleCode = "baseMaterialLineField",
                isShow = "true",
                customName = "业务单元编码"
        ),
        @FieldPathOverride(
                fieldCode = "businessUnitName",
                fieldPath = "businessUnitName",
                moduleCode = "baseMaterialLineField",
                isShow = "true",
                customName = "业务单元名称"
        ),
        @FieldPathOverride(
                fieldCode = "relateAuxiliaryAttr",
                fieldPath = "relatedSkuModel.skuName",
                moduleCode = "baseField"
        ),
        @FieldPathOverride(
                fieldCode = "approvalSuggestion",
                fieldPath = "approvalSuggestion",
                moduleCode = "baseField",
                isShow = "true",
                customName = "审批建议"
        ),
        @FieldPathOverride(
                fieldCode = "approvalTime",
                fieldPath = "approvalTime",
                moduleCode = "baseField",
                isShow = "true",
                customName = "审批时间"
        ),
        @FieldPathOverride(
                fieldCode = "approver",
                fieldPath = "approver",
                moduleCode = "baseField",
                isShow = "true",
                customName = "指定审批人"
        ),
        @FieldPathOverride(
                fieldCode = "approvalStatus",
                fieldPath = "approvalStatus",
                moduleCode = "baseField",
                isShow = "true",
                customName = "审批状态"
        ),
        @FieldPathOverride(
                fieldCode = "actualApprover",
                fieldPath = "actualApprover",
                moduleCode = "baseField",
                isShow = "true",
                customName = "实际审批人"
        )
})
@OrmTable(name = "dfs_work_order_material_list", alias = "woml", modelName = QueryConstants.ModelNames.WORK_ORDER_MATERIAL_LIST)
@NameSearch(
        searchFields = {"material_list_code"},
        displayNameTemplate = "{material_list_code}",
        enableCache = true,
        cacheExpiry = 600
)
@FieldConfigMapping(fullPathCode = "workOrderMaterialList.list.order")
public class WorkOrderMaterialListQueryModel {

    // ========== 主表字段 ==========

    @OrmField(type = FieldType.INTEGER, column = "material_list_id", string = "用料清单ID", searchable = true, sortable = true, primaryKey = true)
    private Integer materialListId;

    @OrmField(type = FieldType.CHAR, column = "material_list_code", string = "用料清单编号", searchable = true, sortable = true)
    @SearchViewField
    private String materialListCode;

    @Selection(enumClass = MaterialListStateEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "state", string = "用料清单状态", searchable = true, sortable = true)
    @SearchViewField
    private Integer state;

    @Selection(enumClass = MaterialListTakeOutStateEnum.class)
    @OrmField(type = FieldType.SELECTION, string = "领料状态", searchable = true, sortable = true)
    @SearchViewField
    private String takeOutState;

    // ========== 关联单据字段 ==========

    @Selection(enumClass = MaterialListRelateOrderEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "relate_type", string = "关联单据类型", searchable = true, sortable = true)
    private String relateType;

    @OrmField(type = FieldType.CHAR, column = "relate_number", string = "关联单据编号", searchable = true, sortable = true)
    @SearchViewField
    private String relateNumber;

    // ========== BOM相关字段 ==========

    @OrmField(type = FieldType.INTEGER, column = "bom_id", string = "BOM ID", searchable = true, sortable = true)
    private Integer bomId;

    @OrmField(type = FieldType.INTEGER, column = "bom_version_revision", string = "BOM版本修订次数", searchable = true, sortable = true)
    private Integer bomVersionRevision;

    // ========== 单据类型字段 ==========

    @DynamicSelection(
            provider = "orderTypeProvider",
            parameters = {
                    "categoryCode=workOrderMaterialList"
            },
            enableCache = false,
            cacheExpiry = 600,
            cacheKeyPrefix = "workOrderMaterialListType"
    )
    @OrmField(type = FieldType.DYNAMIC_SELECTION, column = "order_type", string = "单据类型", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "orderTypeName")
    private List<SelectionOption> orderType;

    @DynamicSelection(
            provider = "businessTypeProvider",
            parameters = {
                    "categoryCode=workOrderMaterialList"
            },
            enableCache = true,
            cacheExpiry = 600,
            cacheKeyPrefix = "workOrderMaterialListBusinessType"
    )
    @OrmField(type = FieldType.DYNAMIC_SELECTION, column = "business_type", string = "业务类型", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "businessTypeName")
    private List<SelectionOption> businessType;


    // ========== 审批相关字段 ==========

    @Selection(enumClass = ApprovalStatusEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "approval_status", string = "审批状态", searchable = true, sortable = true)
    private Integer approvalStatus;

    @OrmField(type = FieldType.TEXT, column = "approval_suggestion", string = "审批建议", searchable = true, sortable = false)
    private String approvalSuggestion;

    @OrmField(type = FieldType.DATETIME, column = "approval_time", string = "审批时间", searchable = true, sortable = true)
    private Date approvalTime;

    @OrmField(type = FieldType.ONE2ONE, string = "指定审批人", searchable = true, sortable = false)
    @Many2One(joinCondition = "approver=user_name")
    private UserQueryModel approver;

    @OrmField(type = FieldType.ONE2ONE, string = "实际审批人", searchable = true, sortable = false)
    @Many2One(joinCondition = "actual_approver=user_name")
    private UserQueryModel actualApprover;

    // ========== 系统字段 ==========

    @OrmField(type = FieldType.DATETIME, column = "create_time", string = "创建时间", searchable = true, sortable = true)
    private Date createTime;

    @OrmField(type = FieldType.DATETIME, column = "update_time", string = "修改时间", searchable = true, sortable = true)
    private Date updateTime;

    @OrmField(type = FieldType.ONE2ONE, column = "create_by", string = "创建人", searchable = true, sortable = false)
    @Many2One(joinCondition = "create_by=user_name")
    @FieldConfigMapping(fieldCode = "createName")
    private UserQueryModel createBy;

    @OrmField(type = FieldType.ONE2ONE, column = "update_by", string = "修改人", searchable = true, sortable = false)
    @Many2One(joinCondition = "update_by=user_name")
    @FieldConfigMapping(fieldCode = "updateByName")
    private UserQueryModel updateBy;

    @OrmField(type = FieldType.TEXT, column = "remark", string = "备注", searchable = true, sortable = false)
    private String remark;

    // ========== 业务主体字段 ==========

    @OrmField(type = FieldType.CHAR, column = "business_unit_code", string = "业务主体编码", searchable = true, sortable = true)
    private String businessUnitCode;

    @OrmField(type = FieldType.CHAR, column = "business_unit_name", string = "业务主体名称", searchable = true, sortable = true)
    private String businessUnitName;

    // ========== 拓展字段 ==========

    @OrmField(type = FieldType.CHAR, column = "material_list_extend_field_one", string = "用料清单拓展字段1", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "materialListExtendFieldOneName", moduleCode = "baseExtendField")
    @SearchViewField
    private String materialListExtendFieldOne;

    @OrmField(type = FieldType.CHAR, column = "material_list_extend_field_two", string = "用料清单拓展字段2", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "materialListExtendFieldTwoName", moduleCode = "baseExtendField")
    @SearchViewField
    private String materialListExtendFieldTwo;

    @OrmField(type = FieldType.CHAR, column = "material_list_extend_field_three", string = "用料清单拓展字段3", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "materialListExtendFieldThreeName", moduleCode = "baseExtendField")
    @SearchViewField
    private String materialListExtendFieldThree;

    @OrmField(type = FieldType.CHAR, column = "material_list_extend_field_four", string = "用料清单拓展字段4", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "materialListExtendFieldFourName", moduleCode = "baseExtendField")
    @SearchViewField
    private String materialListExtendFieldFour;

    @OrmField(type = FieldType.CHAR, column = "material_list_extend_field_five", string = "用料清单拓展字段5", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "materialListExtendFieldFiveName", moduleCode = "baseExtendField")
    @SearchViewField
    private String materialListExtendFieldFive;

    /**
     * 生产工单用料清单扩展字段6
     */
    @OrmField(type = FieldType.CHAR, column = "material_list_extend_field_six", string = "用料清单拓展字段6", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "materialListExtendFieldSixName", moduleCode = "baseExtendField")
    @SearchViewField
    private String materialListExtendFieldSix;

    /**
     * 生产工单用料清单扩展字段7
     */
    @OrmField(type = FieldType.CHAR, column = "material_list_extend_field_seven", string = "用料清单拓展字段7", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "materialListExtendFieldSevenName", moduleCode = "baseExtendField")
    @SearchViewField
    private String materialListExtendFieldSeven;

    /**
     * 生产工单用料清单扩展字段8
     */
    @OrmField(type = FieldType.CHAR, column = "material_list_extend_field_eight", string = "用料清单拓展字段8", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "materialListExtendFieldEightName", moduleCode = "baseExtendField")
    @SearchViewField
    private String materialListExtendFieldEight;

    /**
     * 生产工单用料清单扩展字段9
     */
    @OrmField(type = FieldType.CHAR, column = "material_list_extend_field_nine", string = "用料清单拓展字段9", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "materialListExtendFieldNineName", moduleCode = "baseExtendField")
    @SearchViewField
    private String materialListExtendFieldNine;

    /**
     * 生产工单用料清单扩展字段10
     */
    @OrmField(type = FieldType.CHAR, column = "material_list_extend_field_ten", string = "用料清单拓展字段10", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "materialListExtendFieldTenName", moduleCode = "baseExtendField")
    @SearchViewField
    private String materialListExtendFieldTen;


    @Many2One(joinCondition = "relate_sku_id=sku_id")
    @OrmField(type = FieldType.MANY2ONE, string = "关联单据特征参数", searchable = true, sortable = false)
    private SkuQueryModel relatedSkuModel;

}
