package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.orm.annotations.DynamicSelection;
import com.yelink.filter.orm.annotations.Many2Many;
import com.yelink.filter.orm.annotations.Many2One;
import com.yelink.filter.orm.annotations.NameSearch;
import com.yelink.filter.orm.annotations.One2One;
import com.yelink.filter.orm.annotations.OrmField;
import com.yelink.filter.orm.annotations.OrmTable;
import com.yelink.filter.orm.annotations.SearchViewField;
import com.yelink.filter.orm.metadata.FieldType;

import java.util.Date;

/**
 * 工序检验记录查询模型，对应工序检验记录表。
 * 用于字段定义与动态筛选。
 */
@OrmTable(name = "dfs_procedure_inspect_record", alias = "pir", modelName = QueryConstants.ModelNames.PROCEDURE_INSPECT_RECORD)
@NameSearch(
        searchFields = {"work_order_number","inspect_code"},
        displayNameTemplate = "{work_order_number} <-> {inspect_code}",
        enableCache = true,
        cacheExpiry = 600
)
public class ProcedureInspectRecordQueryModel {

    // ========== 主表字段 ==========

    @OrmField(type = FieldType.INTEGER, column = "id", string = "主键", searchable = false, sortable = true, primaryKey = true)
    private Integer id;

    @OrmField(type = FieldType.CHAR, column = "record_code", string = "记录号", searchable = true, sortable = true)
    private String recordCode;

    @OrmField(type = FieldType.CHAR, column = "flow_code", string = "流水号", searchable = true, sortable = true)
    @SearchViewField
    private String flowCode;

    @OrmField(type = FieldType.CHAR, column = "work_order_number", string = "生产工单号", searchable = true, sortable = true)
    @SearchViewField
    private String workOrderNumber;

    @OrmField(type = FieldType.INTEGER, column = "craft_procedure_id", string = "工艺工序id", searchable = false, sortable = true)
    private Integer craftProcedureId;

    @OrmField(type = FieldType.MANY2MANY, string = "工序", searchable = true, sortable = false)
    @SearchViewField
    @Many2Many(middleTable = "dfs_craft_procedure",
            leftJoinCondition = "craft_procedure_id=id",
            rightJoinCondition = "procedure_id=procedure_id")
    private ProcedureDefQueryModel procedureDef;

    @DynamicSelection(
            provider = "procedureInspectionProvider",
            parameters = {
            },
            enableCache = true,
            cacheExpiry = 600,
            cacheKeyPrefix = "procedureInspection"
    )
    @OrmField(type = FieldType.DYNAMIC_SELECTION, column = "inspect_code", string = "工序检验项", searchable = true, sortable = true)
    private String inspectCode;

    @OrmField(type = FieldType.CHAR, column = "inspect_value", string = "检验项实际值", searchable = true, sortable = true)
    private String inspectValue;

    @OrmField(type = FieldType.INTEGER, column = "sample_number", string = "样次号", searchable = true, sortable = true)
    private Integer sampleNumber;

    @OrmField(type = FieldType.CHAR, column = "material_code", string = "物料编码", searchable = true, sortable = true)
    @SearchViewField
    private String materialCode;

    @OrmField(type = FieldType.ONE2ONE, column = "reporter", string = "上报人", searchable = true, sortable = false)
    @One2One(joinCondition = "reporter=user_name")
    private UserQueryModel reporter;

    @OrmField(type = FieldType.DATETIME, column = "report_time", string = "上报时间", searchable = true, sortable = true)
    private Date reportTime;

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

    /**
     * 记录检验项
     */
    @OrmField(type = FieldType.ONE2ONE, string = "记录检验项", searchable = true, sortable = false)
    @Many2One(joinCondition = "id=record_id")
    @SearchViewField
    private ProcedureInspectRecordInspectionQueryModel recordInspection;
}
