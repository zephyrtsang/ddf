package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfscommon.constant.MaterialSortEnum;
import com.yelink.dfscommon.constant.MaterialStateEnum;
import com.yelink.dfscommon.constant.approve.config.SysApprovalStatusEnum;
import com.yelink.dfscommon.constant.dfs.MaterialLevelEnum;
import com.yelink.filter.orm.annotations.DynamicSelection;
import com.yelink.filter.orm.annotations.FieldConfigMapping;
import com.yelink.filter.orm.annotations.Many2One;
import com.yelink.filter.orm.annotations.NameSearch;
import com.yelink.filter.orm.annotations.OrmField;
import com.yelink.filter.orm.annotations.OrmTable;
import com.yelink.filter.orm.annotations.SearchViewField;
import com.yelink.filter.orm.annotations.Selection;
import com.yelink.filter.orm.metadata.FieldType;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 单据物料基础查询模型，定义可筛选的字段
 * 对应表：dfs_material
 *
 * @author cwp
 * @date 2025/8/1 14:00
 */
@OrmTable(name = "dfs_material", alias = "mat", modelName = QueryConstants.ModelNames.ORDER_MATERIAL)
@NameSearch(
        searchFields = {"code", "name", "standard", "drawing_number"},
        displayNameTemplate = "{code} <-> {name} <-> {standard} <-> {drawing_number}",
        enableCache = true,
        cacheExpiry = 600
)
@FieldConfigMapping(fullPathCode = "material.list")
public class OrderMaterialCommonQueryModel {

    // ========== 基础信息字段 ==========
    @OrmField(type = FieldType.INTEGER, column = "id", string = "物料ID", searchable = true, sortable = true, primaryKey = true)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private Integer id;

