package com.yelink.dfs.service.energy.manage;

import com.yelink.dfs.entity.energy.manage.DeviceEnergyConsumptionConstantEntity;
import com.yelink.dfscommon.dto.ShiftEnergyConsumptionDTO;

import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/6/15
 */
public interface DeviceEnergyConsumptionConstantService extends BaseDeviceConsumptionConstantService<DeviceEnergyConsumptionConstantEntity> {

    /**
     * 班次能耗
     *
     * @param dateList
     * @param deviceIdList
     * @return
     */
    List<ShiftEnergyConsumptionDTO> getShiftConsumption(List<Long> dateList, List<Integer> deviceIdList);

}
