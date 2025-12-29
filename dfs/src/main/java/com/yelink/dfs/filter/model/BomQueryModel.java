package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.constant.product.BomStateEnum;
import com.yelink.dfs.constant.product.ProductionStateEnum;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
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
 * BOM查询模型，定义可筛选的字段
 * 这个模型用于：
 * 1. 前端通过 /fields/bom 接口获取字段定义
 * 2. 后端解析前端传递的查询条件并生成SQL
 *
 * @author xuxinyu
 * @date 2025/9/30
 */


@FieldPathOverrides({
        @FieldPathOverride(
                fieldCode = "auxiliaryAttr",
                fieldPath = "skuModel.skuName",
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
@OrmTable(name = "dfs_bom", alias = "bom", modelName = QueryConstants.ModelNames.BOM)
@FieldConfigMapping(fullPathCode = "bom.list")
@NameSearch(
        searchFields = {"bom_num", "bom_name", "code"},
        displayNameTemplate = "[{bom_num}] {bom_name} <-> {code}",
        enableCache = true,
        cacheExpiry = 600
)
public class BomQueryModel {

    // ========== 主表字段 ==========

    @OrmField(type = FieldType.INTEGER, column = "id", string = "BOM ID", searchable = true, sortable = true, primaryKey = true)
    private Integer id;

    @OrmField(type = FieldType.CHAR, column = "bom_num", string = "BOM编号", searchable = true, sortable = true)
    @SearchViewField
    private String bomNum;

    @OrmField(type = FieldType.CHAR, column = "bom_name", string = "BOM名称", searchable = true, sortable = true)
    @SearchViewField
    private String bomName;

    @Selection(enumClass = BomStateEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "state", string = "BOM状态", searchable = true, sortable = true)
    @SearchViewField
    @FieldConfigMapping(fieldCode = "stateName", moduleCode = "baseField")
    private Integer state;

    @OrmField(type = FieldType.CHAR, column = "code", string = "物料编码", searchable = true, sortable = true)
    @SearchViewField
    @FieldConfigMapping(fieldCode = "materialCode", moduleCode = "baseMaterialField")
    private String code;

    @OrmField(type = FieldType.CHAR, column = "erp_document_code", string = "ERP关联单据编号", searchable = true, sortable = true)
    private String erpDocumentCode;

    @OrmField(type = FieldType.TEXT, column = "bom_describe", string = "BOM描述", searchable = true, sortable = false)
    private String bomDescribe;

    @OrmField(type = FieldType.CHAR, column = "version", string = "BOM版本", searchable = true, sortable = true)
    @SearchViewField
    @FieldConfigMapping(fieldCode = "version", moduleCode = "baseField")
    private String version;

    // ========== 物料关联字段 ==========

    @Many2One(joinCondition = "code=code")
    @OrmField(type = FieldType.ONE2ONE, string = "物料信息", searchable = true, sortable = false)
    @SearchViewField
    private MaterialQueryModel material;

    // ========== 工艺相关字段 ==========

    @OrmField(type = FieldType.CHAR, column = "craft_code", string = "工艺编码", searchable = true, sortable = true)
    private String craftCode;

    @OrmField(type = FieldType.CHAR, column = "craft_version", string = "工艺版本", searchable = true, sortable = true)
    private String craftVersion;

//    @OrmField(type = FieldType.ONE2ONE, string = "工艺信息", searchable = true, sortable = false)
//    @Many2One(joinCondition = "craft_code=craft_code")
//    private CraftQueryModel craft;

    // ========== 特征参数相关字段 ==========

//    @OrmField(type = FieldType.INTEGER, column = "sku_id", string = "特征参数ID", searchable = true, sortable = true)
//    private Integer skuId;

    @Many2One(joinCondition = "sku_id=sku_id")
    @OrmField(type = FieldType.MANY2ONE, string = "特征参数", searchable = true, sortable = false)
    @FieldConfigMapping(fieldCode = "auxiliaryAttr", moduleCode = "baseField")
    private SkuQueryModel skuModel;

    // ========== 模板相关字段 ==========

    @OrmField(type = FieldType.INTEGER, column = "parent_template_id", string = "父模板ID", searchable = true, sortable = true)
    private Integer parentTemplateId;

    @OrmField(type = FieldType.BOOLEAN, column = "is_template", string = "是否模板", searchable = true, sortable = true)
    private Boolean isTemplate;

    // ========== 审批相关字段 ==========

    @Selection(enumClass = ApprovalStatusEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "approval_status", string = "审批状态", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "approvalStatusName", moduleCode = "baseField")
    private Integer approvalStatus;

    @OrmField(type = FieldType.TEXT, column = "approval_suggestion", string = "审批建议", searchable = true, sortable = false)
    private String approvalSuggestion;

    @OrmField(type = FieldType.DATETIME, column = "approval_time", string = "审批时间", searchable = true, sortable = true)
    private Date approvalTime;

    @OrmField(type = FieldType.ONE2ONE, string = "指定审批人", searchable = true, sortable = false)
    @Many2One(joinCondition = "approver=user_name")
    @FieldConfigMapping(fieldCode = "approverName", moduleCode = "baseField")
    private UserQueryModel approver;

    @OrmField(type = FieldType.ONE2ONE, string = "实际审批人", searchable = true, sortable = false)
    @Many2One(joinCondition = "actual_approver=user_name")
    @FieldConfigMapping(fieldCode = "actualApproverName", moduleCode = "baseField")
    private UserQueryModel actualApprover;

    // ========== 编制人员相关字段 ==========

//    @OrmField(type = FieldType.CHAR, column = "editor", string = "编制人账号", searchable = true, sortable = true)
//    private String editor;
//
//    @OrmField(type = FieldType.CHAR, column = "editor_name", string = "编制人姓名", searchable = true, sortable = true)
//    private String editorName;

    @OrmField(type = FieldType.ONE2ONE, column = "editor", string = "编制人", searchable = true, sortable = false)
    @Many2One(joinCondition = "editor=user_name")
    @FieldConfigMapping(fieldCode = "editorName", moduleCode = "baseField")
    private UserQueryModel editor;

    // ========== 生产状态相关字段 ==========

    @DynamicSelection(
            provider = "productionStateProvider",
            parameters = {
                    "categoryCode=bom"
            },
            enableCache = true,
            cacheExpiry = 600,
            cacheKeyPrefix = "bomProductionState"
    )
    @Selection(enumClass = ProductionStateEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "production_state", string = "生产状态", searchable = true, sortable = true)
    @SearchViewField
    @FieldConfigMapping(fieldCode = "productionStateName", moduleCode = "baseField")
    private String productionState;

    // ========== 时间相关字段 ==========

    @OrmField(type = FieldType.DATETIME, column = "create_time", string = "创建时间", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "createTime", moduleCode = "baseField")
    private Date createTime;

    @OrmField(type = FieldType.DATETIME, column = "update_time", string = "更新时间", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "updateTime", moduleCode = "baseField")
    private Date updateTime;

    @OrmField(type = FieldType.DATETIME, column = "release_time", string = "生效时间", searchable = true, sortable = true)
    private Date releaseTime;

    @OrmField(type = FieldType.DATETIME, column = "import_time", string = "导入时间", searchable = true, sortable = true)
    private Date importTime;

    // ========== 操作人员相关字段 ==========

    @OrmField(type = FieldType.ONE2ONE, column = "create_by", string = "创建人", searchable = true, sortable = false)
    @Many2One(joinCondition = "create_by=user_name")
    @FieldConfigMapping(fieldCode = "createByNickname", moduleCode = "baseField")
    private UserQueryModel createBy;

    @OrmField(type = FieldType.ONE2ONE, column = "update_by", string = "更新人", searchable = true, sortable = false)
    @Many2One(joinCondition = "update_by=user_name")
    @FieldConfigMapping(fieldCode = "updateByNickname", moduleCode = "baseField")
    private UserQueryModel updateBy;

    // ========== 版本控制相关字段 ==========

    @OrmField(type = FieldType.INTEGER, column = "origin_id", string = "原始BOM ID", searchable = true, sortable = true)
    private Integer originId;

    @OrmField(type = FieldType.CHAR, column = "origin_num", string = "原始BOM编号", searchable = true, sortable = true)
    private String originNum;

    @OrmField(type = FieldType.BOOLEAN, column = "is_stop_using", string = "是否停用", searchable = true, sortable = true)
    private Boolean stopUsing;

    // ========== 扩展字段 ==========

    @OrmField(type = FieldType.CHAR, column = "bom_extend_one", string = "扩展字段1", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "bomExtendOne")
    @SearchViewField
    private String bomExtendOne;

    @OrmField(type = FieldType.CHAR, column = "bom_extend_two", string = "扩展字段2", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "bomExtendTwo")
    @SearchViewField
    private String bomExtendTwo;

    @OrmField(type = FieldType.CHAR, column = "bom_extend_three", string = "扩展字段3", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "bomExtendThree")
    @SearchViewField
    private String bomExtendThree;

    @OrmField(type = FieldType.CHAR, column = "bom_extend_four", string = "扩展字段4", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "bomExtendFour")
    @SearchViewField
    private String bomExtendFour;

    @OrmField(type = FieldType.CHAR, column = "bom_extend_five", string = "扩展字段5", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "bomExtendFive")
    @SearchViewField
    private String bomExtendFive;

    @OrmField(type = FieldType.CHAR, column = "bom_extend_six", string = "扩展字段6", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "bomExtendSix")
    @SearchViewField
    private String bomExtendSix;

    @OrmField(type = FieldType.CHAR, column = "bom_extend_seven", string = "扩展字段7", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "bomExtendSeven")
    @SearchViewField
    private String bomExtendSeven;

    @OrmField(type = FieldType.CHAR, column = "bom_extend_eight", string = "扩展字段8", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "bomExtendEight")
    @SearchViewField
    private String bomExtendEight;

    @OrmField(type = FieldType.CHAR, column = "bom_extend_nine", string = "扩展字段9", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "bomExtendNine")
    @SearchViewField
    private String bomExtendNine;

    @OrmField(type = FieldType.CHAR, column = "bom_extend_ten", string = "扩展字段10", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "bomExtendTen")
    @SearchViewField
    private String bomExtendTen;

}
