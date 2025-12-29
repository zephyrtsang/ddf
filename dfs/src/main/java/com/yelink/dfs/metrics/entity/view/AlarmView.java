package com.yelink.dfs.metrics.entity.view;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yelink.dfs.metrics.config.DfsModelType;
import com.yelink.metrics.core.constant.annotations.MetricsColumn;
import com.yelink.metrics.core.constant.annotations.MetricsInfo;
import com.yelink.metrics.core.constant.annotations.MetricsView;
import com.yelink.metrics.core.constant.enums.FieldDefine;
import lombok.*;

import java.util.Date;

/**
 * 告警列表（视图）
 * <p>产品跟学武要这样设计的~</p>
 * <p>{@link MetricsInfo} 指标表相关信息</p>
 * <p>{@link MetricsView} 视图相关信息</p>
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@MetricsInfo(comment = "告警列表", modelEnum = DfsModelType.class, modelCode = "alarmTarget")
@MetricsView(sql ="""
        SELECT
        	alarm_id,
        	alarm_code_id,
        	aggregate_code,
        	alarm_classify_id,
        	alarm_classify_code,
        	alarm_classify_name,
        	alarm_definition_code,
        	alarm_des,
        	alarm_add_type,
        	alarm_type,
        	alarm_time,
        	alarm_report_personnel,
        	alarm_detail,
        	alarm_value,
        	alarm_explain,
        	alarm_recovery_type,
        	alarm_recovery_time,
        	alarm_recovery_username,
        	alarm_level,
        	alarm_level_name,
        	higher_notification,
        	last_upgrade_time
        	start_deal_time,
        	deal_time,
        	deal_name,
        	deal_des,
        	deal_state,
            COALESCE(
                    CASE deal_state
                            WHEN 0 THEN '未处理'
                            WHEN 1 THEN '处理中'
                            WHEN 2 THEN '已处理'
                            END,
                    NULL -- 添加兜底值
            ) AS deal_state_name,
        	target_model_id,
        	target_name,
        	target_cnname,
        	device_id,
        	device_code,
        	device_name,
        	work_order_number,
        	influence_work_hour,
        	is_stop_line,
        	improvement_measure,
        	alarm_extend_field_one,
        	alarm_extend_field_two,
        	alarm_extend_field_three,
        	alarm_extend_field_four,
        	alarm_info
        FROM `dfs_alarm`
""")
@TableName(value = "v_alarm", schema = "dfs_metrics")
public class AlarmView {

    @MetricsColumn(comment = "告警ID", filedDefine = FieldDefine.DIMENSION)
    @TableField("alarm_id")
    private Long alarmId;

    @MetricsColumn(comment = "告警编码ID", filedDefine = FieldDefine.DIMENSION)
    @TableField("alarm_code_id")
    private Long alarmCodeId;

    @MetricsColumn(comment = "聚合编码", filedDefine = FieldDefine.DIMENSION)
    @TableField("aggregate_code")
    private String aggregateCode;

    @MetricsColumn(comment = "告警分类ID", filedDefine = FieldDefine.DIMENSION)
    @TableField("alarm_classify_id")
    private Long alarmClassifyId;

    @MetricsColumn(comment = "告警分类编码", filedDefine = FieldDefine.DIMENSION)
    @TableField("alarm_classify_code")
    private String alarmClassifyCode;

    @MetricsColumn(comment = "告警分类名称", filedDefine = FieldDefine.DIMENSION)
    @TableField("alarm_classify_name")
    private String alarmClassifyName;

    @MetricsColumn(comment = "告警定义编码", filedDefine = FieldDefine.DIMENSION)
    @TableField("alarm_definition_code")
    private String alarmDefinitionCode;

    @MetricsColumn(comment = "告警描述", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("alarm_des")
    private String alarmDes;

    @MetricsColumn(comment = "告警添加类型", filedDefine = FieldDefine.DIMENSION, remark = "auto-自动, manual-手动")
    @TableField("alarm_add_type")
    private String alarmAddType;

    @MetricsColumn(comment = "告警类型", filedDefine = FieldDefine.DIMENSION, remark = "faultAlarm-故障告警, recoveryAlarm-恢复告警")
    @TableField("alarm_type")
    private String alarmType;

    @MetricsColumn(comment = "告警时间", filedDefine = FieldDefine.DIMENSION)
    @TableField("alarm_time")
    private Date alarmTime;

    @MetricsColumn(comment = "告警上报人", filedDefine = FieldDefine.DIMENSION)
    @TableField("alarm_report_personnel")
    private String alarmReportPersonnel;

    @MetricsColumn(comment = "告警详情", filedDefine = FieldDefine.ATTACHMENT, remark = "json格式")
    @TableField("alarm_detail")
    private String alarmDetail;

    @MetricsColumn(comment = "告警值", filedDefine = FieldDefine.ATTACHMENT, remark = "json格式")
    @TableField("alarm_value")
    private String alarmValue;

    @MetricsColumn(comment = "告警说明", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("alarm_explain")
    private String alarmExplain;

    @MetricsColumn(comment = "恢复类型", filedDefine = FieldDefine.DIMENSION, remark = "manualRecovery-手动恢复, autoRecovery-自动恢复")
    @TableField("alarm_recovery_type")
    private String alarmRecoveryType;

    @MetricsColumn(comment = "恢复时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("alarm_recovery_time")
    private Date alarmRecoveryTime;

    @MetricsColumn(comment = "恢复人", filedDefine = FieldDefine.DIMENSION)
    @TableField("alarm_recovery_username")
    private String alarmRecoveryUsername;

    @MetricsColumn(comment = "告警等级", filedDefine = FieldDefine.DIMENSION)
    @TableField("alarm_level")
    private Integer alarmLevel;

    @MetricsColumn(comment = "告警等级名称", filedDefine = FieldDefine.DIMENSION)
    @TableField("alarm_level_name")
    private String alarmLevelName;

    @MetricsColumn(comment = "是否上级通知", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("higher_notification")
    private String higherNotification;

    @MetricsColumn(comment = "最后升级时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("last_upgrade_time")
    private Date lastUpgradeTime;

    @MetricsColumn(comment = "开始处理时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("start_deal_time")
    private Date startDealTime;

    @MetricsColumn(comment = "处理完成时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("deal_time")
    private Date dealTime;

    @MetricsColumn(comment = "处理人", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("deal_name")
    private String dealName;

    @MetricsColumn(comment = "处理描述", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("deal_des")
    private String dealDes;

    @MetricsColumn(comment = "处理状态", filedDefine = FieldDefine.DIMENSION, remark = "0-未处理, 1-处理中, 2-已处理")
    @TableField("deal_state")
    private String dealState;

    @MetricsColumn(comment = "处理状态名称", filedDefine = FieldDefine.DIMENSION)
    @TableField("deal_state_name")
    private String dealStateName;

    @MetricsColumn(comment = "指标模型id", filedDefine = FieldDefine.ATTACHMENT, remark = "关联具体发生告警的指标")
    @TableField("target_model_id")
    private Long targetModelId;

    @MetricsColumn(comment = "指标名", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("target_name")
    private String targetName;

    @MetricsColumn(comment = "指标中文名称", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("target_cnname")
    private String targetCnname;

    @MetricsColumn(comment = "设备ID", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("device_id")
    private Long deviceId;

    @MetricsColumn(comment = "设备编码", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("device_code")
    private String deviceCode;

    @MetricsColumn(comment = "设备名称", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("device_name")
    private String deviceName;

    @MetricsColumn(comment = "工单号", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("work_order_number")
    private String workOrderNumber;

    @MetricsColumn(comment = "影响工时", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("influence_work_hour")
    private Double influenceWorkHour;

    @MetricsColumn(comment = "是否停线", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("is_stop_line")
    private String isStopLine;

    @MetricsColumn(comment = "改善措施", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("improvement_measure")
    private String improvementMeasure;

    @MetricsColumn(comment = "扩展字段1", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("alarm_extend_field_one")
    private String alarmExtendFieldOne;

    @MetricsColumn(comment = "扩展字段2", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("alarm_extend_field_two")
    private String alarmExtendFieldTwo;

    @MetricsColumn(comment = "扩展字段3", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("alarm_extend_field_three")
    private String alarmExtendFieldThree;

    @MetricsColumn(comment = "扩展字段4", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("alarm_extend_field_four")
    private String alarmExtendFieldFour;

    @MetricsColumn(comment = "告警信息", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("alarm_info")
    private String alarmInfo;
}