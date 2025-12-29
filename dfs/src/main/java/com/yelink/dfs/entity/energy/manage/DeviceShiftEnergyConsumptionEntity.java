package com.yelink.dfs.entity.energy.manage;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * @author zhuangweiqin
 * @Date 2021-08-26 21:44
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
@TableName("dfs_device_shift_energy_consumption")
public class DeviceShiftEnergyConsumptionEntity extends BaseDeviceShiftConsumptionEntity<DeviceShiftEnergyConsumptionEntity> {

}
