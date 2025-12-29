package com.yelink.dfs.entity.energy.manage;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2023/2/16
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
@TableName("dfs_device_shift_gas_consumption")
public class DeviceShiftGasConsumptionEntity extends BaseDeviceShiftConsumptionEntity<DeviceShiftGasConsumptionEntity> {


}
