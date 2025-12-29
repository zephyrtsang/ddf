package com.yelink.dfs.service.impl.target.device.yangzj;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.iot.IotJobEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.mapper.device.DeviceMapper;
import com.yelink.dfs.mapper.device.DeviceSensorMapper;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.iot.IotJobService;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.dfscommon.utils.PathUtils;
import com.yelink.inner.common.IotService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Date;
import java.util.List;

/**
 * @author zhaungwq
 * @description: ACX160洗瓶机
 * @time 2021/7/14 20:08
 */
@Slf4j
@AllArgsConstructor
@Service(MethodConst.ACX_BOTTLE_WASHER_SPEED_AUTO_COLLECT)
@ConditionalOnProperty(value = "factory", havingValue = "yzj", matchIfMissing = true)
public class BottleWasherACX160Impl implements MethodService {

    private DeviceMapper deviceMapper;
    private DeviceSensorMapper deviceSensorMapper;
    private CommonService commonService;
    private IotService iotService;
    private WorkPropertise workPropertise;
    private IotJobService iotJobService;

    @Async
    @Override
    public void deal(TargetModelEntity targetModel) {
        log.debug("acxBottleWasherSpeedAutoCollect");
        //拿到对应模块下的所有设备
        QueryWrapper<DeviceEntity> qw = new QueryWrapper<>();
        qw.lambda().eq(DeviceEntity::getModelId, targetModel.getModelId());
        List<DeviceEntity> list = deviceMapper.selectList(qw);
        // 获取token
        try {
            String token = iotService.getToken();
            for (DeviceEntity entity : list) {
                dealDeviceCurrent(entity, token);
            }
        }catch (Exception e){
            log.error("获取iot的token失败",e);
        }

    }

    /**
     * 将设备记录数据插入各个指标记录表
     *
     * @param entity
     */
    private void dealDeviceCurrent(DeviceEntity entity, String token) {

        // 查到设备关联的采集设备
        List<SensorEntity> sensorEntities = deviceSensorMapper.getSensorByDeviceId(entity.getDeviceId());
        for (SensorEntity sensorEntity : sensorEntities) {
            if (SensorTypeCodeEnum.BOTTLE_WASHING_MACHINE_ACX160.getCode() == sensorEntity.getSensorType()) {
                // 在IOT平台上创建IOT设备，必须先创建设备，否则创建不了指标和告警任务，产品名称相同则不重复创建
                iotService.addIotDeviceData(token, workPropertise.getBottleWashingMachineACX160(), sensorEntity.getEui());
                try {
                    // 每个采集器对应创建各自的任务
                    // 创建洗瓶机任务
                    addTask(token, sensorEntity.getEui());
                } catch (IOException e) {
                    log.error("ACX160创建任务失败", e);
                }

                String key = RedisKeyPrefix.DEVICE_SENSOR_VALUE + sensorEntity.getEui() + "_" + entity.getDeviceId();
                //处理指标
                commonService.dealTarget(entity, key);
                break;
            }
        }
    }

    private void addTask(String token, String eui) throws IOException {
        // 判断是否存在任务
        LambdaQueryWrapper<IotJobEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(IotJobEntity::getDeviceCode, eui);
        IotJobEntity job = iotJobService.getOne(wrapper);
        if (job == null) {
            // 创建灌装机任务
            Integer jobId = iotService.addTask(100, eui, workPropertise.getBottleWashingMachineACX160(),
                    PathUtils.getAbsolutePath(this.getClass()) + "/iot/washingACX1602.json", token, "", "");
            if (jobId != null) {
                IotJobEntity jobEntity = IotJobEntity.builder()
                        .jobId(jobId)
                        .deviceCode(eui)
                        .createTime(new Date())
                        .build();
                iotJobService.save(jobEntity);
            }
        }
    }
}
