package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.orm.annotations.DynamicSelection;
import com.yelink.filter.orm.annotations.NameSearch;
import com.yelink.filter.orm.annotations.OrmField;
import com.yelink.filter.orm.annotations.OrmTable;
import com.yelink.filter.orm.annotations.SearchViewField;
import com.yelink.filter.orm.metadata.FieldType;

/**
 * 工位查询模型，定义可筛选的字段
 *
 * @author zengzhengfu
 * @date 2020-12-03
 */
@OrmTable(name = "dfs_facilities", alias = "facility", modelName = QueryConstants.ModelNames.FACILITY)
@NameSearch(
        searchFields = {"fname", "fcode"},
        recName = "fname",
        displayNameTemplate = "[{fcode}] {fname}",
        enableCache = true,
        cacheExpiry = 600
)
public class FacilitiesQueryModel {

    @OrmField(type = FieldType.INTEGER, column = "fid", string = "工位id", searchable = false, sortable = true, primaryKey = true)
    private Integer fid;

    @OrmField(type = FieldType.CHAR, column = "fname", string = "工位名称", searchable = true, sortable = true)
    @SearchViewField
    private String fname;

    @OrmField(type = FieldType.INTEGER, column = "cid", string = "单位id", searchable = true, sortable = true)
    private Integer cid;

    @OrmField(type = FieldType.INTEGER, column = "aid", string = "厂区id", searchable = true, sortable = true)
    private Integer aid;

    @OrmField(type = FieldType.INTEGER, column = "gid", string = "车间id", searchable = true, sortable = true)
    private Integer gid;

    @OrmField(type = FieldType.INTEGER, column = "production_line_id", string = "生产线id", searchable = true, sortable = true)
    @SearchViewField
    private Integer productionLineId;

    @OrmField(type = FieldType.CHAR, column = "fcode", string = "工位编号", searchable = true, sortable = true)
    @SearchViewField
    private String fcode;

    /**
     * 工位类型
     */
    @DynamicSelection(
            provider = "modelProvider",
            parameters = {
                    "type=facility"
            },
            enableCache = true,
            cacheExpiry = 600,
            cacheKeyPrefix = "facilityModel"
    )
    @OrmField(type = FieldType.DYNAMIC_SELECTION, column = "model_id", string = "工位类型", searchable = true, sortable = true)
    private String modelId;

}
