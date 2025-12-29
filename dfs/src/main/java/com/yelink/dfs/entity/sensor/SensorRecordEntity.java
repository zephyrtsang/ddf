package com.yelink.dfs.entity.sensor;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:16
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_sensor_record")
public class SensorRecordEntity extends Model<SensorRecordEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @Schema(description = "id")
    @TableId(value = "sensor_record_id", type = IdType.AUTO)
    private Integer sensorRecordId;

    /**
     * 传感器eui
     */
    @Schema(description = "传感器eui")
    @TableField(value = "eui")
    private String eui;

    /**
     * 传感器eui名字
     */
    @Schema(description = "传感器eui名字")
    @TableField(exist = false)
    private String euiName;

    /**
     * 接收时间
     */
    @Schema(description = "接收时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 生产线id
     */
    @Schema(description = "生产线id")
    @TableField(value = "production_line_id")
    private Integer productionLineId;

    /**
     * 产线名称
     */
    @Schema(description = "产线名称")
    @TableField(value = "production_line_name")
    private String productionLineName;

    /**
     * 计划id
     */
    @Schema(description = "计划id")
    @TableField(value = "schedule_id")
    private Integer scheduleId;

    /**
     * 计划名称
     */
    @Schema(description = "计划名称")
    @TableField(value = "schedule_name")
    private String scheduleName;

    /**
     * 员工账号
     */
    @Schema(description = "员工账号")
    @TableField(value = "user_name")
    private String userName;

    /**
     * 员工姓名
     */
    @Schema(description = "员工姓名")
    @TableField(value = "nick_name")
    private String nickName;

    /**
     * 设施id
     */
    @Schema(description = "设施id")
    @TableField(value = "fid")
    private Integer fid;

    /**
     * 设施名称
     */
    @Schema(description = "设施名称")
    @TableField(value = "fname")
    private String fname;

    /**
     * 数据 json格式
     */
    @Schema(description = "数据 json格式")
    @TableField(value = "sensor_value")
    private String sensorValue;

    /**
     * 事件码
     */
    @Schema(description = "事件码")
    @TableField(value = "message_code")
    private String messageCode;

    /**
     * 事件码中文
     */
    @Schema(description = "事件码中文")
    @TableField(value = "message_code_name")
    private String messageCodeName;

    /**
     * 数据描述
     */
    @Schema(description = "数据描述")
    @TableField(value = "des")
    private String des;

    /**
     * 初始上报数据
     */
    @Schema(description = "初始上报数据")
    @TableField(value = "init_sensor_value")
    private String initSensorValue;

    @Override
    public Serializable pkVal() {
        return this.sensorRecordId;
    }

}
