package com.yelink.dfs.service.impl.screen;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.mapper.screen.RecordOutputMapper;
import com.yelink.dfs.service.screen.RecordOutputService;
import com.yelink.dfscommon.entity.RecordOutputEntity;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-07-21 17:39
 */
@Service
@AllArgsConstructor
@Slf4j
public class RecordOutputServiceImpl extends ServiceImpl<RecordOutputMapper, RecordOutputEntity> implements RecordOutputService {
    private RedisTemplate redisTemplate;

    /**
     * 记录产能
     *
     * @param recordOutputEntityToInsert
     */
    @Override
    public void insertRecordOutPut(RecordOutputEntity recordOutputEntityToInsert) {
        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.INERT_RECORD_OUT_PUT, new Date(), 1, TimeUnit.MINUTES);
        if (lockStatus != null && lockStatus) {
            LambdaQueryWrapper<RecordOutputEntity> recordOutputWrapper = new LambdaQueryWrapper<>();
            recordOutputWrapper.eq(RecordOutputEntity::getTime, recordOutputEntityToInsert.getTime());
            if (recordOutputEntityToInsert.getLineId() != null) {
                recordOutputWrapper.eq(RecordOutputEntity::getLineId, recordOutputEntityToInsert.getLineId());
            } else {
                recordOutputWrapper.isNull(RecordOutputEntity::getLineId);
            }
            RecordOutputEntity recordOutputEntityTemp = this.getOne(recordOutputWrapper);
            if (recordOutputEntityTemp != null) {
                recordOutputEntityToInsert.setId(recordOutputEntityTemp.getId());
            }
            this.saveOrUpdate(recordOutputEntityToInsert);
            redisTemplate.delete(RedisKeyPrefix.INERT_RECORD_OUT_PUT);
        }
    }
}
