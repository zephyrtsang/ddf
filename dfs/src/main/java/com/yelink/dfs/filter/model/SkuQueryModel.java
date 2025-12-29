package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.orm.annotations.NameSearch;
import com.yelink.filter.orm.annotations.OrmField;
import com.yelink.filter.orm.annotations.OrmTable;
import com.yelink.filter.orm.annotations.SearchViewField;
import com.yelink.filter.orm.metadata.FieldType;

/**
 * SKU查询模型，定义可筛选的字段
 * 对应数据库：dfs_sku
 *
 * @author cwp
 * @date 2025/8/29
 */
@OrmTable(name = "dfs_sku", alias = "skua", modelName = QueryConstants.ModelNames.SKU)
@NameSearch(
        searchFields = {"sku_code", "sku_name"},
        recName = "sku_name",
        displayNameTemplate = "{sku_name}",
        enableCache = true,
        cacheExpiry = 600
)
public class SkuQueryModel {

    // ========== SKU基础信息 ==========
    
    @OrmField(type = FieldType.INTEGER, column = "sku_id", string = "SKU主键", searchable = false, sortable = true, primaryKey = true)
    private Integer skuId;
    
    @OrmField(type = FieldType.CHAR, column = "sku_code", string = "SKU编号", searchable = false, sortable = true)
    @SearchViewField
    private String skuCode;
    
    @OrmField(type = FieldType.CHAR, column = "sku_name", string = "SKU名称", searchable = true, sortable = true)
    @SearchViewField
    private String skuName;

}
