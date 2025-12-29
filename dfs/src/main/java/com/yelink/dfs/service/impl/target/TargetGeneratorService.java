package com.yelink.dfs.service.impl.target;

import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.service.target.MethodStrategyContext;
import com.yelink.dfs.service.target.TargetModelService;
import lombok.AllArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SessionCallback;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/3/19
 */
@Service
@AllArgsConstructor
public class TargetGeneratorService {

    private RedisTemplate<String, Object> redisTemplate;
    private MethodStrategyContext methodStrategyContext;
    private TargetModelService targetModelService;

    public void generateTarget() {
        //1、获取所有指标
        List<TargetModelEntity> targetModelEntities = targetModelService.getTargetModelEntities();

        //2、遍历所有指标,获取对应类型的实例
        List<Object> pipelinedResultList = redisTemplate.executePipelined(new SessionCallback() {
            @Override
            public Object execute(RedisOperations operations) throws DataAccessException {
                for (int i = 0; i < targetModelEntities.size(); i++) {
                    TargetModelEntity entity = targetModelEntities.get(i);
                    TimeUnit timeUnit = TimeUnit.MINUTES;
                    if (Constant.SECOND.equals(entity.getFrequencyUnit())) {
                        timeUnit = TimeUnit.SECONDS;
                    } else if (Constant.HOUR.equals(entity.getFrequencyUnit())) {
                        timeUnit = TimeUnit.HOURS;
                    }
                    redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.TARGET_METHOD_ + entity.getId(), null, entity.getFrequency(), timeUnit);
                }
                return null;
            }
        });

        for (int i = 0; i < targetModelEntities.size(); i++) {
            Boolean result = (Boolean) pipelinedResultList.get(i);
            if (result) {
                //设置缓存成功，则执行该指标对应的方法
                methodStrategyContext.deal(targetModelEntities.get(i));
            }
        }

        /*for (TargetModelEntity entity : targetModelEntities) {
            if (entity.getFrequency() == null || entity.getFrequency() <= 0 || !entity.getEnable()) {
                continue;
            }
            if (Constant.SECOND.equals(entity.getFrequencyUnit())) {
                Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.TARGET_METHOD_ + entity.getId(), null, entity.getFrequency(), TimeUnit.SECONDS);
                if (lockStatus == null || !lockStatus) {
                    continue;
                }
            } else if (Constant.HOUR.equals(entity.getFrequencyUnit())) {
                Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.TARGET_METHOD_ + entity.getId(), null, entity.getFrequency(), TimeUnit.HOURS);
                if (lockStatus == null || !lockStatus) {
                    continue;
                }
            } else {
                //其余为分钟
                Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.TARGET_METHOD_ + entity.getId(), null, entity.getFrequency(), TimeUnit.MINUTES);
                if (lockStatus == null || !lockStatus) {
                    continue;
                }
            }
            //设置缓存成功，则执行该指标对应的方法
            methodStrategyContext.deal(entity);
        }*/
    }

}
