package com.yelink.dfs.metrics.entity.view;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.metrics.core.constant.annotations.MetricsColumn;
import com.yelink.metrics.core.constant.annotations.MetricsInfo;
import com.yelink.metrics.core.constant.annotations.MetricsView;
import com.yelink.metrics.core.constant.enums.FieldDefine;
import com.yelink.metrics.core.constant.enums.TimeDimension;
import lombok.*;

import java.util.Date;

/**
 * 设备oee（视图）
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@MetricsInfo(comment = "设备每天OEE记录表", modelCode = "deviceTarget")
@MetricsView(sql ="""
        SELECT
            device_id,
            theoretical_speed,
            amount,
            unqualified,
            run_time,
            load_time,
            yield,
            performance,
            time_efficiency,
            oee,
            record_date,
            create_time,
            update_time,
            device_name,
            plan_quantity,
            plan_achievement_rate,
            theory_working_hour,
            device_code,
            device_model_type,
            state,
            state_name,
            relate_line_name,
            relate_fac_name,
            gid,
            gname,
            work_center_id,
            work_center_name,
            rated_work_hour,
            input_work_order_count,
            resource_working_hour,
            alarm_count
        FROM dfs_metrics.dfs_metrics_device_oee
""")
@TableName(value = "v_device_oee", schema = "dfs_metrics")
public class DeviceOeeView {

    @MetricsColumn(comment = "记录日期", filedDefine = FieldDefine.TIME_DIMENSION, timeEnum = TimeDimension.DAY)
    @TableField("record_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date recordDate;

    @MetricsColumn(comment = "创建时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @MetricsColumn(comment = "修改时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    @MetricsColumn(comment = "设备id", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("device_id")
    private Integer deviceId;

    @MetricsColumn(comment = "设备名称", filedDefine = FieldDefine.DIMENSION)
    @TableField("device_name")
    private String deviceName;

    @MetricsColumn(comment = "设备编码", filedDefine = FieldDefine.DIMENSION)
    @TableField("device_code")
    private String deviceCode;

    @MetricsColumn(comment = "设备类型", filedDefine = FieldDefine.DIMENSION)
    @TableField("device_model_type")
    private String deviceModelType;

    @MetricsColumn(comment = "状态", filedDefine = FieldDefine.DIMENSION)
    @TableField("state")
    private Integer state;

    @MetricsColumn(comment = "状态名称", filedDefine = FieldDefine.DIMENSION)
    @TableField("state_name")
    private String stateName;

    @MetricsColumn(comment = "关联产线名称", filedDefine = FieldDefine.DIMENSION)
    @TableField("relate_line_name")
    private String relateLineName;

    @MetricsColumn(comment = "关联工位名称", filedDefine = FieldDefine.DIMENSION)
    @TableField("relate_fac_name")
    private String relateFacName;

    @MetricsColumn(comment = "车间id", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("gid")
    private Integer gid;

    @MetricsColumn(comment = "车间名称", filedDefine = FieldDefine.DIMENSION)
    @TableField("gname")
    private String gname;

    @MetricsColumn(comment = "工作中心id", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("work_center_id")
    private Integer workCenterId;

    @MetricsColumn(comment = "工作中心名称", filedDefine = FieldDefine.DIMENSION)
    @TableField("work_center_name")
    private String workCenterName;





    @MetricsColumn(comment = "理论生产速度", filedDefine = FieldDefine.TARGET)
    @TableField("theoretical_speed")
    private Double theoreticalSpeed;

    @MetricsColumn(comment = "生产数量", filedDefine = FieldDefine.TARGET)
    @TableField("amount")
    private Double amount;

    @MetricsColumn(comment = "不合格量", filedDefine = FieldDefine.TARGET)
    @TableField("unqualified")
    private Double unqualified;

    @MetricsColumn(comment = "开动时长（小时）", filedDefine = FieldDefine.TARGET)
    @TableField("run_time")
    private Double runTime;

    @MetricsColumn(comment = "负荷时长（小时）", filedDefine = FieldDefine.TARGET)
    @TableField("load_time")
    private Double loadTime;

    @MetricsColumn(comment = "合格率", filedDefine = FieldDefine.TARGET)
    @TableField("yield")
    private Double yield;

    @MetricsColumn(comment = "性能开动率", filedDefine = FieldDefine.TARGET)
    @TableField("performance")
    private Double performance;

    @MetricsColumn(comment = "时间开动率", filedDefine = FieldDefine.TARGET)
    @TableField("time_efficiency")
    private Double timeEfficiency;

    @MetricsColumn(comment = "OEE", filedDefine = FieldDefine.TARGET)
    @TableField("oee")
    private Double oee;




    @MetricsColumn(comment = "计划数量", filedDefine = FieldDefine.TARGET)
    @TableField("plan_quantity")
    private Double planQuantity;

    @MetricsColumn(comment = "额定工作时长", filedDefine = FieldDefine.TARGET)
    @TableField("rated_work_hour")
    private Double ratedWorkHour;

    @MetricsColumn(comment = "投产工单数", filedDefine = FieldDefine.TARGET)
    @TableField("input_work_order_count")
    private Integer inputWorkOrderCount;


    @MetricsColumn(comment = "计划达成率", filedDefine = FieldDefine.TARGET)
    @TableField("plan_achievement_rate")
    private Double planAchievementRate;

    @MetricsColumn(comment = "单件理论工时", filedDefine = FieldDefine.TARGET)
    @TableField("theory_working_hour")
    private Double theoryWorkingHour;

    @MetricsColumn(comment = "资源投入工时", filedDefine = FieldDefine.TARGET)
    @TableField("resource_working_hour")
    private Double resourceWorkingHour;

    @MetricsColumn(comment = "告警次数", filedDefine = FieldDefine.TARGET)
    @TableField("alarm_count")
    private Integer alarmCount;



}