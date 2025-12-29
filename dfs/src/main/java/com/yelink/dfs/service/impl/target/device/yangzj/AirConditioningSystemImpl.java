package com.yelink.dfs.service.impl.target.device.yangzj;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.iot.IotJobEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.mapper.device.DeviceMapper;
import com.yelink.dfs.mapper.device.DeviceSensorMapper;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.iot.IotJobService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.dfscommon.utils.PathUtils;
import com.yelink.inner.common.IotService;
import com.yelink.inner.constant.iot.IotConstant;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

/**
 * @author zhuangwq
 * @description: 空调系统指标生成
 * @time 2021/7/13 20:56
 */
@Slf4j
@AllArgsConstructor
@Service(MethodConst.RAW_MATERIALS_ROOM_HUMIDITY_AUTO_COLLECT)
@ConditionalOnProperty(value = "factory", havingValue = "yzj", matchIfMissing = true)
public class AirConditioningSystemImpl implements MethodService {

    private DeviceMapper deviceMapper;
    private DeviceSensorMapper deviceSensorMapper;
    private CommonService commonService;
    private IotService iotService;
    private WorkPropertise workPropertise;
    private IotJobService iotJobService;
    private ModelService modelService;

    @Async
    @Override
    public void deal(TargetModelEntity targetModel) {
        log.debug("dewPointTemperature11AutoCollect开始");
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
        // 获取设备模型编码
        LambdaQueryWrapper<ModelEntity> modelWrapper = new LambdaQueryWrapper<>();
        modelWrapper.eq(ModelEntity::getId, entity.getModelId());
        ModelEntity modelEntity = modelService.getOne(modelWrapper);
        // 查到设备关联的采集设备
        List<SensorEntity> sensorEntities = deviceSensorMapper.getSensorByDeviceId(entity.getDeviceId());
        for (SensorEntity sensorEntity : sensorEntities) {
            // 在IOT平台上创建IOT采集器，必须先创建采集器，否则创建不了指标和告警任务，产品名称相同则不重复创建
            iotService.addIotDeviceData(token, workPropertise.getAirConditioningSystem(), sensorEntity.getEui());
            try {
                // 每个采集器对应创建各自的任务
                // 创建空调系统任务
                addTask(sensorEntity, token, modelEntity);
            } catch (IOException e) {
                log.error("",e);
            }
            if (sensorEntity.getSensorType().equals(SensorTypeCodeEnum.AIR_CONDITIONING_SYSTEM.getCode())) {
                String key = RedisKeyPrefix.DEVICE_SENSOR_VALUE + sensorEntity.getEui() + "_" + entity.getDeviceId();
                //处理指标
                commonService.dealTarget(entity, key);
            }
        }
    }

    private void addTask(SensorEntity sensorEntity, String token, ModelEntity modelEntity) throws IOException {
        // 判断是否存在任务
        LambdaQueryWrapper<IotJobEntity> airSys121Wrapper = new LambdaQueryWrapper<>();
        airSys121Wrapper.eq(IotJobEntity::getModelCode, modelEntity.getCode())
                .eq(IotJobEntity::getJobCode, IotConstant.AIR_CONDITION_SYSTEM_TARGET_121);
        IotJobEntity airSys121Job = iotJobService.getOne(airSys121Wrapper);
        if (airSys121Job == null) {
            // 创建空调系统任务
            Integer waterSysId = iotService.addTask(100, sensorEntity.getEui(), workPropertise.getAirConditioningSystem(), PathUtils.getAbsolutePath(this.getClass()) + "/iot/airConditioningSystem121.json", token, "", "");
            if (waterSysId != null) {
                IotJobEntity jobEntity = IotJobEntity.builder()
                        .modelCode(modelEntity.getCode())
                        .jobCode(IotConstant.AIR_CONDITION_SYSTEM_TARGET_121)
                        .jobId(waterSysId)
                        .build();
                iotJobService.save(jobEntity);
                // 当创建完一个任务时，直接返回，不执行后续代码，目的为了一个采集器对应一个任务
                return;
            }
        }
        LambdaQueryWrapper<IotJobEntity> airSys11Wrapper = new LambdaQueryWrapper<>();
        airSys11Wrapper.eq(IotJobEntity::getModelCode, modelEntity.getCode())
                .eq(IotJobEntity::getJobCode, IotConstant.AIR_CONDITION_SYSTEM_TARGET_11);
        IotJobEntity airSys11Job = iotJobService.getOne(airSys11Wrapper);
        if (airSys11Job == null) {
            // 创建空调系统任务
            Integer waterSysId = iotService.addTask(100, sensorEntity.getEui(), workPropertise.getAirConditioningSystem(), PathUtils.getAbsolutePath(this.getClass()) + "/iot/airConditioningSystem11.json", token, "", "");
            if (waterSysId != null) {
                IotJobEntity jobEntity = IotJobEntity.builder()
                        .modelCode(modelEntity.getCode())
                        .jobCode(IotConstant.AIR_CONDITION_SYSTEM_TARGET_11)
                        .jobId(waterSysId)
                        .build();
                iotJobService.save(jobEntity);
                // 当创建完一个任务时，直接返回，不执行后续代码，目的为了一个采集器对应一个任务
                return;
            }
        }
        LambdaQueryWrapper<IotJobEntity> airSys124Wrapper = new LambdaQueryWrapper<>();
        airSys124Wrapper.eq(IotJobEntity::getModelCode, modelEntity.getCode())
                .eq(IotJobEntity::getJobCode, IotConstant.AIR_CONDITION_SYSTEM_TARGET_124);
        IotJobEntity airSys124Job = iotJobService.getOne(airSys124Wrapper);
        if (airSys124Job == null) {
            // 创建空调系统任务
            Integer waterSysId = iotService.addTask(100, sensorEntity.getEui(), workPropertise.getAirConditioningSystem(), PathUtils.getAbsolutePath(this.getClass()) + "/iot/airConditioningSystem124.json",token, "", "");
            if (waterSysId != null) {
                IotJobEntity jobEntity = IotJobEntity.builder()
                        .modelCode(modelEntity.getCode())
                        .jobCode(IotConstant.AIR_CONDITION_SYSTEM_TARGET_124)
                        .jobId(waterSysId)
                        .build();
                iotJobService.save(jobEntity);
                // 当创建完一个任务时，直接返回，不执行后续代码，目的为了一个采集器对应一个任务
            }
        }
    }
}
