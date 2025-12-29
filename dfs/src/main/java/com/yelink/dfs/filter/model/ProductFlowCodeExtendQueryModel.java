package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfscommon.constant.dfs.code.CodeWarehouseStateEnum;
import com.yelink.filter.orm.annotations.NameSearch;
import com.yelink.filter.orm.annotations.OrmField;
import com.yelink.filter.orm.annotations.OrmTable;
import com.yelink.filter.orm.annotations.SearchViewField;
import com.yelink.filter.orm.annotations.Selection;
import com.yelink.filter.orm.metadata.FieldType;

import java.util.Date;

/**
 * 条码扩展查询模型，对应条码扩展表。
 * 用于字段定义与动态筛选。
 */
@OrmTable(name = "dfs_product_flow_code_extend", alias = "pfce", modelName = QueryConstants.ModelNames.PRODUCT_FLOW_CODE_EXTEND)
@NameSearch(
        searchFields = {"code"},
        displayNameTemplate = "{code}",
        enableCache = true,
        cacheExpiry = 600
)
public class ProductFlowCodeExtendQueryModel {

    // ========== 主表字段 ==========

    @OrmField(type = FieldType.INTEGER, column = "id", string = "条码扩展id", searchable = false, sortable = true, primaryKey = true)
    private Integer id;

    @OrmField(type = FieldType.INTEGER, column = "code_id", string = "条码id", searchable = true, sortable = true)
    private Integer codeId;

    @OrmField(type = FieldType.CHAR, column = "code", string = "条码", searchable = true, sortable = true)
    @SearchViewField
    private String code;

    @Selection(options = {
            @Selection.Option(value = "1", label = "是"),
            @Selection.Option(value = "0", label = "否")
    })
    @OrmField(type = FieldType.SELECTION, column = "inner_extend_field_one", string = "是否成品入库", searchable = true, sortable = true)
    private String innerExtendFieldOne;

    @Selection(enumClass = CodeWarehouseStateEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "inner_extend_field_two", string = "入库状态", searchable = true, sortable = true)
    private String innerExtendFieldTwo;

    @OrmField(type = FieldType.CHAR, column = "inner_extend_field_three", string = "最新过站工序", searchable = true, sortable = true)
    private String innerExtendFieldThree;

    @OrmField(type = FieldType.CHAR, column = "inner_extend_field_four", string = "内部扩展字段4", searchable = true, sortable = true)
    private String innerExtendFieldFour;

    @OrmField(type = FieldType.CHAR, column = "inner_extend_field_five", string = "内部扩展字段5", searchable = true, sortable = true)
    private String innerExtendFieldFive;

    @OrmField(type = FieldType.CHAR, column = "inner_extend_field_six", string = "内部扩展字段6", searchable = true, sortable = true)
    private String innerExtendFieldSix;

    @OrmField(type = FieldType.CHAR, column = "inner_extend_field_seven", string = "内部扩展字段7", searchable = true, sortable = true)
    private String innerExtendFieldSeven;

    @OrmField(type = FieldType.CHAR, column = "inner_extend_field_eight", string = "内部扩展字段8", searchable = true, sortable = true)
    private String innerExtendFieldEight;

    @OrmField(type = FieldType.CHAR, column = "inner_extend_field_nine", string = "内部扩展字段9", searchable = true, sortable = true)
    private String innerExtendFieldNine;

    @OrmField(type = FieldType.CHAR, column = "inner_extend_field_ten", string = "内部扩展字段10", searchable = true, sortable = true)
    private String innerExtendFieldTen;

    @OrmField(type = FieldType.CHAR, column = "inner_extend_field_eleven", string = "内部扩展字段11", searchable = true, sortable = true)
    private String innerExtendFieldEleven;

    @OrmField(type = FieldType.CHAR, column = "inner_extend_field_twelve", string = "内部扩展字段12", searchable = true, sortable = true)
    private String innerExtendFieldTwelve;

    @OrmField(type = FieldType.CHAR, column = "inner_extend_field_thirteen", string = "内部扩展字段13", searchable = true, sortable = true)
    private String innerExtendFieldThirteen;

    @OrmField(type = FieldType.CHAR, column = "inner_extend_field_fourteen", string = "内部扩展字段14", searchable = true, sortable = true)
    private String innerExtendFieldFourteen;

    @OrmField(type = FieldType.CHAR, column = "inner_extend_field_fifteen", string = "内部扩展字段15", searchable = true, sortable = true)
    private String innerExtendFieldFifteen;

    @OrmField(type = FieldType.CHAR, column = "update_by", string = "更新人", searchable = true, sortable = true)
    private String updateBy;

    @OrmField(type = FieldType.DATETIME, column = "update_time", string = "更新时间", searchable = true, sortable = true)
    private Date updateTime;
}
