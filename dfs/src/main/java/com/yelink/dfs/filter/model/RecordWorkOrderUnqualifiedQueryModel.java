package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.orm.annotations.DynamicSelection;
import com.yelink.filter.orm.annotations.FieldConfigMapping;
import com.yelink.filter.orm.annotations.FieldPathOverride;
import com.yelink.filter.orm.annotations.FieldPathOverrides;
import com.yelink.filter.orm.annotations.Many2One;
import com.yelink.filter.orm.annotations.NameSearch;
import com.yelink.filter.orm.annotations.OrmField;
import com.yelink.filter.orm.annotations.OrmTable;
import com.yelink.filter.orm.annotations.SearchViewField;
import com.yelink.filter.orm.metadata.FieldType;

/**
 * RecordWorkOrderUnqualified 查询模型类
 * @author huangxiaocheng
 * @Date 2021-06-08 16:20
 */
@FieldPathOverrides({
        @FieldPathOverride(
                fieldCode = "materialName",
                fieldPath = "sumQueryModel.material.name",
                moduleCode = "baseField"
        ),
        @FieldPathOverride(
                fieldCode = "materialStandard",
                fieldPath = "sumQueryModel.material.standard",
                moduleCode = "baseField"
        ),
})
@OrmTable(name = "dfs_record_work_order_unqualified", alias = "drwou", modelName = QueryConstants.ModelNames.DEFECT_RECORD_DETAIL)
@NameSearch(
        searchFields = {"sequence_id","abnormal_name"},
        displayNameTemplate = "{sequence_id} <-> {abnormal_name}",
        enableCache = true,
        cacheExpiry = 600
)
@FieldConfigMapping(fullPathCode = "defectRecord.list.detail")
public class RecordWorkOrderUnqualifiedQueryModel {

    /**
     * 主键id
     */
    @OrmField(type = FieldType.INTEGER, column = "id", string = "主键ID", searchable = true, sortable = true, primaryKey = true)
    private Integer id;

    /**
     * 不良追溯码
     */
    @OrmField(type = FieldType.CHAR, column = "sequence_id", string = "不良追溯码", searchable = true, sortable = true)
    private String sequenceId;

    /**
     * 记录号
     */
    @OrmField(type = FieldType.CHAR, column = "serial_number", string = "记录号", searchable = true, sortable = true)
    private String serialNumber;

    /**
     * 质检方案id
     */
    @OrmField(type = FieldType.INTEGER, column = "scheme_id", string = "质检方案ID", searchable = true, sortable = true)
    private Integer schemeId;

    /**
     * 不良定义id
     */
    @OrmField(type = FieldType.INTEGER, column = "defect_id", string = "不良定义ID", searchable = true, sortable = true)
    private Integer defectId;

    /**
     * 不良类型
     */
    @DynamicSelection(
            provider = "dictProvider",
            parameters = {
                    "type=defectType"
            },
            enableCache = true,
            cacheExpiry = 600,
            cacheKeyPrefix = "defectType"
    )
    @OrmField(type = FieldType.DYNAMIC_SELECTION, column = "defect_type", string = "不良类型", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "defectTypeName")
    private String defectType;

    /**
     * 不良名称
     */
    @OrmField(type = FieldType.CHAR, column = "abnormal_name", string = "不良名称", searchable = true, sortable = true)
    @SearchViewField
    private String abnormalName;

    /**
     * 不良项个数
     */
    @OrmField(type = FieldType.FLOAT, column = "defect_count", string = "不良项个数", searchable = true, sortable = false)
    private Double defectCount;

    /**
     * 备注说明
     */
    @OrmField(type = FieldType.CHAR, column = "remark", string = "备注", searchable = true, sortable = false)
    private String remark;

    /**
     * 维修ID(多个以逗号隔开)
     */
    @OrmField(type = FieldType.CHAR, column = "maintain_ids", string = "维修ID", searchable = true, sortable = true)
    private String maintainIds;

    /**
     * 扩展字段1
     */
    @OrmField(type = FieldType.CHAR, column = "record_work_order_unqualified_extend_one", string = "扩展字段1", searchable = true, sortable = true)
    private String recordWorkOrderUnqualifiedExtendOne;

    /**
     * 扩展字段2
     */
    @OrmField(type = FieldType.CHAR, column = "record_work_order_unqualified_extend_two", string = "扩展字段2", searchable = true, sortable = true)
    private String recordWorkOrderUnqualifiedExtendTwo;

    /**
     * 扩展字段3
     */
    @OrmField(type = FieldType.CHAR, column = "record_work_order_unqualified_extend_three", string = "扩展字段3", searchable = true, sortable = true)
    private String recordWorkOrderUnqualifiedExtendThree;

    /**
     * 扩展字段4
     */
    @OrmField(type = FieldType.CHAR, column = "record_work_order_unqualified_extend_four", string = "扩展字段4", searchable = true, sortable = true)
    private String recordWorkOrderUnqualifiedExtendFour;

    /**
     * 扩展字段5
     */
    @OrmField(type = FieldType.CHAR, column = "record_work_order_unqualified_extend_five", string = "扩展字段5", searchable = true, sortable = true)
    private String recordWorkOrderUnqualifiedExtendFive;

    /**
     * 不良总览
     */
    @Many2One(joinCondition = "serial_number=serial_number")
    @OrmField(type = FieldType.MANY2ONE, string = "不良总览", searchable = true, sortable = false)
    @SearchViewField
    private RecordWorkOrderUnqualifiedSumQueryModel sumQueryModel;
}
