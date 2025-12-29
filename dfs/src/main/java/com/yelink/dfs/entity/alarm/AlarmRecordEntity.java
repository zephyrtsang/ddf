package com.yelink.dfs.entity.alarm;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:09
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_alarm_record")
public class AlarmRecordEntity extends Model<AlarmRecordEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 告警记录id
     */
    @TableId(value = "alarm_record_id", type = IdType.AUTO)
    private Integer alarmRecordId;

    /**
     * 聚合告警的id---alarm的id
     */
    @TableField(value = "alarm_id")
    private Integer alarmId;

    /**
     * 设备编码
     */
    @TableField(value = "eui")
    private String eui;

    /**
     * 告警数据_json格式
     */
    @TableField(value = "alarm_value")
    private String alarmValue;

    /**
     * 告警时间
     */
    @TableField(value = "alarm_time")
    private Date alarmTime;

    /**
     * 告警真实时间（不显示）:可理解为告警上报到物联平台的时间
     */
    @TableField(value = "alarm_report_time")
    private Date alarmReportTime;

    /**
     * 告警状态码/alarm_code
     */
    @TableField(value = "alarm_type_number")
    private String alarmTypeNumber;

    /**
     * 告警类型:火灾、告警、离线、故障、测试
     */
    @TableField(value = "alarm_type_name")
    private String alarmTypeName;

    /**
     * 告警级别
     */
    @TableField(value = "alarm_level")
    private String alarmLevel;

    /**
     * 告警级别
     */
    @TableField(value = "alarm_level_name")
    private String alarmLevelName;

    /**
     * 告警建议
     */
    @TableField(value = "alarm_advice")
    private String alarmAdvice;

    /**
     * 告警建议描述
     */
    @TableField(value = "alarm_advice_des")
    private String alarmAdviceDes;

    @Override
    public Serializable pkVal() {
        return this.alarmRecordId;
    }

}