    @Selection(enumClass = MaterialStateEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "state", string = "状态", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private Integer state;

    @OrmField(type = FieldType.CHAR, column = "code", string = "物料编码", searchable = true, sortable = true)
    @SearchViewField
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private String code;

    @DynamicSelection(
            provider = "materialTypeProvider",
            parameters = {},
            enableCache = false,
            cacheExpiry = 600,
            cacheKeyPrefix = "materialType"
    )
    @OrmField(type = FieldType.DYNAMIC_SELECTION, column = "type_name", string = "物料类型名称", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private String typeName;
//
//    @OrmField(type = FieldType.CHAR, column = "type", string = "物料类型", searchable = true, sortable = true)
//    private String type;

    @OrmField(type = FieldType.CHAR, column = "name", string = "物料名称", searchable = true, sortable = true)
    @SearchViewField
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private String name;

    @Selection(enumClass = MaterialSortEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "sort", string = "物料分类", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "sortName", moduleCode = "materialBaseField")
    private String sort;

    @OrmField(type = FieldType.CHAR, column = "name_english", string = "物料英文名称", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private String nameEnglish;

    @OrmField(type = FieldType.CHAR, column = "standard", string = "物料规格", searchable = true, sortable = true)
    @SearchViewField
    @FieldConfigMapping(fieldCode = "standard", moduleCode = "materialBaseField")
    private String standard;

    @OrmField(type = FieldType.CHAR, column = "version", string = "版本", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private String version;

    // ========== 单位相关字段 ==========

    @OrmField(type = FieldType.CHAR, column = "comp", string = "单位", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private String comp;

    @OrmField(type = FieldType.BOOLEAN, column = "is_double_unit", string = "是否为双单位", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private Boolean isDoubleUnit;

    @OrmField(type = FieldType.CHAR, column = "unit", string = "计量单位", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private String unit;

    @OrmField(type = FieldType.FLOAT, column = "scale_factor", string = "换算系数", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private BigDecimal scaleFactor;

    @OrmField(type = FieldType.FLOAT, column = "unit_numerator", string = "计量系数分子", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private BigDecimal unitNumerator;

    @OrmField(type = FieldType.FLOAT, column = "unit_denominator", string = "计量系数分母", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private BigDecimal unitDenominator;

    // ========== 管理相关字段 ==========

    @OrmField(type = FieldType.BOOLEAN, column = "is_batch_mag", string = "按批次管理", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private Boolean isBatchMag;
//
//    @OrmField(type = FieldType.INTEGER, column = "delivery_rules", string = "出库规则", searchable = true, sortable = true)
//    private Integer deliveryRules;

    @OrmField(type = FieldType.BOOLEAN, column = "is_auxiliary_material", string = "是否辅料", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private Boolean isAuxiliaryMaterial;

    @Selection(enumClass = MaterialLevelEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "level", string = "物料等级", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private String level;

    @OrmField(type = FieldType.BOOLEAN, column = "is_support_code_manage", string = "按单品管理", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private Boolean isSupportCodeManage;

    @OrmField(type = FieldType.BOOLEAN, column = "is_support_serial", string = "是否启用序列号管理", searchable = true, sortable = true)
    private Boolean isSupportSerial;

    // ========== 生产相关字段 ==========

    @OrmField(type = FieldType.FLOAT, column = "lose_rate", string = "损耗率", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private BigDecimal loseRate;

    @OrmField(type = FieldType.CHAR, column = "drawing_number", string = "图号", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    @SearchViewField
    private String drawingNumber;

    @OrmField(type = FieldType.FLOAT, column = "material_price", string = "物料单价", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private BigDecimal materialPrice;

    @OrmField(type = FieldType.CHAR, column = "raw_material", string = "材质", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private String rawMaterial;
//
//    @Selection(options = {
//            @Selection.Option(value = "0", label = "无"),
//            @Selection.Option(value = "1", label = "有")
//    })
//    @OrmField(type = FieldType.SELECTION, column = "have_bom", string = "BOM", searchable = true, sortable = true)
//    @FieldConfigMapping(moduleCode = "materialBaseField")
//    private Boolean haveBom;
//
//    @Selection(options = {
//            @Selection.Option(value = "0", label = "无"),
//            @Selection.Option(value = "1", label = "有")
//    })
//    @OrmField(type = FieldType.SELECTION, column = "have_craft", string = "工艺", searchable = true, sortable = true)
//    @FieldConfigMapping(moduleCode = "materialBaseField")
//    private Boolean haveCraft;

    @OrmField(type = FieldType.FLOAT, column = "minimum_production_lot", string = "最小生产批量", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private BigDecimal minimumProductionLot;

    @OrmField(type = FieldType.CHAR, column = "factory_model", string = "工厂型号", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private String factoryModel;

    // ========== 审批相关字段 ==========

    @OrmField(type = FieldType.ONE2ONE, string = "指定审批人", searchable = true, sortable = false)
    @Many2One(joinCondition = "approver=user_name")
    private UserQueryModel approver;

    @OrmField(type = FieldType.ONE2ONE, string = "实际审批人", searchable = true, sortable = false)
    @Many2One(joinCondition = "actual_approver=user_name")
    private UserQueryModel actualApprover;

    @Selection(enumClass = SysApprovalStatusEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "approval_status", string = "审批状态", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private Integer approvalStatus;

    @OrmField(type = FieldType.TEXT, column = "approval_suggestion", string = "审批建议", searchable = true, sortable = false)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private String approvalSuggestion;

    @OrmField(type = FieldType.DATETIME, column = "approval_time", string = "审批时间", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private Date approvalTime;

    // ========== 包装相关字段 ==========
//
//    @OrmField(type = FieldType.CHAR, column = "package_scheme_code", string = "包装方案编码", searchable = true, sortable = true)
//    private String packageSchemeCode;
//
//    @OrmField(type = FieldType.BOOLEAN, column = "is_print", string = "是否已打印", searchable = true, sortable = true)
//    private Boolean isPrint;

    // ========== 质量相关字段 ==========
//
//    @OrmField(type = FieldType.CHAR, column = "quality_level", string = "质量等级", searchable = true, sortable = true)
//    private String qualityLevel;
//
//    @OrmField(type = FieldType.CHAR, column = "storage_conditions", string = "储藏条件", searchable = true, sortable = true)
//    private String storageConditions;
//
//    @OrmField(type = FieldType.BOOLEAN, column = "is_enable_shelf_life", string = "是否启用保质期", searchable = true, sortable = true)
//    private Boolean isEnableShelfLife;
//
//    @OrmField(type = FieldType.INTEGER, column = "shelf_life_time", string = "保质期", searchable = true, sortable = true)
//    private Integer shelfLifeTime;
//
//    @OrmField(type = FieldType.CHAR, column = "shelf_life_unit", string = "保质期单位", searchable = true, sortable = true)
//    private String shelfLifeUnit;

    // ========== 系统字段 ==========

    @OrmField(type = FieldType.ONE2ONE, column = "create_by", string = "创建人", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "createByNickname", moduleCode = "materialBaseField")
    @Many2One(joinCondition = "create_by=user_name")
    private UserQueryModel createBy;

    @OrmField(type = FieldType.ONE2ONE, column = "update_by", string = "更新人", searchable = true, sortable = true)
    @Many2One(joinCondition = "update_by=user_name")
    @FieldConfigMapping(fieldCode = "updateByName", moduleCode = "materialBaseField")
    private UserQueryModel updateBy;

    @OrmField(type = FieldType.DATETIME, column = "create_time", string = "创建时间", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private Date createTime;

    @OrmField(type = FieldType.DATETIME, column = "update_time", string = "更新时间", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private Date updateTime;

    @OrmField(type = FieldType.DATETIME, column = "release_time", string = "生效时间", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private Date releaseTime;

    @OrmField(type = FieldType.ONE2ONE, column = "editorName", string = "编制人", searchable = true, sortable = true)
    @Many2One(joinCondition = "editor=user_name")
    @FieldConfigMapping(fieldCode = "editorName")
    private UserQueryModel editor;

//    @OrmField(type = FieldType.CHAR, column = "editor_name", string = "编制人", searchable = true, sortable = true)
//    @FieldConfigMapping(moduleCode = "materialBaseField")
//    private String editorName;

    // ========== 其他字段 ==========
//
//    @OrmField(type = FieldType.TEXT, column = "file_url", string = "附件URL", searchable = true, sortable = false)
//    private String fileUrl;
//
//    @OrmField(type = FieldType.TEXT, column = "extend", string = "扩展字段", searchable = true, sortable = false)
//    private String extend;

    @OrmField(type = FieldType.TEXT, column = "remark", string = "备注", searchable = true, sortable = false)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private String remark;

    @OrmField(type = FieldType.BOOLEAN, string = "是否上传附件", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialBaseField")
    private Boolean uploadFile;
//
//    @OrmField(type = FieldType.CHAR, column = "sku_name", string = "特征参数", searchable = true, sortable = true)
//    private String skuName;

    // ========== 自定义扩展字段 ==========

    @OrmField(type = FieldType.CHAR, column = "custom_field_one", string = "扩展字段1", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialExtendField")
    @SearchViewField
    private String customFieldOne;

    @OrmField(type = FieldType.CHAR, column = "custom_field_two", string = "扩展字段2", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialExtendField")
    @SearchViewField
    private String customFieldTwo;

    @OrmField(type = FieldType.CHAR, column = "custom_field_three", string = "扩展字段3", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialExtendField")
    @SearchViewField
    private String customFieldThree;

    @OrmField(type = FieldType.CHAR, column = "custom_field_four", string = "扩展字段4", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialExtendField")
    @SearchViewField
    private String customFieldFour;

    @OrmField(type = FieldType.CHAR, column = "custom_field_five", string = "扩展字段5", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialExtendField")
    @SearchViewField
    private String customFieldFive;

    @OrmField(type = FieldType.CHAR, column = "custom_field_six", string = "扩展字段6", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialExtendField")
    @SearchViewField
    private String customFieldSix;

    @OrmField(type = FieldType.CHAR, column = "custom_field_seven", string = "扩展字段7", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialExtendField")
    @SearchViewField
    private String customFieldSeven;

    @OrmField(type = FieldType.CHAR, column = "custom_field_eight", string = "扩展字段8", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialExtendField")
    @SearchViewField
    private String customFieldEight;

    @OrmField(type = FieldType.CHAR, column = "custom_field_nine", string = "扩展字段9", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialExtendField")
    @SearchViewField
    private String customFieldNine;

    @OrmField(type = FieldType.CHAR, column = "custom_field_ten", string = "扩展字段10", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialExtendField")
    @SearchViewField
    private String customFieldTen;

    @OrmField(type = FieldType.CHAR, column = "custom_field_eleven", string = "扩展字段11", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "materialExtendField")
    @SearchViewField
    private String customFieldEleven;
}
