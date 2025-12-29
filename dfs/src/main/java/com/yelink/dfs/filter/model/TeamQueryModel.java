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
@OrmTable(name = "sys_team", alias = "team", modelName = QueryConstants.ModelNames.TEAM)
@FieldConfigMapping(fullPathCode = "team.list")
@NameSearch(
        searchFields = {"team_name"},
        recName = "team_name",
        displayNameTemplate = "[{team_code}] {team_name}",
        enableCache = true,
        cacheExpiry = 600
)
public class TeamQueryModel {

    @OrmField(type = FieldType.INTEGER, column = "id", string = "主键", searchable = false, sortable = true, primaryKey = true)
    private Integer id;
    
    @OrmField(type = FieldType.CHAR, column = "team_code", string = "班组编号", searchable = true, sortable = true)
    @SearchViewField
    private String teamCode;

    @OrmField(type = FieldType.CHAR, column = "team_name", string = "班组名称", searchable = true, sortable = true)
    @SearchViewField
    private String teamName;


}
