package com.yelink.dfs.entity.energy.manage;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;


/**
 * 通用的 班次能耗类
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public abstract class BaseDeviceShiftConsumptionEntity<T extends BaseDeviceShiftConsumptionEntity<T>> extends Model<T>{


    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 设备id
     */
    @TableField(value = "device_id")
    private Integer deviceId;

    /**
     * 设备编号
     */
    @TableField(value = "device_code")
    private String deviceCode;

    /**
     * 设备名称
     */
    @TableField(value = "device_name")
    private String deviceName;

    /**
     * 班次id
     */
    @TableField(value = "shift_id")
    private Integer shiftId;

    /**
     * 班次开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "shift_start_time")
    private Date shiftStartTime;

    /**
     * 班次结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "shift_end_time")
    private Date shiftEndTime;

    /**
     * 班次开始能耗
     */
    @TableField(value = "shift_start_consumption")
    private Double shiftStartConsumption;

    /**
     * 班次结束能耗
     */
    @TableField(value = "shift_end_consumption")
    private Double shiftEndConsumption;

    /**
     * 能耗
     */
    @TableField(value = "consumption")
    private Double consumption;

    /**
     * 日期
     */
    @TableField(value = "record_date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
