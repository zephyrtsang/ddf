package com.yelink.dfs.entity.energy.manage;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;


/**
 * 班次耗水表
 * @author shiqidi
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
@TableName("dfs_device_shift_water_consumption")
public class DeviceShiftWaterConsumptionEntity extends BaseDeviceShiftConsumptionEntity<DeviceShiftWaterConsumptionEntity> {


}
