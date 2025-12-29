package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.alarm.AlarmDealStateEnum;
import com.yelink.dfs.constant.alarm.AlarmTypesEnum;
import com.yelink.dfs.constant.alarm.AlarmAddTypeEnum;
import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.orm.annotations.FieldConfigMapping;
import com.yelink.filter.orm.annotations.NameSearch;
import com.yelink.filter.orm.annotations.OrmField;
import com.yelink.filter.orm.annotations.OrmTable;
import com.yelink.filter.orm.annotations.Selection;
import com.yelink.filter.orm.metadata.FieldType;

import java.util.Date;

/**
 * 告警查询模型，定义可筛选的字段
 * 对应表：dfs_alarm
 *
 * @author cwp
 * @date 2025/8/1 14:00
 */
@OrmTable(name = "dfs_alarm", alias = "alarm", modelName = QueryConstants.ModelNames.ALARM)
@NameSearch(
        searchFields = {"alarm_code_id","alarm_des"},
        displayNameTemplate = "{alarm_code_id} <-> {alarm_des}",
        enableCache = true,
        cacheExpiry = 600
)
@FieldConfigMapping(fullPathCode = "alarm.detail")
public class AlarmQuery {

    // ========== 基础信息字段 ==========

    @OrmField(type = FieldType.INTEGER, column = "alarm_id", string = "告警ID", searchable = true, sortable = true, primaryKey = true)
    private Integer alarmId;

    @Selection(enumClass = AlarmDealStateEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "deal_state", string = "处理状态", searchable = true, sortable = true)
    @FieldConfigMapping(moduleCode = "alarmBaseField")
    private Integer dealState;

    @OrmField(type = FieldType.CHAR, column = "alarm_code_id", string = "告警编号ID", searchable = true, sortable = true)
    private String alarmCodeId;

    @Selection(enumClass = AlarmTypesEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "alarm_type", string = "告警类型", searchable = true, sortable = true)
    private String alarmType;

    @OrmField(type = FieldType.CHAR, column = "alarm_des", string = "告警描述", searchable = true, sortable = true)
    private String alarmDes;

    @OrmField(type = FieldType.CHAR, column = "alarm_type_name", string = "告警类型名称", searchable = true, sortable = true)
    private String alarmTypeName;

    @OrmField(type = FieldType.CHAR, column = "alarm_type_number", string = "告警类型编号", searchable = true, sortable = true)
    private String alarmTypeNumber;

    @OrmField(type = FieldType.CHAR, column = "aggregate_code", string = "告警聚合码", searchable = true, sortable = true)
    private String aggregateCode;

    @Selection(enumClass = AlarmAddTypeEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "alarm_add_type", string = "告警添加类型", searchable = true, sortable = true)
    private String alarmAddType;
    
    // ========== 时间相关字段 ==========

    @OrmField(type = FieldType.DATETIME, column = "alarm_time", string = "告警时间", searchable = true, sortable = true)
    private Date alarmTime;

    @OrmField(type = FieldType.DATETIME, column = "alarm_report_time", string = "告警上报时间", searchable = true, sortable = true)
    private Date alarmReportTime;

    @OrmField(type = FieldType.DATETIME, column = "start_deal_time", string = "开始处理时间", searchable = true, sortable = true)
    private Date startDealTime;

    @OrmField(type = FieldType.DATETIME, column = "deal_time", string = "处理完成时间", searchable = true, sortable = true)
    private Date dealTime;

    @OrmField(type = FieldType.DATETIME, column = "alarm_recovery_time", string = "告警恢复时间", searchable = true, sortable = true)
    private Date alarmRecoveryTime;

    @OrmField(type = FieldType.DATETIME, column = "alarm_update_time", string = "告警更新时间", searchable = true, sortable = true)
    private Date alarmUpdateTime;
    
    // ========== 处理相关字段 ==========

    @OrmField(type = FieldType.CHAR, column = "deal_name", string = "处理人姓名", searchable = true, sortable = true)
    private String dealName;

    @OrmField(type = FieldType.CHAR, column = "deal_phone", string = "处理人电话", searchable = true, sortable = true)
    private String dealPhone;

    @OrmField(type = FieldType.CHAR, column = "alarm_recovery_username", string = "告警恢复人", searchable = true, sortable = true)
    private String alarmRecoveryUsername;

    @OrmField(type = FieldType.CHAR, column = "alarm_recovery_type", string = "告警恢复类型", searchable = true, sortable = true)
    private String alarmRecoveryType;

    @OrmField(type = FieldType.CHAR, column = "alarm_report_personnel", string = "告警上报人员", searchable = true, sortable = true)
    private String alarmReportPersonnel;

    @OrmField(type = FieldType.CHAR, column = "principal", string = "负责人", searchable = true, sortable = true)
    private String principal;
    
    // ========== 告警级别和数据字段 ==========

    @OrmField(type = FieldType.INTEGER, column = "alarm_level", string = "告警级别", searchable = true, sortable = true)
    private Integer alarmLevel;

    @OrmField(type = FieldType.CHAR, column = "alarm_level_name", string = "告警级别名称", searchable = true, sortable = true)
    private String alarmLevelName;

