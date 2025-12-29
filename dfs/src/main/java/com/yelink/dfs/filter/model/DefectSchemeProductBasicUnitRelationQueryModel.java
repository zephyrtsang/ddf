package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.defect.DefectRelatedTypeEnum;
import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.orm.annotations.NameSearch;
import com.yelink.filter.orm.annotations.OrmField;
import com.yelink.filter.orm.annotations.OrmTable;
import com.yelink.filter.orm.annotations.SearchViewField;
import com.yelink.filter.orm.annotations.Selection;
import com.yelink.filter.orm.metadata.FieldType;

/**
 * 质检方案生产基本单元关联查询模型，定义可筛选的字段
 *
 * @author zhuangweiqin
 * @date 2021-10-19
 */
@OrmTable(name = "dfs_defect_scheme_product_basic_unit_relation", alias = "ddspbur", modelName = QueryConstants.ModelNames.DEFECT_SCHEME_PRODUCT_BASIC_UNIT_RELATION)
@NameSearch(
        searchFields = {"product_basic_unit_name", "product_basic_unit_code"},
        recName = "product_basic_unit_name",
        displayNameTemplate = "[{product_basic_unit_code}] {product_basic_unit_name}",
        enableCache = true,
        cacheExpiry = 600
)
public class DefectSchemeProductBasicUnitRelationQueryModel {

    @OrmField(type = FieldType.INTEGER, column = "id", string = "主键", searchable = false, sortable = true, primaryKey = true)
    private Integer id;

    @OrmField(type = FieldType.INTEGER, column = "scheme_id", string = "质检方案id", searchable = true, sortable = true)
    private Integer schemeId;

    @Selection(enumClass = DefectRelatedTypeEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "type", string = "关联类型", searchable = true, sortable = true)
    private String type;

    @OrmField(type = FieldType.INTEGER, column = "product_basic_unit_id", string = "生产基本单元id", searchable = true, sortable = true)
    private Integer productBasicUnitId;

    @OrmField(type = FieldType.CHAR, column = "product_basic_unit_code", string = "生产基本单元编码", searchable = true, sortable = true)
    @SearchViewField
    private String productBasicUnitCode;

    @OrmField(type = FieldType.CHAR, column = "product_basic_unit_name", string = "生产基本单元名称", searchable = true, sortable = true)
    @SearchViewField
    private String productBasicUnitName;

}
