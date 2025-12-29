package com.yelink.dfs.service.impl.target.record;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.record.RecordDeviceMaintainEntity;
import com.yelink.dfs.mapper.target.record.RecordDeviceMaintainMapper;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.target.record.RecordDeviceMaintainService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * Service
 *
 * @author zhenghengqiu
 * @Date 2022-07-06 14:33
 */
@Service
@AllArgsConstructor
public class RecordDeviceMaintainServiceImpl extends ServiceImpl<RecordDeviceMaintainMapper, RecordDeviceMaintainEntity> implements RecordDeviceMaintainService {

    private DictService dictService;

    @Override
    public RecordDeviceMaintainEntity getLatestEntity(Integer deviceId, Date outputBeginTime) {
        LambdaQueryWrapper<RecordDeviceMaintainEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecordDeviceMaintainEntity::getDeviceId, deviceId)
                .ge(RecordDeviceMaintainEntity::getTime, outputBeginTime)
                .orderByDesc(RecordDeviceMaintainEntity::getTime)
                .orderByDesc(RecordDeviceMaintainEntity::getId)
                .last("limit 1");
        return getOne(wrapper);
    }

    @Override
    public RecordDeviceMaintainEntity getByDate(Integer deviceId, Date outputBeginTime, Date date) {
        // 表存储从每分钟一条变成每天一条，先按天查，查不到再按分钟查（兼容新旧数据）
        RecordDeviceMaintainEntity newEntity = getByDeviceIdAndDate(deviceId, dictService.getRecordDate(outputBeginTime));
        if (newEntity != null) {
            return newEntity;
        }
        LambdaQueryWrapper<RecordDeviceMaintainEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecordDeviceMaintainEntity::getDeviceId, deviceId)
                .between(RecordDeviceMaintainEntity::getTime, outputBeginTime, date)
                .orderByDesc(RecordDeviceMaintainEntity::getTime)
                .orderByDesc(RecordDeviceMaintainEntity::getId)
                .last("limit 1");
        return getOne(wrapper);
    }

    @Override
    public RecordDeviceMaintainEntity getByDeviceIdAndDate(Integer deviceId, Date recordDate) {
        return this.lambdaQuery()
                .eq(RecordDeviceMaintainEntity::getDeviceId, deviceId)
                .eq(RecordDeviceMaintainEntity::getTime, recordDate)
                .last("limit 1")
                .one();
    }
}
