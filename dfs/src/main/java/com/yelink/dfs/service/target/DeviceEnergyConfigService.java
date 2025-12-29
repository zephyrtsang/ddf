package com.yelink.dfs.service.target;


import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.target.DeviceEnergyConfigEntity;

/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/11/14
 */
public interface DeviceEnergyConfigService extends IService<DeviceEnergyConfigEntity> {

    /**
     * 获取配置有功电能指标名
     *
     * @param entity
     * @return
     */
    String getEnergyConsumptionTargetName(DeviceEntity entity);

    /**
     * 获取配置累计用气量指标名
     *
     * @param entity
     * @return
     */
    String getGasConsumptionTargetName(DeviceEntity entity);
    String getWaterConsumptionTargetName(DeviceEntity entity);
    String getCarbonConsumptionTargetName(DeviceEntity entity);
}
