package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.domain.QueryConstants;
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
 * 考勤记录查询模型
 * @date 2025/8/20 15:00
 */
@OrmTable(name = "dfs_attendance_record", alias = "ar", modelName = QueryConstants.ModelNames.ATTENDANCE_RECORD)
@NameSearch(
        searchFields = {"start_record_time","end_record_time"},
        displayNameTemplate = "{start_record_time} <-> {end_record_time}",
        enableCache = true,
        cacheExpiry = 600
)
public class AttendanceRecordQueryModel {

    // ========== 主表字段 ==========

    @OrmField(type = FieldType.INTEGER, column = "id", string = "ID", searchable = false, sortable = true, primaryKey = true)
    private Integer id;

    @OrmField(type = FieldType.DATETIME, column = "start_record_time", string = "上机时间", searchable = true, sortable = true)
    @SearchViewField
    private Date startRecordTime;

    @OrmField(type = FieldType.DATETIME, column = "end_record_time", string = "下机时间", searchable = true, sortable = true)
    @SearchViewField
    private Date endRecordTime;

    @OrmField(type = FieldType.INTEGER, column = "attendance_id", string = "考勤ID", searchable = false, sortable = true)
    private Integer attendanceId;

    @OrmField(type = FieldType.INTEGER, column = "duration", string = "时长(ms)", searchable = false, sortable = true)
    private Long duration;

    @Selection(options = {
            @Selection.Option(value = "ALL", label = "上机+下机"),
            @Selection.Option(value = "DOWN", label = "下机补录")
    })
    @OrmField(type = FieldType.SELECTION, column = "supplementary_enum", string = "补录类型", searchable = false, sortable = true)
    private String supplementaryEnum;

    @OrmField(type = FieldType.CHAR, column = "supplementary_by", string = "补录操作者", searchable = false, sortable = true)
    private String supplementaryBy;

    @OrmField(type = FieldType.ONE2ONE, column = "create_by", string = "提交人", searchable = true, sortable = false)
    @One2One(joinCondition = "create_by=user_name")
    @SearchViewField
    private UserQueryModel createBy;

    @OrmField(type = FieldType.ONE2ONE, column = "update_by", string = "修改人", searchable = false, sortable = true)
    @One2One(joinCondition = "update_by=user_name")
    private UserQueryModel updateBy;

    @OrmField(type = FieldType.DATETIME, column = "create_time", string = "提交时间", searchable = true, sortable = true)
    @SearchViewField
    private Date createTime;

    @OrmField(type = FieldType.DATETIME, column = "update_time", string = "修改时间", searchable = false, sortable = true)
    private Date updateTime;

    @OrmField(type = FieldType.INTEGER, column = "fid", string = "工位ID", searchable = false, sortable = true)
    private Integer fid;

    /**
     * 打卡
     */
    @OrmField(type = FieldType.MANY2ONE, string = "打卡", searchable = true, sortable = false)
    @Many2One(joinCondition = "attendance_id=id")
    @SearchViewField
    private AttendanceQueryModel attendance;
}
