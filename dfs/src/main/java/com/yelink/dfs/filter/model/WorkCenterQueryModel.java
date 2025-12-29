package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.filter.orm.annotations.FieldConfigMapping;
import com.yelink.filter.orm.annotations.NameSearch;
import com.yelink.filter.orm.annotations.OrmField;
import com.yelink.filter.orm.annotations.OrmTable;
import com.yelink.filter.orm.annotations.SearchViewField;
import com.yelink.filter.orm.annotations.Selection;
import com.yelink.filter.orm.metadata.FieldType;

/**
 * 班组查询模型，定义可筛选的字段
 *
 * @author cwp
 * @date 2025/8/20 11:03
 */
@OrmTable(name = "dfs_work_center", alias = "workCenter", modelName = QueryConstants.ModelNames.WORK_CENTER)
@FieldConfigMapping(fullPathCode = "workCenter.list")
@NameSearch(
        searchFields = {"name"},
        recName = "name",
        displayNameTemplate = "[{code}] {name}",
        enableCache = true,
        cacheExpiry = 600
)
public class WorkCenterQueryModel {

    @OrmField(type = FieldType.INTEGER, column = "id", string = "主键", searchable = false, sortable = true, primaryKey = true)
    private Integer id;
    
    @OrmField(type = FieldType.CHAR, column = "code", string = "工作中心编码", searchable = true, sortable = true)
    @SearchViewField
    private String code;

    @OrmField(type = FieldType.CHAR, column = "name", string = "工作中心名称", searchable = true, sortable = true)
    @SearchViewField
    private String name;

    /**
     * 生产基本单元类型
     */
    @Selection(enumClass = WorkCenterTypeEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "type", string = "生产基本单元类型", searchable = true, sortable = true)
    private String type;

}
