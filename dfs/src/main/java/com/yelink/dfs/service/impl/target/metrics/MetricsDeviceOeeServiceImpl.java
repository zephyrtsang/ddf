package com.yelink.dfs.service.impl.target.metrics;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.target.metrics.MetricsDeviceOeeEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceDayUnionEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsDeviceOeeMapper;
import com.yelink.dfs.service.target.metrics.MetricsDeviceOeeService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/**
 * Service
 *
 * @author yejiarun
 * @Date 2021-06-03 20:08
 */
@Service
@AllArgsConstructor
public class MetricsDeviceOeeServiceImpl extends ServiceImpl<MetricsDeviceOeeMapper, MetricsDeviceOeeEntity> implements MetricsDeviceOeeService {

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void calculateDeviceDayOee(DeviceEntity device, RecordDeviceDayUnionEntity deviceDayUnion, String dateStr, Date recordDate) {

        LambdaQueryWrapper<MetricsDeviceOeeEntity> lambdaWrapper = new LambdaQueryWrapper<>();
        lambdaWrapper.eq(MetricsDeviceOeeEntity::getDeviceId, device.getDeviceId())
                .eq(MetricsDeviceOeeEntity::getRecordDate, dateStr);
        MetricsDeviceOeeEntity oeeEntity = getOne(lambdaWrapper);
        if (oeeEntity == null) {
            MetricsDeviceOeeEntity build = MetricsDeviceOeeEntity.builder()
                    .deviceId(device.getDeviceId())
                    .deviceName(device.getDeviceName())
                    .recordDate(recordDate)
                    .theoreticalSpeed(deviceDayUnion.getTheoreticalSpeed())
                    .amount(deviceDayUnion.getAmount())
                    .unqualified(deviceDayUnion.getUnqualified())
                    .runTime(deviceDayUnion.getRunTime())
                    .loadTime(deviceDayUnion.getLoadTime())
                    .performance(deviceDayUnion.getPerformance())
                    .timeEfficiency(deviceDayUnion.getTimeEfficiency())
                    .yield(deviceDayUnion.getYield())
                    .oee(deviceDayUnion.getOee())
                    .createTime(new Date())
                    .build();
            save(build);
        } else {
            LambdaUpdateWrapper<MetricsDeviceOeeEntity> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(MetricsDeviceOeeEntity::getId, oeeEntity.getId())
                    .set(MetricsDeviceOeeEntity::getDeviceName, device.getDeviceName())
                    .set(MetricsDeviceOeeEntity::getTheoreticalSpeed, deviceDayUnion.getTheoreticalSpeed())
                    .set(MetricsDeviceOeeEntity::getAmount, deviceDayUnion.getAmount())
                    .set(MetricsDeviceOeeEntity::getUnqualified, deviceDayUnion.getUnqualified())
                    .set(MetricsDeviceOeeEntity::getLoadTime, deviceDayUnion.getLoadTime())
                    .set(MetricsDeviceOeeEntity::getRunTime, deviceDayUnion.getRunTime())
                    .set(MetricsDeviceOeeEntity::getPerformance, deviceDayUnion.getPerformance())
                    .set(MetricsDeviceOeeEntity::getTimeEfficiency, deviceDayUnion.getTimeEfficiency())
                    .set(MetricsDeviceOeeEntity::getYield, deviceDayUnion.getYield())
                    .set(MetricsDeviceOeeEntity::getOee, deviceDayUnion.getOee());
            update(updateWrapper);
        }
    }
}
