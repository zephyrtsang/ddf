package com.yelink.dfs.service.impl.target.record;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.record.RecordDeviceStopEntity;
import com.yelink.dfs.mapper.target.record.RecordDeviceStopMapper;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.target.record.RecordDeviceStopService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-07-06 11:48
 */
@Service
@AllArgsConstructor
public class RecordDeviceStopServiceImpl extends ServiceImpl<RecordDeviceStopMapper, RecordDeviceStopEntity> implements RecordDeviceStopService {

    private DictService dictService;

    @Override
    public RecordDeviceStopEntity getLatestEntity(Integer deviceId, Date outputBeginTime) {
        LambdaQueryWrapper<RecordDeviceStopEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecordDeviceStopEntity::getDeviceId, deviceId)
                .ge(RecordDeviceStopEntity::getTime, outputBeginTime)
                .orderByDesc(RecordDeviceStopEntity::getTime)
                .orderByDesc(RecordDeviceStopEntity::getId)
                .last("limit 1");
        return getOne(wrapper);
    }

    @Override
    public RecordDeviceStopEntity getByDeviceIdAndDate(Integer deviceId, Date recordDate) {
        return this.lambdaQuery()
                .eq(RecordDeviceStopEntity::getDeviceId, deviceId)
                .eq(RecordDeviceStopEntity::getTime, recordDate)
                .last("limit 1")
                .one();
    }

    @Override
    public RecordDeviceStopEntity getByDate(Integer deviceId, Date outputBeginTime, Date date) {
        // 表存储从每分钟一条变成每天一条，先按天查，查不到再按分钟查（兼容新旧数据）
        RecordDeviceStopEntity newEntity = getByDeviceIdAndDate(deviceId, dictService.getRecordDate(outputBeginTime));
        if (newEntity != null) {
            return newEntity;
        }
        LambdaQueryWrapper<RecordDeviceStopEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecordDeviceStopEntity::getDeviceId, deviceId)
                .between(RecordDeviceStopEntity::getTime, outputBeginTime, date)
                .orderByDesc(RecordDeviceStopEntity::getTime)
                .orderByDesc(RecordDeviceStopEntity::getId)
                .last("limit 1");
        return getOne(wrapper);
    }
}
