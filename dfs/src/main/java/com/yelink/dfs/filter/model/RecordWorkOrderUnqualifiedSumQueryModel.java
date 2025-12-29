package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.code.MaintainTypeEnum;
import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.filter.orm.annotations.DynamicSelection;
import com.yelink.filter.orm.annotations.FieldConfigMapping;
import com.yelink.filter.orm.annotations.FieldPathOverride;
import com.yelink.filter.orm.annotations.FieldPathOverrides;
import com.yelink.filter.orm.annotations.Many2Many;
import com.yelink.filter.orm.annotations.Many2One;
import com.yelink.filter.orm.annotations.NameSearch;
import com.yelink.filter.orm.annotations.One2One;
import com.yelink.filter.orm.annotations.OrmField;
import com.yelink.filter.orm.annotations.OrmTable;
import com.yelink.filter.orm.annotations.SearchViewField;
import com.yelink.filter.orm.annotations.Selection;
import com.yelink.filter.orm.metadata.FieldType;
import com.yelink.filter.orm.metadata.SelectionOption;

import java.util.Date;
import java.util.List;

/**
 * 工单不良总览表查询模型类
 */
@FieldPathOverrides({
        @FieldPathOverride(
                fieldCode = "materialName",
                fieldPath = "material.name",
                moduleCode = "baseField"
        ),
        @FieldPathOverride(
                fieldCode = "materialStandard",
                fieldPath = "material.standard",
                moduleCode = "baseField"
        ),
        @FieldPathOverride(
                fieldCode = "stateName",
                fieldPath = "state",
                moduleCode = "baseField"
        )
})
@OrmTable(name = "dfs_record_work_order_unqualified_sum", alias = "drwous", modelName = QueryConstants.ModelNames.DEFECT_RECORD_SUM)
@NameSearch(
        searchFields = {"work_order_number", "serial_number"},
        displayNameTemplate = "{work_order_number} <-> {serial_number}",
        enableCache = true,
        cacheExpiry = 600
)
@FieldConfigMapping(fullPathCode = "defectRecord.list.sum")
public class RecordWorkOrderUnqualifiedSumQueryModel {

    /**
     * 主键id
     */
    @OrmField(type = FieldType.INTEGER, column = "id", string = "主键ID", searchable = true, sortable = true, primaryKey = true)
    private Integer id;

    /**
     * 记录号
     */
    @OrmField(type = FieldType.CHAR, column = "serial_number", string = "记录号", searchable = true, sortable = true)
    private String serialNumber;

    /**
     * 不良追溯码
     */
    @OrmField(type = FieldType.CHAR, column = "sequence_id", string = "不良追溯码", searchable = true, sortable = true)
    @SearchViewField
    private String sequenceId;

    /**
     * 工单号
     */
    @OrmField(type = FieldType.CHAR, column = "work_order_number", string = "工单号", searchable = true, sortable = true)
    @SearchViewField
    private String workOrderNumber;

    /**
     * 工单名称
     */
    @OrmField(type = FieldType.CHAR, column = "work_order_name", string = "工单名称", searchable = true, sortable = true)
    private String workOrderName;

    /**
     * 物料编码
     */
    @OrmField(type = FieldType.CHAR, column = "material_code", string = "物料编码", searchable = true, sortable = true)
    @SearchViewField
    private String materialCode;

    /**
     * 不良总数
     */
    @OrmField(type = FieldType.FLOAT, column = "unqualified", string = "不良总数", searchable = true, sortable = true)
    private Double unqualified;

    /**
     * 维修总数
     */
    @OrmField(type = FieldType.FLOAT, column = "maintain_count", string = "维修总数", searchable = true, sortable = true)
    private Double maintainCount;

    /**
     * 维修成功数
     */
    @OrmField(type = FieldType.FLOAT, column = "maintain_success_count", string = "维修成功数", searchable = true, sortable = true)
    private Double maintainSuccessCount;

    /**
     * 维修报废数
     */
    @OrmField(type = FieldType.FLOAT, column = "maintain_fail_count", string = "维修报废数", searchable = true, sortable = true)
    private Double maintainFailCount;

    /**
     * 维修处理结果名称
     */
    @Selection(enumClass = MaintainTypeEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "state", string = "处理结果", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "stateName")
    private Integer state;

    /**
     * 工作中心id
     */
    @OrmField(type = FieldType.FLOAT, column = "work_center_id", string = "工作中心id", searchable = true, sortable = true)
    private Integer workCenterId;

    @OrmField(type = FieldType.ONE2ONE, string = "工作中心", searchable = true, sortable = false)
    @Many2One(joinCondition = "work_center_id=id")
    @FieldConfigMapping(fieldCode = "workCenterName")
    @SearchViewField
    private WorkCenterQueryModel workCenter;

