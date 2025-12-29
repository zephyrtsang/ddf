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
 * 设备每日状态持续时长记录表（视图）
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@MetricsInfo(comment = "设备每日状态持续时长记录表", modelCode = "deviceTarget")
@MetricsView(sql ="""
        SELECT
            device_id,
            running,
            pause,
            stop,
            record_date,
            fault_quantity,
            time,
            device_name
        FROM dfs_metrics.dfs_metrics_device_state_daily
""")
@TableName(value = "v_device_state_daily", schema = "dfs_metrics")
public class DeviceConsumptionPeriodDailyView {

    @MetricsColumn(comment = "记录日期", filedDefine = FieldDefine.TIME_DIMENSION, timeEnum = TimeDimension.DAY)
    @TableField("record_date")
    private Date recordDate;

    @MetricsColumn(comment = "最后更新时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("time")
    private Date time;

    @MetricsColumn(comment = "设备id", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("device_id")
    private Integer deviceId;

    @MetricsColumn(comment = "设备名称", filedDefine = FieldDefine.DIMENSION)
    @TableField("device_name")
    private String deviceName;

    @MetricsColumn(comment = "工位运行时长（分钟）", filedDefine = FieldDefine.TARGET)
    @TableField("running")
    private Integer running;

    @MetricsColumn(comment = "产线暂停时长（分钟）", filedDefine = FieldDefine.TARGET)
    @TableField("pause")
    private Integer pause;

    @MetricsColumn(comment = "产线停止时长（分钟）", filedDefine = FieldDefine.TARGET)
    @TableField("stop")
    private Integer stop;

    @MetricsColumn(comment = "故障次数", filedDefine = FieldDefine.TARGET)
    @TableField("fault_quantity")
    private Integer faultQuantity;



}