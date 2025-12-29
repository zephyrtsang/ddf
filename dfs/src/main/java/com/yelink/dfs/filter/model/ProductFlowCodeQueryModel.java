package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.code.ProductFlowCodeMaintainStateEnum;
import com.yelink.dfs.constant.code.ProductFlowCodeQualityStateEnum;
import com.yelink.dfs.constant.code.ProductFlowCodeStateEnum;
import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfscommon.constant.dfs.code.CodeRelationTypeEnum;
import com.yelink.dfscommon.constant.dfs.code.ProductFlowCodeTypeEnum;
import com.yelink.filter.orm.annotations.Many2One;
import com.yelink.filter.orm.annotations.NameSearch;
import com.yelink.filter.orm.annotations.One2One;
import com.yelink.filter.orm.annotations.OrmField;
import com.yelink.filter.orm.annotations.OrmTable;
import com.yelink.filter.orm.annotations.SearchViewField;
import com.yelink.filter.orm.annotations.Selection;
import com.yelink.filter.orm.metadata.FieldType;

import java.util.Date;

/**
 * 单品码查询模型，对应单品码表。
 * 用于字段定义与动态筛选。
 */
@OrmTable(name = "dfs_product_flow_code", alias = "pfc", modelName = QueryConstants.ModelNames.PRODUCT_FLOW_CODE)
@NameSearch(
        searchFields = {"productFlowCode", "materialCode", "relationNumber"},
        displayNameTemplate = "{productFlowCode} <-> {materialCode}",
        enableCache = true,
        cacheExpiry = 600
)
public class ProductFlowCodeQueryModel {

    // ========== 主表字段 ==========

    @OrmField(type = FieldType.INTEGER, column = "id", string = "id", searchable = false, sortable = true, primaryKey = true)
    private Integer id;

    @OrmField(type = FieldType.CHAR, column = "product_flow_code", string = "条码", searchable = true, sortable = true)
    @SearchViewField
    private String productFlowCode;

    @Selection(enumClass = ProductFlowCodeStateEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "state", string = "状态", searchable = true, sortable = true)
    private Integer state;

    @Selection(enumClass = ProductFlowCodeMaintainStateEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "maintain_state", string = "维修状态", searchable = true, sortable = true)
    private Integer maintainState;

    @Selection(enumClass = ProductFlowCodeQualityStateEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "quality_state", string = "质检状态", searchable = true, sortable = true)
    private Integer qualityState;

    @Selection(enumClass = ProductFlowCodeTypeEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "type", string = "类型", searchable = true, sortable = true)
    private Integer type;

    @Selection(enumClass = CodeRelationTypeEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "relation_type", string = "关联单据类型", searchable = true, sortable = true)
    private Integer relationType;

    @OrmField(type = FieldType.CHAR, column = "relation_number", string = "关联单号", searchable = true, sortable = true)
    @SearchViewField
    private String relationNumber;

    @OrmField(type = FieldType.CHAR, column = "material_name", string = "物料名称", searchable = true, sortable = true)
    @SearchViewField
    private String materialName;

    @OrmField(type = FieldType.CHAR, column = "material_code", string = "物料编码", searchable = true, sortable = true)
    @SearchViewField
    private String materialCode;

    @OrmField(type = FieldType.INTEGER, column = "material_type", string = "物料类型", searchable = true, sortable = true)
    private Integer materialType;

    @OrmField(type = FieldType.INTEGER, column = "version", string = "版本号", searchable = true, sortable = true)
    private Integer version;

    @OrmField(type = FieldType.DATETIME, column = "create_time", string = "创建时间", searchable = true, sortable = true)
    private Date createTime;

    @OrmField(type = FieldType.INTEGER, column = "sku_id", string = "特征参数skuId", searchable = true, sortable = true)
    private Integer skuId;

    @Selection(enumClass = ProductFlowCodeStateEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "is_print", string = "是否已打印", searchable = true, sortable = true)
    private Boolean isPrint;

    @OrmField(type = FieldType.CHAR, column = "batch", string = "关联批次", searchable = true, sortable = true)
    private String batch;

    @OrmField(type = FieldType.CHAR, column = "supplier_code", string = "供应商编码", searchable = true, sortable = true)
    private String supplierCode;

    @OrmField(type = FieldType.DATETIME, column = "purchase_time", string = "采购时间", searchable = true, sortable = true)
    private Date purchaseTime;

    @OrmField(type = FieldType.CHAR, column = "customer_code", string = "客户编号", searchable = true, sortable = true)
    private String customerCode;

    @OrmField(type = FieldType.CHAR, column = "customer_name", string = "客户名称", searchable = true, sortable = true)
    private String customerName;

    @OrmField(type = FieldType.CHAR, column = "customer_material_code", string = "客户物料编码", searchable = true, sortable = true)
    private String customerMaterialCode;

    @OrmField(type = FieldType.CHAR, column = "customer_material_name", string = "客户物料名称", searchable = true, sortable = true)
    private String customerMaterialName;

    @OrmField(type = FieldType.CHAR, column = "supplier_material_code", string = "供应商物料编码", searchable = true, sortable = true)
    private String supplierMaterialCode;

    @OrmField(type = FieldType.CHAR, column = "supplier_material_name", string = "供应商物料名称", searchable = true, sortable = true)
    private String supplierMaterialName;

    // ========== 关联对象字段 ==========

    /**
     * 创建人用户对象
     * 字段路径: createBy.xxx
     */
    @One2One(joinCondition = "create_by=user_name")
    @OrmField(type = FieldType.ONE2ONE, string = "创建人", searchable = true, sortable = false)
    private UserQueryModel createBy;

    /**
     * 物料对象
     * 字段路径: material.xxx
     */
    @Many2One(joinCondition = "material_code=code")
    @OrmField(type = FieldType.MANY2ONE, string = "物料", searchable = true, sortable = false)
    private OrderMaterialCommonQueryModel material;

    /**
     * 内部扩展对象
     * 字段路径: codeExtend.xxx
     */
    @One2One(joinCondition = "id=code_id")
    @OrmField(type = FieldType.ONE2ONE, string = "内部扩展对象", searchable = true, sortable = false)
    private ProductFlowCodeExtendQueryModel codeExtend;
}
