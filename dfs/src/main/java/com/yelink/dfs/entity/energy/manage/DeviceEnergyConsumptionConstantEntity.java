package com.yelink.dfs.entity.energy.manage;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/5/30
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
@TableName("dfs_device_energy_constant_consumption")
public class DeviceEnergyConsumptionConstantEntity extends BaseDeviceConsumptionConstantEntity<DeviceEnergyConsumptionConstantEntity> {

}
