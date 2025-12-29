package com.yelink.dfs.service.impl.target.record;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.record.RecordDeviceStopCountEntity;
import com.yelink.dfs.mapper.target.record.RecordDeviceStopCountMapper;
import com.yelink.dfs.service.target.record.RecordDeviceStopCountService;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-07-06 11:48
 */
@Service
public class RecordDeviceStopCountServiceImpl extends ServiceImpl<RecordDeviceStopCountMapper, RecordDeviceStopCountEntity> implements RecordDeviceStopCountService {

    /**
     * 停机次数+1
     *
     * @param deviceId
     * @param typeCode
     * @param date
     */
    @Override
    public void addStopCount(Integer deviceId, Integer typeCode, Date date) {
        LambdaQueryWrapper<RecordDeviceStopCountEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecordDeviceStopCountEntity::getDeviceId, deviceId)
                .eq(RecordDeviceStopCountEntity::getTypeCode, typeCode)
                .orderByDesc(RecordDeviceStopCountEntity::getTime)
                .orderByDesc(RecordDeviceStopCountEntity::getId)
                .last("limit 1");
        RecordDeviceStopCountEntity one = this.getOne(wrapper);
        int count = one == null || one.getCount() == null ? 1 : one.getCount() + 1;
        RecordDeviceStopCountEntity build = RecordDeviceStopCountEntity.builder()
                .deviceId(deviceId)
                .typeCode(typeCode)
                .count(count)
                .time(date)
                .build();
        this.save(build);
    }
}
