package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.orm.annotations.DynamicSelection;
import com.yelink.filter.orm.annotations.NameSearch;
import com.yelink.filter.orm.annotations.OrmField;
import com.yelink.filter.orm.annotations.OrmTable;
import com.yelink.filter.orm.annotations.SearchViewField;
import com.yelink.filter.orm.metadata.FieldType;

/**
 * 工序检验记录查询模型，对应工序检验记录表。
 * 用于字段定义与动态筛选。
 */
@OrmTable(name = "dfs_procedure_inspect_record_inspection", alias = "piri", modelName = QueryConstants.ModelNames.PROCEDURE_INSPECT_RECORD_INSPECTION)
@NameSearch(
        searchFields = {"inspection_code", "inspection_name"},
        recName = "inspection_code",
        displayNameTemplate = "[{inspection_code}] {inspection_name}",
        enableCache = true,
        cacheExpiry = 600
)
public class ProcedureInspectRecordInspectionQueryModel {

    // ========== 主表字段 ==========

    @OrmField(type = FieldType.INTEGER, column = "id", string = "主键", searchable = false, sortable = true, primaryKey = true)
    private Integer id;

    @OrmField(type = FieldType.INTEGER, column = "record_id", string = "记录id", searchable = true, sortable = true)
    private Integer recordId;

    @DynamicSelection(
            provider = "procedureInspectionProvider",
            parameters = {
            },
            enableCache = true,
            cacheExpiry = 600,
            cacheKeyPrefix = "procedureInspection"
    )
    @OrmField(type = FieldType.DYNAMIC_SELECTION, column = "inspection_code", string = "工序检验项", searchable = true, sortable = true)
    @SearchViewField
    private String inspectionCode;

    @OrmField(type = FieldType.CHAR, column = "inspection_name", string = "检验项目名称", searchable = true, sortable = true)
    @SearchViewField
    private String inspectionName;

    @DynamicSelection(
            provider = "dictProvider",
            parameters = {
                    "type=procedureInspectionGroup"
            },
            enableCache = true,
            cacheExpiry = 600,
            cacheKeyPrefix = "procedureInspectionGroup"
    )
    @OrmField(type = FieldType.DYNAMIC_SELECTION, column = "group_code", string = "检验项目组", searchable = true, sortable = true)
    private String groupCode;

}
