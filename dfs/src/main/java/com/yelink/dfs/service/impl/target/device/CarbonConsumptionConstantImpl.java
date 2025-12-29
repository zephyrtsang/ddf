package com.yelink.dfs.service.impl.target.device;

import com.alibaba.fastjson.JSON;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.constant.target.TargetConst;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.energy.manage.DeviceCarbonConsumptionConstantEntity;
import com.yelink.dfs.entity.energy.manage.DeviceCarbonConsumptionEntity;
import com.yelink.dfs.entity.shift.ShiftDTO;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.mapper.energy.manage.DeviceCarbonConsumptionConstantMapper;
import com.yelink.dfs.service.energy.manage.DeviceCarbonConsumptionService;
import com.yelink.dfs.service.energy.manage.DeviceShiftWaterConsumptionService;
import com.yelink.dfs.service.target.DeviceEnergyConfigService;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.Date;

/**
 * 每天实时用水能耗(首班时间算起)
 * @author shiqidi
 */
@Slf4j
@Service(MethodConst.DAILY_CARBON_CONSUMPTION_CONSTANT_AUTO_COLLECT)
public class CarbonConsumptionConstantImpl extends BaseConsumptionConstantImpl {
    @Resource
    private RedisTemplate<String, String> redisTemplate;
    @Resource
    private DeviceCarbonConsumptionConstantMapper deviceCarbonConsumptionConstantMapper;
    @Resource
    private DeviceCarbonConsumptionService deviceCarbonConsumptionService;
    @Resource
    private DeviceEnergyConfigService deviceEnergyConfigService;
    @Resource
    private DeviceShiftWaterConsumptionService deviceShiftWaterConsumptionService;

    @Async
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deal(TargetModelEntity targetModel) {
        super.dealFromBeginTime(targetModel);
    }

    @Override
    public String originTargetName() {
        return TargetConst.DAILY_CARBON_CONSUMPTION;
    }

    @Override
    public void dealTarget(DeviceEntity entity, ShiftDTO shift, Date now, Date recordDate, CalIncrement calIncrement) {
        Integer deviceId = entity.getDeviceId();
        String deviceCode = entity.getDeviceCode();
        String deviceName = entity.getDeviceName();


        // 不为空，则是假数据
        if(calIncrement == null) {
            String targetName = deviceEnergyConfigService.getCarbonConsumptionTargetName(entity);
            if (StringUtils.isBlank(targetName)) {
                return;
            }
            //最新的能耗
            calIncrement = super.calIncrement(deviceId, targetName);
            //处理班次能耗
            if (shift != null) {
                deviceShiftWaterConsumptionService.dealShiftConsumption(deviceId, deviceCode, deviceName, targetName, calIncrement.getCurrentVal(), shift);
            }
        }
        Double increment = calIncrement.getIncrement();
        Double currentVal = calIncrement.getCurrentVal();

        //查出数据库今日能耗
        DeviceCarbonConsumptionEntity one = deviceCarbonConsumptionService.lambdaQuery()
                .eq(DeviceCarbonConsumptionEntity::getDeviceId, deviceId)
                .eq(DeviceCarbonConsumptionEntity::getRecordDate, recordDate).one();
        if (one != null) {
            //更新每天能耗表
            one.setConsumption(one.getConsumption() + increment);
            one.setEndTime(now);
            one.setEndConsumption(currentVal);
            deviceCarbonConsumptionService.updateById(one);
        } else {
            one = new DeviceCarbonConsumptionEntity();
            one.setDeviceId(entity.getDeviceId());
            one.setDeviceCode(entity.getDeviceCode());
            one.setDeviceName(entity.getDeviceName());
            one.setConsumption(increment);
            one.setRecordDate(recordDate);
            one.setStartTime(now);
            one.setStartConsumption(currentVal);
            deviceCarbonConsumptionService.save(one);
        }


        // 实时能耗
        Double consumption = one.getConsumption();
        DeviceCarbonConsumptionConstantEntity build = new DeviceCarbonConsumptionConstantEntity();
        build.setDeviceId(deviceId);
        build.setDeviceCode(deviceCode);
        build.setDeviceName(deviceName);
        build.setRecordDate(now);
        build.setConsumption(consumption);
        deviceCarbonConsumptionConstantMapper.insert(build);

        //设置缓存
        String deviceTargetKey = RedisKeyPrefix.getDeviceTargetKey(deviceId, originTargetName());
        IndicatorEntityDTO indicatorEntityDTO = IndicatorEntityDTO.builder()
                .deviceId(deviceId)
                .dataVal(String.valueOf(build.getConsumption()))
                .targetName(originTargetName())
                .time(DateUtil.format(recordDate, DateUtil.DATETIME_FORMAT))
                .build();
        redisTemplate.opsForValue().set(deviceTargetKey, JSON.toJSONString(indicatorEntityDTO));
    }
}
