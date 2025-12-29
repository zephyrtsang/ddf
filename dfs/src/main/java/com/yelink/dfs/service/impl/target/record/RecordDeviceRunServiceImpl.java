package com.yelink.dfs.service.impl.target.record;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.record.RecordDeviceRunEntity;
import com.yelink.dfs.mapper.target.record.RecordDeviceRunMapper;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.target.record.RecordDeviceRunService;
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
public class RecordDeviceRunServiceImpl extends ServiceImpl<RecordDeviceRunMapper, RecordDeviceRunEntity> implements RecordDeviceRunService {

    private DictService dictService;

    @Override
    public RecordDeviceRunEntity getByDate(Integer deviceId, Date outputBeginTime, Date date) {
        // 表存储从每分钟一条变成每天一条，先按天查，查不到再按分钟查（兼容新旧数据）
        RecordDeviceRunEntity newEntity = getByDeviceIdAndDate(deviceId, dictService.getRecordDate(outputBeginTime));
        if (newEntity != null) {
            return newEntity;
        }
        LambdaQueryWrapper<RecordDeviceRunEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecordDeviceRunEntity::getDeviceId, deviceId)
                .between(RecordDeviceRunEntity::getTime, outputBeginTime, date)
                .orderByDesc(RecordDeviceRunEntity::getTime)
                .orderByDesc(RecordDeviceRunEntity::getId)
                .last("limit 1");
        return getOne(wrapper);
    }

    @Override
    public RecordDeviceRunEntity getLatestEntity(Integer deviceId, Date outputBeginTime) {
        LambdaQueryWrapper<RecordDeviceRunEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecordDeviceRunEntity::getDeviceId, deviceId)
                .ge(RecordDeviceRunEntity::getTime, outputBeginTime)
                .orderByDesc(RecordDeviceRunEntity::getTime)
                .orderByDesc(RecordDeviceRunEntity::getId)
                .last("limit 1");
        return getOne(wrapper);
    }

    @Override
    public RecordDeviceRunEntity getByDeviceIdAndDate(Integer deviceId, Date recordDate) {
        return this.lambdaQuery()
                .eq(RecordDeviceRunEntity::getDeviceId, deviceId)
                .eq(RecordDeviceRunEntity::getTime, recordDate)
                .last("limit 1")
                .one();
    }
}
