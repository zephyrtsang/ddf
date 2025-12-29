package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.constant.product.CraftStateEnum;
import com.yelink.dfs.constant.product.CraftTypeEnum;
import com.yelink.dfs.constant.product.ProductionStateEnum;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.filter.orm.annotations.*;
import com.yelink.filter.orm.metadata.FieldType;

import java.util.Date;

/**
 *
 * @author cwp
 */
@OrmTable(name = "dfs_craft", alias = "craft", modelName = QueryConstants.ModelNames.CRAFT)
@NameSearch(
        searchFields = {"name"},
        displayNameTemplate = "[{origin_code}(craft_version)] {name}",
        enableCache = true,
        cacheExpiry = 600
)
public class CraftQueryModel {

    @OrmField(type = FieldType.INTEGER, column = "craft_id", string = "主键", searchable = false, sortable = true, primaryKey = true)
    private Integer craftId;
    
    @OrmField(type = FieldType.CHAR, column = "origin_code", string = "工艺编号", searchable = true, sortable = true)
    @SearchViewField
    private String originCode;

    @OrmField(type = FieldType.CHAR, column = "name", string = "工艺名称", searchable = true, sortable = true)
    @SearchViewField
    private String name;

    @OrmField(type = FieldType.CHAR, column = "craft_version", string = "版本", searchable = true, sortable = true)
    @SearchViewField
    private String craftVersion;

    @OrmField(type = FieldType.CHAR, column = "craft_desc", string = "工艺描述", searchable = true, sortable = true)
    @SearchViewField
    private String craftDesc;

    @Selection(enumClass = CraftStateEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "state", string = "状态", searchable = true, sortable = true)
    @SearchViewField
    private Integer state;

    @Selection(enumClass = ApprovalStatusEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "approval_status", string = "审批状态", searchable = true, sortable = true)
    @SearchViewField
    private Integer approvalStatus;

    @OrmField(type = FieldType.ONE2ONE, column = "approver", string = "审批人", searchable = true, sortable = false)
    @One2One(joinCondition = "approver=user_name")
    private UserQueryModel approver;

    @Selection(enumClass = ProductionStateEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "production_state", string = "生产状态", searchable = true, sortable = true)
    @SearchViewField
    private String productionState;

    @Selection(enumClass = CraftTypeEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "type", string = "工艺类型", searchable = true, sortable = true)
    @SearchViewField
    private String type;

    @OrmField(type = FieldType.ONE2ONE, column = "editor", string = "编制人", searchable = true, sortable = false)
    @One2One(joinCondition = "editor=user_name")
    private UserQueryModel editor;

    @OrmField(type = FieldType.ONE2ONE, column = "create_by", string = "创建人", searchable = true, sortable = false)
    @One2One(joinCondition = "create_by=user_name")
    private UserQueryModel createBy;

    @OrmField(type = FieldType.DATETIME, column = "create_time", string = "创建时间", searchable = true, sortable = true)
    private Date createTime;

    @OrmField(type = FieldType.DATETIME, column = "update_time", string = "更新时间", searchable = true, sortable = true)
    private Date updateTime;

    @OrmField(type = FieldType.BOOLEAN, column = "is_template", string = "是否是模板", searchable = true, sortable = true)
    private Boolean isTemplate;

    @Selection(options = {
            @Selection.Option(value = "0", label = "无"),
            @Selection.Option(value = "1", label = "有")
    })
    @OrmField(type = FieldType.SELECTION, string = "工艺参数", searchable = true, sortable = true)
    private Boolean haveProcessParameter;

    /**
     * 物料对象
     * 字段路径: material.xxx
     */
    @Many2One(joinCondition = "material_code=code")
    @OrmField(type = FieldType.MANY2ONE, string = "物料", searchable = true, sortable = false)
    @SearchViewField
    private OrderMaterialCommonQueryModel material;
}
