package com.yelink.dfs.entity.energy.manage;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 设备每天按时段能耗表(DfsDeviceTimePeriodEnergyConsumption)表
 *
 * @author makejava
 * @since 2022-07-07 12:24:41
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("dfs_device_time_period_energy_consumption")
public class DeviceTimePeriodEnergyConsumptionEntity extends Model<DeviceTimePeriodEnergyConsumptionEntity> {
    private static final long serialVersionUID = -80675804059842916L;

    @TableId("id")
    private Integer id;
    /**
     * 设备id
     */
    @TableField("device_id")
    private Integer deviceId;
    /**
     * 设备编号
     */
    @TableField("device_code")
    private String deviceCode;
    /**
     * 传感器eui
     */
    @TableField("eui")
    private String eui;
    /**
     * 能耗,kwh
     */
    @TableField("consumption")
    private Double consumption;
    /**
     * 时段名称类型，尖0、峰1、平2、谷3
     */
    @TableField("name_type")
    private Integer nameType;
    /**
     * 日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @TableField("record_date")
    private Date recordDate;

}
