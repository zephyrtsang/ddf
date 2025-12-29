package com.yelink.dfs.service.impl.target.record;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.record.RecordDevicePauseEntity;
import com.yelink.dfs.mapper.target.record.RecordDevicePauseMapper;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.target.record.RecordDevicePauseService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-13 16:24
 */
@Service
@AllArgsConstructor
public class RecordDevicePauseServiceImpl extends ServiceImpl<RecordDevicePauseMapper, RecordDevicePauseEntity> implements RecordDevicePauseService {

    private DictService dictService;

    @Override
    public RecordDevicePauseEntity getLatestEntity(Integer deviceId, Date outputBeginTime) {
        LambdaQueryWrapper<RecordDevicePauseEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecordDevicePauseEntity::getDeviceId, deviceId)
                .ge(RecordDevicePauseEntity::getTime, outputBeginTime)
                .orderByDesc(RecordDevicePauseEntity::getTime)
                .orderByDesc(RecordDevicePauseEntity::getId)
                .last("limit 1");
        return getOne(wrapper);
    }

    @Override
    public RecordDevicePauseEntity getByDate(Integer deviceId, Date outputBeginTime, Date date) {
        // 表存储从每分钟一条变成每天一条，先按天查，查不到再按分钟查（兼容新旧数据）
        RecordDevicePauseEntity newEntity = getByDeviceIdAndDate(deviceId, dictService.getRecordDate(outputBeginTime));
        if (newEntity != null) {
            return newEntity;
        }
        LambdaQueryWrapper<RecordDevicePauseEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecordDevicePauseEntity::getDeviceId, deviceId)
                .between(RecordDevicePauseEntity::getTime, outputBeginTime, date)
                .orderByDesc(RecordDevicePauseEntity::getTime)
                .orderByDesc(RecordDevicePauseEntity::getId)
                .last("limit 1");
        return getOne(wrapper);
    }

    @Override
    public RecordDevicePauseEntity getByDeviceIdAndDate(Integer deviceId, Date recordDate) {
        return this.lambdaQuery()
                .eq(RecordDevicePauseEntity::getDeviceId, deviceId)
                .eq(RecordDevicePauseEntity::getTime, recordDate)
                .last("limit 1")
                .one();
    }
}
