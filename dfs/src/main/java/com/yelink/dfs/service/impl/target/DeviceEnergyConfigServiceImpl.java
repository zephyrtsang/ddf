package com.yelink.dfs.service.impl.target;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.sensor.SensorParamEnum;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.target.DeviceEnergyConfigEntity;
import com.yelink.dfs.mapper.target.DeviceEnergyConfigMapper;
import com.yelink.dfs.service.target.DeviceEnergyConfigService;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.concurrent.TimeUnit;


/**
 * @Description: DeviceEnergyConfigServiceImpl
 * @Author: zengzhengfu
 * @Date: 2022/11/14
 */
@Service
@AllArgsConstructor
public class DeviceEnergyConfigServiceImpl extends ServiceImpl<DeviceEnergyConfigMapper, DeviceEnergyConfigEntity> implements DeviceEnergyConfigService {

    private RedisTemplate redisTemplate;
    public static final String TYPE_ENERGY = "energy";
    public static final String TYPE_GAS = "gas";
    public static final String TYPE_WATER = "water";
    public static final String TYPE_CARBON = "carbon";

    @Override
    public String getEnergyConsumptionTargetName(DeviceEntity entity) {
        //缓存中获取
        String key = RedisKeyPrefix.getDeviceEnergyConfigKey(entity.getModelId());
        String targetName = (String)redisTemplate.opsForValue().get(key);

        if (StringUtils.isBlank(targetName)) {
            //默认为ept
            targetName = SensorParamEnum.WRISTBAND_EPT.getEname().toLowerCase();
            //数据库中获取
            List<DeviceEnergyConfigEntity> list = this.lambdaQuery()
                    .eq(DeviceEnergyConfigEntity::getModelId, entity.getModelId())
                    .eq(DeviceEnergyConfigEntity::getType, TYPE_ENERGY)
                    .list();
            if (!CollectionUtils.isEmpty(list)) {
                DeviceEnergyConfigEntity configEntity = list.get(0);
                targetName = configEntity.getTargetName();
            }

            redisTemplate.opsForValue().set(key, targetName, 10, TimeUnit.MINUTES);
        }

        return targetName;
    }

    @Override
    public String getGasConsumptionTargetName(DeviceEntity entity) {
        return getConsumptionTargetName(entity, TYPE_GAS);
    }

    @Override
    public String getWaterConsumptionTargetName(DeviceEntity entity) {
        return getConsumptionTargetName(entity, TYPE_WATER);
    }

    @Override
    public String getCarbonConsumptionTargetName(DeviceEntity entity) {
        return getConsumptionTargetName(entity, TYPE_CARBON);
    }

    public String getConsumptionTargetName(DeviceEntity entity, String type) {
        //缓存中获取
        String key = RedisKeyPrefix.getDeviceConsumptionConfigKey(entity.getModelId(), type);
        String targetName = (String)redisTemplate.opsForValue().get(key);

        if (StringUtils.isBlank(targetName)) {
            //数据库中获取
            List<DeviceEnergyConfigEntity> list = this.lambdaQuery()
                    .eq(DeviceEnergyConfigEntity::getType, type)
                    .eq(DeviceEnergyConfigEntity::getModelId, entity.getModelId())
                    .list();
            if (!CollectionUtils.isEmpty(list)) {
                DeviceEnergyConfigEntity configEntity = list.get(0);
                targetName = configEntity.getTargetName();
                redisTemplate.opsForValue().set(key, targetName, 10, TimeUnit.MINUTES);
            }
        }

        return targetName;
    }
}
