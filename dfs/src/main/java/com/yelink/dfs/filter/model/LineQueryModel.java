package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.orm.annotations.DynamicSelection;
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
@OrmTable(name = "dfs_production_line", alias = "line", modelName = QueryConstants.ModelNames.LINE)
@FieldConfigMapping(fullPathCode = "line.list")
@NameSearch(
        searchFields = {"name"},
        recName = "name",
        displayNameTemplate = "[{production_line_code}] {name}",
        enableCache = true,
        cacheExpiry = 600
)
public class LineQueryModel {

    @OrmField(type = FieldType.INTEGER, column = "production_line_id", string = "主键", searchable = false, sortable = true, primaryKey = true)
    private Integer productionLineId;
    
    @OrmField(type = FieldType.CHAR, column = "production_line_code", string = "制造单元编号", searchable = true, sortable = true)
    @SearchViewField
    private String productionLineCode;

    @OrmField(type = FieldType.CHAR, column = "name", string = "制造单元名称", searchable = true, sortable = true)
    @SearchViewField
    private String name;

    /**
     * 制造单元类型
     */
    @DynamicSelection(
            provider = "modelProvider",
            parameters = {
                    "type=line"
            },
            enableCache = true,
            cacheExpiry = 600,
            cacheKeyPrefix = "lineModel"
    )
    @OrmField(type = FieldType.DYNAMIC_SELECTION, column = "model_id", string = "制造单元类型", searchable = true, sortable = true)
    private String modelId;

}
