package com.yelink.dfs.service.impl.energy.manage;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.energy.manage.DeviceTimePeriodEnergyConsumptionEntity;
import com.yelink.dfs.mapper.energy.manage.DeviceTimePeriodEnergyConsumptionMapper;
import com.yelink.dfs.service.energy.manage.DeviceTimePeriodEnergyConsumptionService;
import org.springframework.stereotype.Service;

/**
 * 设备每天按时段能耗表(DfsDeviceTimePeriodEnergyConsumption)表服务实现类
 *
 * @author makejava
 * @since 2022-07-07 13:00:25
 */
@Service("deviceTimePeriodEnergyConsumptionService")
public class DeviceTimePeriodEnergyConsumptionServiceImpl extends ServiceImpl<DeviceTimePeriodEnergyConsumptionMapper, DeviceTimePeriodEnergyConsumptionEntity> implements DeviceTimePeriodEnergyConsumptionService {

    @Override
    public void saveOrUpdateRecord(DeviceTimePeriodEnergyConsumptionEntity record) {
        this.getBaseMapper().saveOrUpdateRecord(record);
    }
}