    @OrmField(type = FieldType.TEXT, column = "alarm_value", string = "告警数据", searchable = true, sortable = false)
    private String alarmValue;

    @OrmField(type = FieldType.CHAR, column = "alarm_advice", string = "告警建议", searchable = true, sortable = true)
    private String alarmAdvice;

    @OrmField(type = FieldType.TEXT, column = "alarm_advice_des", string = "告警建议描述", searchable = true, sortable = false)
    private String alarmAdviceDes;

    @OrmField(type = FieldType.CHAR, column = "alarm_definition_code", string = "告警定义编码", searchable = true, sortable = true)
    private String alarmDefinitionCode;

    @OrmField(type = FieldType.TEXT, column = "alarm_explain", string = "告警说明", searchable = true, sortable = false)
    private String alarmExplain;
    
    // ========== 设备和目标相关字段 ==========

    @OrmField(type = FieldType.INTEGER, column = "device_id", string = "设备ID", searchable = true, sortable = true)
    private Integer deviceId;

    @OrmField(type = FieldType.CHAR, column = "device_name", string = "设备名称", searchable = true, sortable = true)
    private String deviceName;

    @OrmField(type = FieldType.CHAR, column = "device_code", string = "设备编码", searchable = true, sortable = true)
    private String deviceCode;

    @OrmField(type = FieldType.INTEGER, column = "target_model_id", string = "指标模型ID", searchable = true, sortable = true)
    private Integer targetModelId;

    @OrmField(type = FieldType.CHAR, column = "target_name", string = "指标名称", searchable = true, sortable = true)
    private String targetName;

    @OrmField(type = FieldType.CHAR, column = "target_cnname", string = "指标中文名称", searchable = true, sortable = true)
    private String targetCnname;

    @OrmField(type = FieldType.CHAR, column = "model_type", string = "模型类型", searchable = true, sortable = true)
    private String modelType;
    
    // ========== 组织架构相关字段 ==========

    @OrmField(type = FieldType.INTEGER, column = "cid", string = "公司ID", searchable = true, sortable = true)
    private Integer cid;

    @OrmField(type = FieldType.CHAR, column = "cname", string = "公司名称", searchable = true, sortable = true)
    private String cname;

    @OrmField(type = FieldType.INTEGER, column = "aid", string = "厂区ID", searchable = true, sortable = true)
    private Integer aid;

    @OrmField(type = FieldType.CHAR, column = "aname", string = "厂区名称", searchable = true, sortable = true)
    private String aname;

    @OrmField(type = FieldType.CHAR, column = "acode", string = "厂区编码", searchable = true, sortable = true)
    private String acode;

    @OrmField(type = FieldType.INTEGER, column = "gid", string = "车间ID", searchable = true, sortable = true)
    private Integer gid;

    @OrmField(type = FieldType.CHAR, column = "gname", string = "车间名称", searchable = true, sortable = true)
    private String gname;

    @OrmField(type = FieldType.CHAR, column = "gcode", string = "车间编码", searchable = true, sortable = true)
    private String gcode;
    
    // ========== 工单和影响相关字段 ==========

    @OrmField(type = FieldType.CHAR, column = "work_order_number", string = "工单编号", searchable = true, sortable = true)
    private String workOrderNumber;

    @OrmField(type = FieldType.FLOAT, column = "influence_work_hour", string = "影响工时", searchable = true, sortable = true)
    private Double influenceWorkHour;

    @OrmField(type = FieldType.BOOLEAN, column = "is_stop_line", string = "是否停线", searchable = true, sortable = true)
    private Boolean isStopLine;

    @OrmField(type = FieldType.TEXT, column = "improvement_measure", string = "改善措施", searchable = true, sortable = false)
    private String improvementMeasure;

    @OrmField(type = FieldType.TEXT, column = "photo_url", string = "图片URL", searchable = true, sortable = false)
    private String photoUrl;

    @OrmField(type = FieldType.DATETIME, column = "last_upgrade_time", string = "上次告警升级时间", searchable = true, sortable = true)
    private Date lastUpgradeTime;
    
    // ========== 系统字段 ==========

    @OrmField(type = FieldType.CHAR, column = "create_by", string = "创建人", searchable = true, sortable = true)
    private String createBy;

    @OrmField(type = FieldType.CHAR, column = "update_by", string = "更新人", searchable = true, sortable = true)
    private String updateBy;

    @OrmField(type = FieldType.DATETIME, column = "create_time", string = "创建时间", searchable = true, sortable = true)
    private Date createTime;

    @OrmField(type = FieldType.DATETIME, column = "update_time", string = "更新时间", searchable = true, sortable = true)
    private Date updateTime;
    
    // ========== 其他字段 ==========

    @OrmField(type = FieldType.TEXT, column = "deal_des", string = "处理描述", searchable = true, sortable = false)
    private String dealDes;

    @OrmField(type = FieldType.TEXT, column = "extend", string = "扩展字段", searchable = true, sortable = false)
    private String extend;

    @OrmField(type = FieldType.TEXT, column = "remark", string = "备注", searchable = true, sortable = false)
    private String remark;
}
