package com.yelink.dfs.service.energy.manage;

import com.yelink.dfs.entity.energy.manage.DeviceCarbonConsumptionEntity;
import com.yelink.dfs.entity.target.dto.BatchAndTargetValDTO;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-08-26 21:44
 */
public interface DeviceCarbonConsumptionService extends BaseDeviceConsumptionService<DeviceCarbonConsumptionEntity> {


    BatchAndTargetValDTO carbonDayList(String deviceIds, String startDate, String endDate);
}
