package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.defect.DefectSchemeStatusEnum;
import com.yelink.dfs.constant.defect.DefectSchemeTypeEnum;
import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.orm.annotations.Many2One;
import com.yelink.filter.orm.annotations.NameSearch;
import com.yelink.filter.orm.annotations.OrmField;
import com.yelink.filter.orm.annotations.OrmTable;
import com.yelink.filter.orm.annotations.SearchViewField;
import com.yelink.filter.orm.annotations.Selection;
import com.yelink.filter.orm.metadata.FieldType;

/**
 * 质检方案查询模型，定义可筛选的字段
 *
 * @author zhuangweiqin
 * @date 2021-10-19
 */
@OrmTable(name = "dfs_defect_scheme", alias = "dds", modelName = QueryConstants.ModelNames.DEFECT_SCHEME)
@NameSearch(
        searchFields = {"scheme_name"},
        recName = "scheme_name",
        displayNameTemplate = "[{scheme_id}] {scheme_name}",
        enableCache = true,
        cacheExpiry = 600
)
public class DefectSchemeQueryModel {

    @OrmField(type = FieldType.INTEGER, column = "scheme_id", string = "主键", searchable = false, sortable = true, primaryKey = true)
    private Integer schemeId;

    @OrmField(type = FieldType.CHAR, column = "scheme_name", string = "方案名称", searchable = true, sortable = true)
    @SearchViewField
    private String schemeName;

    @OrmField(type = FieldType.CHAR, column = "type", string = "关联类型", searchable = true, sortable = true)
    private String type;

    /**
     * 方案状态
     */
    @Selection(enumClass = DefectSchemeStatusEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "status", string = "状态", searchable = true, sortable = true)
    private Integer status;

    /**
     * 质检类型
     */
    @Selection(enumClass = DefectSchemeTypeEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "scheme_type", string = "质检类型", searchable = true, sortable = true)
    private String schemeType;

    /**
     * 生产基本单元
     */
    @OrmField(type = FieldType.MANY2MANY, string = "生产基本单元", searchable = true, sortable = false)
    @Many2One(joinCondition = "scheme_id=scheme_id")
    @SearchViewField
    private DefectSchemeProductBasicUnitRelationQueryModel relationModel;

    /**
     * 工艺工序质检
     */
    @OrmField(type = FieldType.MANY2MANY, string = "工艺工序质检", searchable = true, sortable = false)
    @Many2One(joinCondition = "scheme_id=scheme_id")
    @SearchViewField
    private ProcedureDefectSchemeQueryModel procedureSchemeModel;
}
