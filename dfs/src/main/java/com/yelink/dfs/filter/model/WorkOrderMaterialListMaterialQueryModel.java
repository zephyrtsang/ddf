package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.constant.order.MaterialListTakeOutStateEnum;
import com.yelink.dfs.constant.product.BomItemTypeEnum;
import com.yelink.dfscommon.constant.ams.MaterialListStateEnum;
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

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 生产工单用料清单物料查询模型，定义可筛选的字段
 *
 * @author zwq
 * @date 2025/8/1 14:00
 */
@FieldPathOverrides({
        @FieldPathOverride(
                fieldCode = "state",
                fieldPath = "workOrderMaterialList.state",
                moduleCode = "baseField"
        ),
        @FieldPathOverride(
                fieldCode = "takeOutState",
                fieldPath = "workOrderMaterialList.takeOutState",
                moduleCode = "baseField"
        ),
        @FieldPathOverride(
                fieldCode = "relateAuxiliaryAttr",
                fieldPath = "workOrderMaterialList.relatedSkuModel.skuName",
                moduleCode = "baseField"
        ),
        @FieldPathOverride(
                fieldCode = "auxiliaryAttr",
                fieldPath = "skuModel.skuName",
                moduleCode = "baseMaterialLineField"
        ),
        @FieldPathOverride(
                fieldCode = "businessUnitCode",
                fieldPath = "workOrderMaterialList.businessUnitCode",
                moduleCode = "baseMaterialLineField",
                isShow = "true",
                customName = "业务单元编码"
        ),
        @FieldPathOverride(
                fieldCode = "businessUnitName",
                fieldPath = "workOrderMaterialList.businessUnitName",
                moduleCode = "baseMaterialLineField",
                isShow = "true",
                customName = "业务单元名称"
        ),
        @FieldPathOverride(
                fieldCode = "approvalSuggestion",
                fieldPath = "workOrderMaterialList.approvalSuggestion",
                moduleCode = "baseField",
                isShow = "true",
                customName = "审批建议"
        ),
        @FieldPathOverride(
                fieldCode = "approvalTime",
                fieldPath = "workOrderMaterialList.approvalTime",
                moduleCode = "baseField",
                isShow = "true",
                customName = "审批时间"
        ),
        @FieldPathOverride(
                fieldCode = "approver",
                fieldPath = "workOrderMaterialList.approver",
                moduleCode = "baseField",
                isShow = "true",
                customName = "指定审批人"
        ),
        @FieldPathOverride(
                fieldCode = "approvalStatus",
                fieldPath = "workOrderMaterialList.approvalStatus",
                moduleCode = "baseField",
                isShow = "true",
                customName = "审批状态"
        ),
        @FieldPathOverride(
                fieldCode = "actualApprover",
                fieldPath = "workOrderMaterialList.actualApprover",
                moduleCode = "baseField",
                isShow = "true",
                customName = "实际审批人"
        )
})
@OrmTable(name = "dfs_work_order_material_list_material", alias = "womlm", modelName = QueryConstants.ModelNames.WORK_ORDER_MATERIAL_LIST_MATERIAL)
@NameSearch(
        searchFields = {"material_list_code", "material_code"},
        displayNameTemplate = "{material_list_code} <-> {material_code}",
        enableCache = true,
        cacheExpiry = 600
)
@FieldConfigMapping(fullPathCode = "workOrderMaterialList.list.material")
public class WorkOrderMaterialListMaterialQueryModel {

    // ========== 主表字段 ==========

    @OrmField(type = FieldType.INTEGER, column = "id", string = "用料清单物料ID", searchable = true, sortable = true, primaryKey = true)
    private Integer id;

    @OrmField(type = FieldType.INTEGER, column = "material_list_id", string = "用料清单ID", searchable = true, sortable = true)
    private Integer materialListId;

    @OrmField(type = FieldType.CHAR, column = "material_list_code", string = "用料清单编号", searchable = true, sortable = true)
    @SearchViewField
    private String materialListCode;

