package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.orm.annotations.*;
import com.yelink.filter.orm.metadata.FieldType;
import com.yelink.filter.orm.metadata.SelectionOption;

import java.util.Date;
import java.util.List;

/**
 * CodeReport 查询模型类
 * @author lingma
 */
@FieldPathOverrides({
        @FieldPathOverride(
                fieldCode = "workCenterName",
                fieldPath = "workOrderModel.workCenter",
                moduleCode = "baseField"
        ),
        @FieldPathOverride(
                fieldCode = "workCenterTypeName",
                fieldPath = "workOrderModel.workCenter.type",
                moduleCode = "baseField"
        ),
        @FieldPathOverride(
                fieldCode = "materialCode",
                fieldPath = "workOrderModel.materialCode",
                moduleCode = "baseField"
        ),
        @FieldPathOverride(
                fieldCode = "materialName",
                fieldPath = "workOrderModel.material.name",
                moduleCode = "baseField"
        ),
        @FieldPathOverride(
                fieldCode = "stateName",
                fieldPath = "workOrderModel.state",
                moduleCode = "baseField"
        ),
        @FieldPathOverride(
                fieldCode = "productOrderNumber",
                fieldPath = "workOrderModel.productOrderNumber",
                moduleCode = "baseField"
        ),
})
@OrmTable(name = "dfs_code_report", alias = "cr", modelName = QueryConstants.ModelNames.CODE_REPORT)
@NameSearch(
        searchFields = {"productFlowCode", "relationNumber"},
        displayNameTemplate = "{productFlowCode} <-> {relationNumber}",
        enableCache = true,
        cacheExpiry = 600
)
@FieldConfigMapping(fullPathCode = "codeReport.list")
public class CodeReportQueryModel {

    /**
     * id
     */
    @OrmField(type = FieldType.INTEGER, column = "id", string = "ID", searchable = true, sortable = true, primaryKey = true)
    private Integer id;

    /**
     * 生产流水码
     */
    @OrmField(type = FieldType.CHAR, column = "product_flow_code", string = "单品码", searchable = true, sortable = true)
    @SearchViewField
    private String productFlowCode;

    /**
     * 关联单号
     */
    @OrmField(type = FieldType.CHAR, column = "relation_number", string = "关联单号", searchable = true, sortable = true)
    @SearchViewField
    @FieldConfigMapping(fieldCode = "workOrderNumber")
    private String relationNumber;

    /**
     * 工单
     */
    @OrmField(type = FieldType.MANY2ONE, string = "工单", searchable = true, sortable = false)
    @Many2One(joinCondition = "relation_number=work_order_number")
    @SearchViewField
    private WorkOrderQueryModel workOrderModel;

    /**
     * 是否参与报工
     */
    @Selection(options = {
        @Selection.Option(value = "1", label = "是"),
        @Selection.Option(value = "0", label = "否")
    })
    @OrmField(type = FieldType.SELECTION, column = "is_report", string = "是否参与报工", searchable = true, sortable = true)
    private Boolean isReport;

    @OrmField(type = FieldType.ONE2ONE, column = "report_by", string = "上报人", searchable = true, sortable = false)
    @Many2One(joinCondition = "report_by=user_name")
    @FieldConfigMapping(fieldCode = "reportByName")
    private UserQueryModel reportBy;

    /**
     * 制造单元id
     */
    @OrmField(type = FieldType.INTEGER, column = "line_id", string = "制造单元ID", searchable = true, sortable = true)
    private Integer lineId;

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
     * 报工时间
     */
    @OrmField(type = FieldType.DATETIME, column = "report_time", string = "报工时间", searchable = true, sortable = true)
    private Date reportTime;

    /**
     * 是否计入投入
     */
    @Selection(options = {
        @Selection.Option(value = "1", label = "是"),
        @Selection.Option(value = "0", label = "否")
    })
    @OrmField(type = FieldType.SELECTION, column = "is_input", string = "是否计入投入", searchable = true, sortable = true)
    private Boolean isInput;

    /**
     * 投入时间
     */
    @OrmField(type = FieldType.DATETIME, column = "input_time", string = "投入时间", searchable = true, sortable = true)
    private Date inputTime;

    /**
     * 是否参与不良
     */
    @Selection(options = {
        @Selection.Option(value = "1", label = "是"),
        @Selection.Option(value = "0", label = "否")
    })
    @OrmField(type = FieldType.SELECTION, column = "is_unqualified", string = "是否参与不良", searchable = true, sortable = true)
    private Boolean isUnqualified;

    @OrmField(type = FieldType.ONE2ONE, column = "unqualified_by", string = "不良上报人", searchable = true, sortable = false)
    @Many2One(joinCondition = "unqualified_by=user_name")
    @FieldConfigMapping(fieldCode = "unqualifiedByName")
    private UserQueryModel unqualifiedBy;

    /**
     * 不良上报时间
     */
    @OrmField(type = FieldType.DATETIME, column = "unqualified_time", string = "不良上报时间", searchable = true, sortable = true)
    private Date unqualifiedTime;

    /**
     * 是否首次不良
     */
    @Selection(options = {
        @Selection.Option(value = "1", label = "是"),
        @Selection.Option(value = "0", label = "否")
    })
    @OrmField(type = FieldType.SELECTION, column = "is_first_unqualified", string = "是否首次不良", searchable = true, sortable = true)
    private Boolean isFirstUnqualified;

    /**
     * 首次不良时间
     */
    @OrmField(type = FieldType.DATETIME, column = "first_unqualified_time", string = "首次不良时间", searchable = true, sortable = true)
    private Date firstUnqualifiedTime;

    /**
     * 版本号
     */
    @OrmField(type = FieldType.INTEGER, column = "version", string = "版本号", searchable = true, sortable = true)
    private Integer version;

    /**
     * 创建时间
     */
    @OrmField(type = FieldType.DATETIME, column = "create_time", string = "创建时间", searchable = true, sortable = true)
    @SearchViewField
    private Date createTime;

    /**
     * 工位id
     */
    @OrmField(type = FieldType.INTEGER, column = "report_fac_id", string = "工位ID", searchable = true, sortable = true)
    private Integer reportFacId;

    @OrmField(type = FieldType.ONE2ONE, string = "上报工位", searchable = true, sortable = false)
    @Many2One(joinCondition = "report_fac_id=fid")
    @FieldConfigMapping(fieldCode = "fname")
    private FacilitiesQueryModel facilitiesModel;

    /**
     * 工艺工序id
     */
    @OrmField(type = FieldType.INTEGER, column = "report_produre_id", string = "工艺工序ID", searchable = true, sortable = true)
    private Integer reportProdureId;

    @OrmField(type = FieldType.MANY2MANY, string = "上报工序", searchable = true, sortable = false)
    @SearchViewField
    @Many2Many(middleTable = "dfs_craft_procedure",
            leftJoinCondition = "report_produre_id=id",
            rightJoinCondition = "procedure_id=procedure_id")
    @FieldConfigMapping(fieldCode = "craftProcedureName")
    private ProcedureDefQueryModel procedureDef;
}
