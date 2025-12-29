package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.orm.annotations.FieldConfigMapping;
import com.yelink.filter.orm.annotations.NameSearch;
import com.yelink.filter.orm.annotations.OrmField;
import com.yelink.filter.orm.annotations.OrmTable;
import com.yelink.filter.orm.annotations.SearchViewField;
import com.yelink.filter.orm.metadata.FieldType;

/**
 * 角色查询模型，定义可筛选的字段
 * 对应数据库视图：sys_roles
 *
 * @author cwp
 * @date 2025/8/20 11:03
 */
@OrmTable(name = "sys_roles", alias = "role", modelName = QueryConstants.ModelNames.ROLE)
@FieldConfigMapping(fullPathCode = "role.list")
@NameSearch(
        searchFields = {"name"},
        recName = "name",
        displayNameTemplate = "[{id}] {name}",
        enableCache = true,
        cacheExpiry = 600
)
public class RoleQueryModel {

    @OrmField(type = FieldType.INTEGER, column = "id", string = "用户主键", searchable = false, sortable = true, primaryKey = true)
    private Integer id;
    
    @OrmField(type = FieldType.CHAR, column = "name", string = "角色名称", searchable = true, sortable = true)
    @SearchViewField
    private String name;

    @OrmField(type = FieldType.CHAR, column = "description", string = "角色描述", searchable = true, sortable = true)
    private String description;


}