    /**
     * 工作中心类型
     */
    @Selection(enumClass = WorkCenterTypeEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "work_center_type", string = "工作中心类型", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "workCenterTypeName")
    private String workCenterType;

    /**
     * 生产基本单元id
     */
    @OrmField(type = FieldType.INTEGER, column = "production_basic_unit_id", string = "生产基本单元ID", searchable = true, sortable = true)
    private Integer productionBasicUnitId;

    /**
     * 生产基本单元编码
     */
    @OrmField(type = FieldType.CHAR, column = "production_basic_unit_code", string = "生产基本单元编码", searchable = true, sortable = true)
    private String productionBasicUnitCode;

    @DynamicSelection(
            provider = "investProductBasicUnitsProvider",
            parameters = {},
            enableCache = false,
            cacheExpiry = 600,
            cacheKeyPrefix = "productionBasicUnitName"
    )
    @OrmField(type = FieldType.DYNAMIC_SELECTION, string = "生产基本单元", searchable = true, sortable = false)
    private List<SelectionOption> productionBasicUnitName;

    /**
     * 上报工艺工序ID
     */
    @OrmField(type = FieldType.INTEGER, column = "craft_procedure_id", string = "上报工艺工序ID", searchable = true, sortable = true)
    private Integer craftProcedureId;

    @OrmField(type = FieldType.MANY2MANY, string = "上报工序", searchable = true, sortable = false)
    @SearchViewField
    @Many2Many(middleTable = "dfs_craft_procedure",
            leftJoinCondition = "craft_procedure_id=id",
            rightJoinCondition = "procedure_id=procedure_id")
    @FieldConfigMapping(fieldCode = "craftProcedureName")
    private ProcedureDefQueryModel procedureDef;

    /**
     * 工位号
     */
    @OrmField(type = FieldType.CHAR, column = "fcode", string = "工位号", searchable = true, sortable = true)
    private String fcode;

    /**
     * 上报位置
     */
    @OrmField(type = FieldType.ONE2ONE, string = "上报位置", searchable = true, sortable = false)
    @One2One(joinCondition = "fcode=fcode")
    @FieldConfigMapping(fieldCode = "fname")
    private FacilitiesQueryModel facilitiesModel;

    /**
     * 操作员
     */
    @OrmField(type = FieldType.ONE2ONE, column = "create_by", string = "操作员", searchable = true, sortable = false)
    @One2One(joinCondition = "create_by=user_name")
    @FieldConfigMapping(fieldCode = "createByName")
    private UserQueryModel createBy;

    /**
     * 上报时间
     */
    @OrmField(type = FieldType.DATETIME, column = "create_date", string = "上报时间", searchable = true, sortable = true)
    private Date createDate;

    /**
     * 记录日期
     */
    @OrmField(type = FieldType.DATE, column = "record_date", string = "记录日期", searchable = true, sortable = true)
    private Date recordDate;

    /**
     * 扫码记录id
     */
    @OrmField(type = FieldType.INTEGER, column = "code_record_id", string = "扫码记录ID", searchable = true, sortable = true)
    private Integer codeRecordId;

    /**
     * 扩展字段1
     */
    @OrmField(type = FieldType.CHAR, column = "extend_field_one", string = "扩展字段1", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseExtendField")
    private String extendFieldOne;

    /**
     * 扩展字段2
     */
    @OrmField(type = FieldType.CHAR, column = "extend_field_two", string = "扩展字段2", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseExtendField")
    private String extendFieldTwo;

    /**
     * 扩展字段3
     */
    @OrmField(type = FieldType.CHAR, column = "extend_field_three", string = "扩展字段3", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseExtendField")
    private String extendFieldThree;

    /**
     * 扩展字段4
     */
    @OrmField(type = FieldType.CHAR, column = "extend_field_four", string = "扩展字段4", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseExtendField")
    private String extendFieldFour;

    /**
     * 扩展字段5
     */
    @OrmField(type = FieldType.CHAR, column = "extend_field_five", string = "扩展字段5", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "baseExtendField")
    private String extendFieldFive;

    /**
     * 物料对象
     * 字段路径: material.xxx
     */
    @Many2One(joinCondition = "material_code=code")
    @OrmField(type = FieldType.MANY2ONE, string = "物料", searchable = true, sortable = false)
    @SearchViewField
    private OrderMaterialCommonQueryModel material;

    /**
     * 工单
     */
    @OrmField(type = FieldType.MANY2ONE, string = "工单", searchable = true, sortable = false)
    @Many2One(joinCondition = "work_order_number=work_order_number")
    @SearchViewField
    private WorkOrderQueryModel workOrder;
}
