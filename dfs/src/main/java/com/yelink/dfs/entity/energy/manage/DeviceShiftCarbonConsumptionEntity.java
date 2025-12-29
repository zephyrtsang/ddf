
package com.yelink.dfs.entity.energy.manage;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;


/**
 * 班次碳排放
 * @author shiqidi
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
@TableName("dfs_device_shift_carbon_consumption")
public class DeviceShiftCarbonConsumptionEntity extends BaseDeviceShiftConsumptionEntity<DeviceShiftCarbonConsumptionEntity> {


}
