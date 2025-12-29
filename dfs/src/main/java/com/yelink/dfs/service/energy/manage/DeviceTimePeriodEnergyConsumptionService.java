package com.yelink.dfs.service.energy.manage;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.energy.manage.DeviceTimePeriodEnergyConsumptionEntity;

/**
 * 设备每天按时段能耗表(DfsDeviceTimePeriodEnergyConsumption)表服务接口
 *
 * @author makejava
 * @since 2022-07-07 13:00:22
 */
public interface DeviceTimePeriodEnergyConsumptionService extends IService<DeviceTimePeriodEnergyConsumptionEntity> {

    /**
     * 保存一条 设备每天按时段能耗 记录
     * 当天 对应的尖、峰、平、谷类型的记录已存在,就在此基础上累加, 如果不存在就插入一条新记录
     *
     * @param build1
     */
    void saveOrUpdateRecord(DeviceTimePeriodEnergyConsumptionEntity build1);
}

