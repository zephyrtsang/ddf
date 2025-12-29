package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.orm.annotations.FieldConfigMapping;
import com.yelink.filter.orm.annotations.NameSearch;
import com.yelink.filter.orm.annotations.OrmField;
import com.yelink.filter.orm.annotations.OrmTable;
import com.yelink.filter.orm.annotations.SearchViewField;
import com.yelink.filter.orm.metadata.FieldType;

/**
 * 用户查询模型，定义可筛选的字段
 * 对应数据库视图：sys_users
 *
 * @author cwp
 * @date 2025/8/20 11:03
 */
@OrmTable(name = "sys_department", alias = "department", modelName = QueryConstants.ModelNames.DEPARTMENT)
@FieldConfigMapping(fullPathCode = "department.list")
@NameSearch(
        searchFields = {"department_code", "department_name"},
        recName = "department_name",
        displayNameTemplate = "[{department_code}] {department_name}",
        enableCache = true,
        cacheExpiry = 600
)
public class DepartmentQueryModel {

    // ========== 用户基础信息 ==========

    @OrmField(type = FieldType.INTEGER, column = "department_id", string = "主键", searchable = false, sortable = true, primaryKey = true)
    private Integer department_id;

    @OrmField(type = FieldType.CHAR, column = "department_code", string = "部门编码", searchable = true, sortable = true)
    @SearchViewField
    private String departmentCode;

    @OrmField(type = FieldType.CHAR, column = "department_name", string = "部门名称", searchable = true, sortable = true)
    @SearchViewField
    private String departmentName;

}
