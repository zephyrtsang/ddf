package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.orm.annotations.Many2One;
import com.yelink.filter.orm.annotations.NameSearch;
import com.yelink.filter.orm.annotations.One2One;
import com.yelink.filter.orm.annotations.OrmField;
import com.yelink.filter.orm.annotations.OrmTable;
import com.yelink.filter.orm.annotations.SearchViewField;
import com.yelink.filter.orm.metadata.FieldType;

import java.util.Date;

/**
 * 考勤查询模型
 * @author yourname
 * @date 2025/8/20 16:00
 */
@OrmTable(name = "dfs_attendance", alias = "atte", modelName = QueryConstants.ModelNames.ATTENDANCE)
@NameSearch(
        searchFields = {"create_by", "create_time", "work_order_number"},
        displayNameTemplate = "{create_by} <-> {create_time} <-> {work_order_number}",
        enableCache = true,
        cacheExpiry = 600
)
public class AttendanceQueryModel {

    // ========== 主表字段 ==========

    @OrmField(type = FieldType.INTEGER, column = "id", string = "ID", searchable = false, sortable = true, primaryKey = true)
    private Integer id;

    @OrmField(type = FieldType.MANY2ONE, string = "用户", searchable = true, sortable = false)
    @One2One(joinCondition = "user_id=id")
    private UserQueryModel user;

    @OrmField(type = FieldType.CHAR, column = "work_order_number", string = "生产工单号", searchable = true, sortable = true)
    @SearchViewField
    private String workOrderNumber;

    @OrmField(type = FieldType.CHAR, column = "work_center_type", string = "工作中心类型", searchable = true, sortable = true)
    private String workCenterType;

    @OrmField(type = FieldType.INTEGER, column = "relate_id", string = "关联生产资源ID", searchable = false, sortable = true)
    private Integer relateId;

    @OrmField(type = FieldType.DATETIME, column = "record_date", string = "记录日期", searchable = true, sortable = true)
    private Date recordDate;

    @OrmField(type = FieldType.CHAR, column = "temp_user_name", string = "临时工姓名", searchable = false, sortable = true)
    private String tempUserName;

    @OrmField(type = FieldType.ONE2ONE, column = "create_by", string = "创建人", searchable = true, sortable = false)
    @One2One(joinCondition = "create_by=user_name")
    @SearchViewField
    private UserQueryModel createBy;

    @OrmField(type = FieldType.ONE2ONE, column = "update_by", string = "修改人", searchable = false, sortable = true)
    @One2One(joinCondition = "update_by=user_name")
    private UserQueryModel updateBy;

    @OrmField(type = FieldType.DATETIME, column = "create_time", string = "创建时间", searchable = false, sortable = true)
    @SearchViewField
    private Date createTime;

    @OrmField(type = FieldType.DATETIME, column = "update_time", string = "修改时间", searchable = false, sortable = true)
    private Date updateTime;

    /**
     * 工单
     */
    @OrmField(type = FieldType.MANY2ONE, string = "工单", searchable = true, sortable = false)
    @Many2One(joinCondition = "work_order_number=work_order_number")
    @SearchViewField
    private WorkOrderQueryModel workOrder;
}