    @OrmField(type = FieldType.FLOAT, column = "material_list_plan_quantity", string = "用料清单计划数量", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private BigDecimal materialListPlanQuantity;

    // ========== 物料相关字段 ==========

    @OrmField(type = FieldType.CHAR, column = "material_code", string = "物料编码", searchable = true, sortable = true)
    @SearchViewField
    @FieldConfigMapping(fieldCode = "code", moduleCode = "baseMaterialLineField")
    private String materialCode;

    @OrmField(type = FieldType.CHAR, column = "external_material_id", string = "ERP关联物料行ID", searchable = true, sortable = true)
    private String externalMaterialId;

    // ========== BOM相关字段 ==========

    @OrmField(type = FieldType.FLOAT, column = "bom_numerator", string = "BOM分子", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private BigDecimal bomNumerator;

    @OrmField(type = FieldType.FLOAT, column = "bom_denominator", string = "BOM分母", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private BigDecimal bomDenominator;

    @OrmField(type = FieldType.INTEGER, column = "bom_raw_material_id", string = "BOM子物料ID", searchable = true, sortable = true)
    private Integer bomRawMaterialId;

    @OrmField(type = FieldType.CHAR, column = "bom_raw_material_extend_one", string = "BOM子物料拓展字段", searchable = true, sortable = true)
    private String bomRawMaterialExtendOne;

    // ========== 数量相关字段 ==========

    @OrmField(type = FieldType.FLOAT, column = "plan_quantity", string = "计划数量", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private BigDecimal planQuantity;

    @OrmField(type = FieldType.FLOAT, column = "actual_quantity", string = "实际数量", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private BigDecimal actualQuantity;

    @OrmField(type = FieldType.FLOAT, column = "reference_quantity", string = "参考数量", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private BigDecimal referenceQuantity;

    @OrmField(type = FieldType.FLOAT, column = "total_material_issued", string = "累计补料出库数", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private BigDecimal totalMaterialIssued;

    @OrmField(type = FieldType.FLOAT, column = "return_quantity", string = "退料数量", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private BigDecimal returnQuantity;

    @OrmField(type = FieldType.FLOAT, column = "push_down_quantity", string = "已下推数量", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseMaterialLineField")
    private BigDecimal pushDownQuantity;

    // ========== 子项类型字段 ==========

    @Selection(enumClass = BomItemTypeEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "sub_type", string = "子项类型", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "subTypeName", moduleCode = "baseMaterialLineField")
    private Integer subType;

    @OrmField(type = FieldType.INTEGER, column = "seq", string = "序号", searchable = true, sortable = true)
    private Integer seq;

    @OrmField(type = FieldType.BOOLEAN, column = "is_replace", string = "是否替代料", searchable = true, sortable = true)
    private Boolean isReplace;

    @OrmField(type = FieldType.INTEGER, column = "parent_id", string = "父物料ID", searchable = true, sortable = true)
    private Integer parentId;

    @OrmField(type = FieldType.FLOAT, column = "replace_ratio", string = "替代比例", searchable = true, sortable = true)
    private BigDecimal replaceRatio;

    // ========== 下推标识字段 ==========

    @DynamicSelection(
            provider = "pushDownIdentifierProvider",
            parameters = {
                    "categoryCode=production.workOrderMaterialsListPushDownConfig",
                    "name=生产工单用料清单物料"
            },
            enableCache = false,
            cacheExpiry = 600,
            cacheKeyPrefix = "pushDownIdentifier"
    )
    @OrmField(type = FieldType.DYNAMIC_SELECTION, string = "下推标识", searchable = true, sortable = true, supportedOperators = {QueryOperator.EQ})
    @FieldConfigMapping(fieldCode = "pushDownIdentifier", moduleCode = "baseField")
    private List<SelectionOption> pushDownIdentifier;

    // ========== 系统字段 ==========

    @OrmField(type = FieldType.DATETIME, column = "create_time", string = "创建时间", searchable = true, sortable = true)
    private Date createTime;

//    @OrmField(type = FieldType.DATETIME, column = "update_time", string = "修改时间", searchable = true, sortable = true)
//    private Date updateTime;
//
//    @OrmField(type = FieldType.ONE2ONE, column = "create_by", string = "创建人", searchable = true, sortable = false)
//    @Many2One(joinCondition = "create_by=user_name")
//    @FieldConfigMapping(fieldCode = "createName")
//    private UserQueryModel createBy;
//
//    @OrmField(type = FieldType.ONE2ONE, column = "update_by", string = "修改人", searchable = true, sortable = false)
//    @Many2One(joinCondition = "update_by=user_name")
//    @FieldConfigMapping(fieldCode = "updateByName")
//    private UserQueryModel updateBy;

    @OrmField(type = FieldType.TEXT, column = "remark", string = "备注", searchable = true, sortable = false)
    private String remark;

    // ========== 业务主体字段 ==========

    @OrmField(type = FieldType.CHAR, column = "business_unit_code", string = "业务主体编码", searchable = true, sortable = true)
    private String businessUnitCode;

    @OrmField(type = FieldType.CHAR, column = "business_unit_name", string = "业务主体名称", searchable = true, sortable = true)
    private String businessUnitName;

    // ========== 拓展字段 ==========

    @OrmField(type = FieldType.CHAR, column = "material_list_material_extend_field_one", string = "用料清单物料拓展字段1", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "materialListMaterialExtendFieldOneName", moduleCode = "baseMaterialLineExtendField")
    @SearchViewField
    private String materialListMaterialExtendFieldOne;

    @OrmField(type = FieldType.CHAR, column = "material_list_material_extend_field_two", string = "用料清单物料拓展字段2", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "materialListMaterialExtendFieldTwoName", moduleCode = "baseMaterialLineExtendField")
    @SearchViewField
    private String materialListMaterialExtendFieldTwo;

    @OrmField(type = FieldType.CHAR, column = "material_list_material_extend_field_three", string = "用料清单物料拓展字段3", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "materialListMaterialExtendFieldThreeName", moduleCode = "baseMaterialLineExtendField")
    @SearchViewField
    private String materialListMaterialExtendFieldThree;

    @OrmField(type = FieldType.CHAR, column = "material_list_material_extend_field_four", string = "用料清单物料拓展字段4", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "materialListMaterialExtendFieldFourName", moduleCode = "baseMaterialLineExtendField")
    @SearchViewField
    private String materialListMaterialExtendFieldFour;

    @OrmField(type = FieldType.CHAR, column = "material_list_material_extend_field_five", string = "用料清单物料拓展字段5", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "materialListMaterialExtendFieldFiveName", moduleCode = "baseMaterialLineExtendField")
    @SearchViewField
    private String materialListMaterialExtendFieldFive;

    @OrmField(type = FieldType.CHAR, column = "material_list_material_extend_field_six", string = "用料清单物料拓展字段6", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "materialListMaterialExtendFieldSixName", moduleCode = "baseMaterialLineExtendField")
    @SearchViewField
    private String materialListMaterialExtendFieldSix;

    @OrmField(type = FieldType.CHAR, column = "material_list_material_extend_field_seven", string = "用料清单物料拓展字段7", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "materialListMaterialExtendFieldSevenName", moduleCode = "baseMaterialLineExtendField")
    @SearchViewField
    private String materialListMaterialExtendFieldSeven;

    @OrmField(type = FieldType.CHAR, column = "material_list_material_extend_field_eight", string = "用料清单物料拓展字段8", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "materialListMaterialExtendFieldEightName", moduleCode = "baseMaterialLineExtendField")
    @SearchViewField
    private String materialListMaterialExtendFieldEight;

    @OrmField(type = FieldType.CHAR, column = "material_list_material_extend_field_nine", string = "用料清单物料拓展字段9", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "materialListMaterialExtendFieldNineName", moduleCode = "baseMaterialLineExtendField")
    @SearchViewField
    private String materialListMaterialExtendFieldNine;

    @OrmField(type = FieldType.CHAR, column = "material_list_material_extend_field_ten", string = "用料清单物料拓展字段10", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "materialListMaterialExtendFieldTenName", moduleCode = "baseMaterialLineExtendField")
    @SearchViewField
    private String materialListMaterialExtendFieldTen;

    // ========== 关联表字段 ==========

    /**
     * 销售订单
     * 字段路径: material.xxx
     * 依赖saleOrderMaterial：当查询material字段时，自动包含saleOrderMaterial的JOIN
     */
    @Many2One(joinCondition = "material_list_id=material_list_id")
    @OrmField(type = FieldType.MANY2ONE, string = "生产工单用料清单基础", searchable = true, sortable = false)
    @SearchViewField
    private WorkOrderMaterialListQueryModel workOrderMaterialList;

    @Many2One(joinCondition = "material_code=code")
    @OrmField(type = FieldType.ONE2ONE, string = "物料", searchable = true, sortable = false)
    @SearchViewField
    private OrderMaterialCommonQueryModel material;

    @Many2One(joinCondition = "sku_id=sku_id")
    @OrmField(type = FieldType.MANY2ONE, string = "子项特征参数", searchable = true, sortable = false)
    private SkuQueryModel skuModel;

}
