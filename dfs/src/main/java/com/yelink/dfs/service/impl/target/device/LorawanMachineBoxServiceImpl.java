package com.yelink.dfs.service.impl.target.device;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yelink.dfs.constant.sensor.SensorTypeCodeEnum;
import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.entity.device.DeviceCalendarEntity;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceStandbyRateEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceUtilizationRateEntity;
import com.yelink.dfs.mapper.device.DeviceCalendarMapper;
import com.yelink.dfs.mapper.device.DeviceMapper;
import com.yelink.dfs.mapper.device.DeviceSensorMapper;
import com.yelink.dfs.service.device.IndicatorService;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.dfs.service.target.record.RecordDeviceStandbyRateService;
import com.yelink.dfs.service.target.record.RecordDeviceUtilizationRateService;
import com.yelink.dfs.utils.OeeUtil;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.MathUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author xiong
 * @Date 2021/9/13 18:28
 * 奥德机器手环指标对接
 */
@AllArgsConstructor
@Slf4j
@Service(MethodConst.UTILIZATION_RATE_AUTO_COLLECT)
public class LorawanMachineBoxServiceImpl implements MethodService {
    private DeviceMapper deviceMapper;
    private DeviceCalendarMapper calendarMapper;
    private DeviceSensorMapper deviceSensorMapper;
    private IndicatorService indicatorService;
    private RecordDeviceStandbyRateService standbyRateDayService;
    private RecordDeviceUtilizationRateService utilizationRateDayService;


    @Override
    public void deal(TargetModelEntity targetModel) {
        log.debug("utilizationRateAutoCollect开始");
        //拿到对应模块下的所有设备
        QueryWrapper<DeviceEntity> qw = new QueryWrapper<>();
        qw.lambda().eq(DeviceEntity::getModelId, targetModel.getModelId());
        List<DeviceEntity> list = deviceMapper.selectList(qw);
        for (DeviceEntity entity : list) {
            dealDeviceCurrent(entity);
        }


    }

    private void dealDeviceCurrent(DeviceEntity entity) {
        Integer deviceId = entity.getDeviceId();
        // 查到设备关联的采集设备
        List<SensorEntity> sensorEntities = deviceSensorMapper.getSensorByDeviceId(deviceId);
        for (SensorEntity sensorEntity : sensorEntities) {
            if (sensorEntity != null && sensorEntity.getSensorType().equals(SensorTypeCodeEnum.WRISTBAND.getCode())) {
                //计算设备待机率（设备待机率 = 设备生产状态时长/设备计划工作时长<设备日历>）
                //1.设备生产状态时长
                //因为机器手环状态已经通过方法将电流装成状态并保存到device_state表中，而device_run则通过方法讲设备的所有运行状态保存起来
                // 故 则直接可以通过设备id找到所有运行状态的时长(拿当天最新的一条)

                IndicatorEntityDTO entityDTO = indicatorService.getToDayRunRecordList(deviceId);
                //运行时长(实际生产的工作时长)
                double runTime = Double.parseDouble(entityDTO.getDataVal());
                //设备工作时长（设备计划的工作时长）
                List<Double> doubleArrayList = new ArrayList<>();
                Date now = new Date();
                SimpleDateFormat dateFormat = new SimpleDateFormat(DateUtil.DATETIME_FORMAT_ZERO);
                String dateStr = dateFormat.format(now);
                LambdaQueryWrapper<DeviceCalendarEntity> calendarWrapper = new LambdaQueryWrapper<>();
                calendarWrapper.eq(DeviceCalendarEntity::getDeviceId, deviceId)
                        .eq(DeviceCalendarEntity::getCalendarDate, dateStr);
                List<DeviceCalendarEntity> list = calendarMapper.selectList(calendarWrapper);
                for (DeviceCalendarEntity deviceCalendarEntity : list) {
                    Double aDouble = OeeUtil.calculateLoadTimeCommon(deviceCalendarEntity);
                    doubleArrayList.add(aDouble);
                }
                double loadDuration = doubleArrayList.stream().mapToDouble(o -> o).sum();
                double utilizationRate;
                //设备使用率(保留四位小数)
                if (loadDuration >= -0.000001 && loadDuration <= 0.000001) {
                    utilizationRate = 0;
                } else {
                    utilizationRate = MathUtil.round(MathUtil.divideDouble(runTime, loadDuration, 4), 4);
                }
                //设备待机率（保留四位小数）
                double standbyRate = MathUtil.round(1 - utilizationRate, 4);
                standbyRateDayService.save(RecordDeviceStandbyRateEntity.builder()
                        .standbyRate(String.valueOf(standbyRate)).deviceId(deviceId).time(now).build());
                utilizationRateDayService.save(RecordDeviceUtilizationRateEntity.builder()
                        .utilizationRate(String.valueOf(utilizationRate)).deviceId(deviceId).time(now).build());
            }
        }
    }

}
