package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.orm.annotations.NameSearch;
import com.yelink.filter.orm.annotations.OrmField;
import com.yelink.filter.orm.annotations.OrmTable;
import com.yelink.filter.orm.annotations.SearchViewField;
import com.yelink.filter.orm.metadata.FieldType;

/**
 * 工艺质检方案关联查询模型，定义可筛选的字段
 *
 * @author shenzm
 * @date 2022-09-20
 */
@OrmTable(name = "dfs_procedure_defect_scheme", alias = "dpds", modelName = QueryConstants.ModelNames.PROCEDURE_DEFECT_SCHEME)
@NameSearch(
        searchFields = {"scheme_name"},
        recName = "scheme_name",
        displayNameTemplate = "[{id}] {scheme_name}",
        enableCache = true,
        cacheExpiry = 600
)
public class ProcedureDefectSchemeQueryModel {

    @OrmField(type = FieldType.INTEGER, column = "id", string = "主键", searchable = false, sortable = true, primaryKey = true)
    private Integer id;

    @OrmField(type = FieldType.INTEGER, column = "craft_id", string = "关联的工艺id", searchable = true, sortable = true)
    private Integer craftId;

    @OrmField(type = FieldType.INTEGER, column = "procedure_id", string = "工艺工序关联表的主键id", searchable = true, sortable = true)
    private Integer procedureId;

    @OrmField(type = FieldType.INTEGER, column = "scheme_id", string = "关联质检表ID", searchable = true, sortable = true)
    private Integer schemeId;

    @OrmField(type = FieldType.CHAR, column = "scheme_name", string = "质检方案名称", searchable = true, sortable = true)
    @SearchViewField
    private String schemeName;

}
