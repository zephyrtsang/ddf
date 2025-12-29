package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.orm.annotations.FieldConfigMapping;
import com.yelink.filter.orm.annotations.NameSearch;
import com.yelink.filter.orm.annotations.OrmField;
import com.yelink.filter.orm.annotations.OrmTable;
import com.yelink.filter.orm.annotations.SearchViewField;
import com.yelink.filter.orm.metadata.FieldType;

/**
 * 班组查询模型，定义可筛选的字段
 *
 * @author cwp
 * @date 2025/8/20 11:03
 */
@OrmTable(name = "dfs_procedure", alias = "procedureDef", modelName = QueryConstants.ModelNames.PROCEDURE_ALIAS)
@FieldConfigMapping(fullPathCode = "procedureDef.list")
@NameSearch(
        searchFields = {"alias"},
        recName = "alias",
        displayNameTemplate = "[{procedure_code}] {name} 别名: {alias}",
        enableCache = true,
        cacheExpiry = 600
)
public class ProcedureAliasQueryModel {

    @OrmField(type = FieldType.INTEGER, column = "procedure_id", string = "主键", searchable = false, sortable = true, primaryKey = true)
    private Integer procedureId;
    
    @OrmField(type = FieldType.CHAR, column = "procedure_code", string = "工序编号", searchable = true, sortable = true)
    @SearchViewField
    private String procedureCode;

    @OrmField(type = FieldType.CHAR, column = "name", string = "工序名称", searchable = true, sortable = true)
    @SearchViewField
    private String name;

    @OrmField(type = FieldType.CHAR, column = "alias", string = "工序别名", searchable = true, sortable = true)
    @SearchViewField
    private String alias;

}
