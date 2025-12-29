package com.yelink.dfs.entity.sensor;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author zengzhengfu
 * @Date 2021-02-22 17:29
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_sensor_alarm_config")
public class SensorAlarmConfigEntity extends Model<SensorAlarmConfigEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 设备号
     */
    @Schema(description = "设备号")
    @TableField(value = "eui")
    private String eui;

    /**
     * 设备类型
     */
    @Schema(description = "设备类型")
    @TableField(value = "sensor_type")
    private Integer sensorType;

    /**
     * 告警类型
     */
    @Schema(description = "告警类型")
    @TableField(value = "alarm_type")
    private String alarmType;

    /**
     * 告警级别
     */
    @Schema(description = "告警级别")
    @TableField(value = "alarm_level")
    private String alarmLevel;

    /**
     * 告警描述
     */
    @Schema(description = "告警描述")
    @TableField(value = "alarm_des")
    private String alarmDes;

    /**
     * 修复建议
     */
    @Schema(description = "修复建议")
    @TableField(value = "alarm_advice")
    private String alarmAdvice;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

    @Schema(description = "告警类型名称")
    @TableField(exist = false)
    private String alarmTypeName;

    @Schema(description = "告警级别名称")
    @TableField(exist = false)
    private String alarmLevelName;

    @Schema(description = "描述")
    @TableField(exist = false)
    private String alarmAdviceDes;

}
