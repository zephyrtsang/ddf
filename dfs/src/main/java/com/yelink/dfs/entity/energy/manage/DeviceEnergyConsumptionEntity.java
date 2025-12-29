package com.yelink.dfs.entity.energy.manage;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.Date;

/**
 * @author zhuangweiqin
 * @Date 2021-08-26 21:44
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
@TableName("dfs_device_energy_consumption")
public class DeviceEnergyConsumptionEntity extends BaseDeviceConsumptionEntity<DeviceEnergyConsumptionEntity> {

	/**
	 * 时间，兼容设备大屏
	 */
	@Schema(description = "时间")
	@TableField(value = "time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date time;

	/**
	 * batch，兼容设备大屏
	 */
	@TableField(value = "batch")
	private String batch;

	/**
	 * 预测电费：尖峰平谷的各时间段的耗电量  乘以 各时间段的（电能量电费+输配电费）
	 */
	@Schema(description = "预测电费")
	@TableField(exist = false)
	private Double forecastElectricity;


}
