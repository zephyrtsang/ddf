package com.yelink.dfs.service.common.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.common.RedisCallBackEntity;
import com.yelink.dfs.mapper.common.RedisCallBackMapper;
import com.yelink.dfs.service.common.RedisCallBackService;
import lombok.AllArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/12/6
 */
@Service
@AllArgsConstructor
public class RedisCallBackImpl extends ServiceImpl<RedisCallBackMapper, RedisCallBackEntity> implements RedisCallBackService, CommandLineRunner {

    protected RedisTemplate redisTemplate;

    @Override
    public void saveOrUpdateByKey(String callBackKey, String callBackValue, Integer timeOut, TimeUnit timeUnit) {
        LambdaUpdateWrapper<RedisCallBackEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(RedisCallBackEntity::getRedisKey, callBackKey);
        RedisCallBackEntity one = getOne(wrapper);
        if (one == null) {
            save(RedisCallBackEntity.builder()
                    .redisKey(callBackKey)
                    .redisValue(callBackValue)
                    .timeOut(timeOut)
                    .unit(String.valueOf(timeUnit))
                    .build());
        } else {
            one.setRedisValue(callBackValue);
            one.setTimeOut(timeOut);
            one.setUnit(String.valueOf(timeUnit));
            updateById(one);
        }
    }


    @Override
    public void run(String... args) {
        //重启重新设置未过期的key
        List<RedisCallBackEntity> list = list();
        for (RedisCallBackEntity entity : list) {
            redisTemplate.opsForValue().setIfAbsent(entity.getRedisKey(), entity.getRedisValue(), entity.getTimeOut(), TimeUnit.valueOf(entity.getUnit()));
        }
    }
}
