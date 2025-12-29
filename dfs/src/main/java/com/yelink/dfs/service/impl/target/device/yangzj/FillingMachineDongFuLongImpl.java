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
import com.yelink.inner.constant.iot.IotConstant;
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
 * @description: 东富龙灌装机
 * @time 2021/7/14 20:08
 */
@Slf4j
@AllArgsConstructor
@Service(MethodConst.NUMBER_SUM_AUTO_COLLECT)
@ConditionalOnProperty(value = "factory", havingValue = "yzj", matchIfMissing = true)
public class FillingMachineDongFuLongImpl implements MethodService {

    private DeviceMapper deviceMapper;
    private DeviceSensorMapper deviceSensorMapper;
    private CommonService commonService;
    private IotService iotService;
    private WorkPropertise workPropertise;
    private IotJobService iotJobService;

    @Async
    @Override
    public void deal(TargetModelEntity targetModel) {
        log.debug("numberSumAutoCollect开始");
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
            if (sensorEntity.getSensorType().equals(SensorTypeCodeEnum.FILLING_MACHINE_DONG_FU_LONG.getCode())) {

                // 在IOT平台上创建IOT设备，必须先创建设备，否则创建不了指标和告警任务，产品名称相同则不重复创建
                iotService.addIotDeviceData(token, workPropertise.getFillingMachineDongFuLong(), sensorEntity.getEui());
                try {
                    // 每个采集器对应创建各自的任务
                    // 创建灌装机任务
                    addTask(token, sensorEntity.getEui());
                } catch (IOException e) {
                    log.error("创建灌装机iot任务异常：", e);
                }
                //处理指标
                String historyKey = RedisKeyPrefix.DEVICE_SENSOR_VALUE + "_" + IotConstant.FILLING_MACHINE_DONG_FU_LONG_HISTORY + "_" + sensorEntity.getEui();
                commonService.dealTarget(entity, historyKey);
                String recipeKey = RedisKeyPrefix.DEVICE_SENSOR_VALUE + "_" + IotConstant.FILLING_MACHINE_DONG_FU_LONG_RECIPE + "_" + sensorEntity.getEui();
                commonService.dealTarget(entity, recipeKey);
            }
        }
    }

    private void addTask(String token, String eui) throws IOException {
        Date now = new Date();
        // 判断是否存在任务
        LambdaQueryWrapper<IotJobEntity> historyJobWrapper = new LambdaQueryWrapper<>();
        historyJobWrapper.eq(IotJobEntity::getModelCode, eui)
                .eq(IotJobEntity::getJobCode, IotConstant.FILLING_MACHINE_DONG_FU_LONG_HISTORY);
        IotJobEntity historyJob = iotJobService.getOne(historyJobWrapper);
        if (historyJob == null) {

            // 创建灌装机任务
            Integer historyJobId = iotService.addTask(100, eui, workPropertise.getFillingMachineDongFuLong(), PathUtils.getAbsolutePath(this.getClass()) + "/iot/fillingHistory.json", token, "", "");
            if (historyJobId != null) {
                IotJobEntity jobEntity = IotJobEntity.builder()
                        .modelCode(eui)
                        .jobCode(IotConstant.FILLING_MACHINE_DONG_FU_LONG_HISTORY)
                        .jobId(historyJobId)
                        .createTime(now)
                        .build();
                iotJobService.save(jobEntity);
            }
        }
        LambdaQueryWrapper<IotJobEntity> recipeJobWrapper = new LambdaQueryWrapper<>();
        recipeJobWrapper.eq(IotJobEntity::getModelCode, eui)
                .eq(IotJobEntity::getJobCode, IotConstant.FILLING_MACHINE_DONG_FU_LONG_RECIPE);
        IotJobEntity recipeJob = iotJobService.getOne(recipeJobWrapper);
        if (recipeJob == null) {
            // 创建灌装机任务
            Integer recipeJobId = iotService.addTask(100, eui, workPropertise.getFillingMachineDongFuLong(), PathUtils.getAbsolutePath(this.getClass()) + "/iot/fillingRecipe.json", token, "", "");
            if (recipeJobId != null) {
                IotJobEntity jobEntity = IotJobEntity.builder()
                        .modelCode(eui)
                        .jobCode(IotConstant.FILLING_MACHINE_DONG_FU_LONG_RECIPE)
                        .jobId(recipeJobId)
                        .createTime(now)
                        .build();
                iotJobService.save(jobEntity);
            }
        }

        LambdaQueryWrapper<IotJobEntity> alarmJobWrapper = new LambdaQueryWrapper<>();
        alarmJobWrapper.eq(IotJobEntity::getModelCode, eui)
                .eq(IotJobEntity::getJobCode, IotConstant.FILLING_MACHINE_DONG_FU_LONG_ALARM);
        IotJobEntity alarmJob = iotJobService.getOne(alarmJobWrapper);
        if (alarmJob == null) {
            Integer alarmJobId = iotService.addTask(100, eui, workPropertise.getFillingMachineDongFuLong(), PathUtils.getAbsolutePath(this.getClass()) + "/iot/fillingAlarm.json", token, "", "");
            if (alarmJobId != null) {
                // 创建灌装机任务
                IotJobEntity jobEntity = IotJobEntity.builder()
                        .modelCode(eui)
                        .jobCode(IotConstant.FILLING_MACHINE_DONG_FU_LONG_ALARM)
                        .jobId(alarmJobId)
                        .createTime(now)
                        .build();
                iotJobService.save(jobEntity);
            }
        }
    }
}
