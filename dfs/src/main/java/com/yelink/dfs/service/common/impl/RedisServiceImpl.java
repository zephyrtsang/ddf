package com.yelink.dfs.service.common.impl;

import com.alibaba.fastjson.JSON;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.service.common.RedisService;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.pojo.Result;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author zhuang
 * @description 存储redis队列
 * @Date 2021/6/10
 */
@Slf4j
@Service
@AllArgsConstructor
public class RedisServiceImpl implements RedisService {

    private RedisTemplate redisTemplate;


    @Override
    public void initProgress(String progressKey, String lockKeyPrefix) {
        // 给用户加锁，防止用户重复点击
        Boolean usernameLockStatus = redisTemplate.opsForValue().setIfAbsent(lockKeyPrefix, new Date(), 1, TimeUnit.HOURS);
        if (usernameLockStatus == null || !usernameLockStatus) {
            ImportProgressDTO build = ImportProgressDTO.builder()
                    .code(Result.SUCCESS_CODE)
                    .progress(Double.valueOf(Constant.ZERO_VALUE))
                    .executionDescription(RespCodeEnum.SOMEONE_IS_PERFORMING_THE_OPERATION.getMsgDes())
                    .executionStatus(true)
                    .build();
            redisTemplate.opsForValue().set(progressKey, JSON.toJSONString(build), 1, TimeUnit.HOURS);
            // 抛出异常,不在继续执行下去
            throw new ResponseException(RespCodeEnum.SOMEONE_IS_PERFORMING_THE_OPERATION);
        }
        // 初始化进度
        ImportProgressDTO build = ImportProgressDTO.builder()
                .code(Result.SUCCESS_CODE)
                .progress(Double.valueOf(Constant.ZERO_VALUE))
                .executionDescription("正在处理中，请耐心等候...")
                .executionStatus(false)
                .build();
        redisTemplate.opsForValue().set(progressKey, JSON.toJSONString(build), 1, TimeUnit.HOURS);
    }

    @Override
    public void releaseLock(String lockKeyPrefix) {
        redisTemplate.delete(lockKeyPrefix);
    }

    @Override
    public void pushData(String key, String sensorValue) {
        redisTemplate.opsForList().rightPush(key, sensorValue);
        Long size = redisTemplate.opsForList().size(key);
        //加长度限制避免redis内存泄露
        if (size != null && size > 1000) {
            redisTemplate.opsForList().leftPop(key);
        }
    }

    @Override
    public String popData(String key) {
        List<String> list = popAllData(key);
        // 取尽存储的值，获取最新值
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list.get(list.size() - 1);
    }

    @Override
    public List<String> popAllData(String key) {
        String popDataKey = RedisKeyPrefix.getPopDataKey(key);
        boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(popDataKey, 1, 20, TimeUnit.SECONDS);
        if (!lockStatus) {
            return null;
        }
        List<String> list = new ArrayList<>();
//        log.info("尝试获取redis队列数据");
        Object firstTryPopData = redisTemplate.opsForList().leftPop(key, 10, TimeUnit.SECONDS);
        if (firstTryPopData != null) {
            list.add(firstTryPopData.toString());
        }
        while (redisTemplate.hasKey(key)) {
            Object data = redisTemplate.opsForList().leftPop(key);
            if (data != null) {
                list.add(data.toString());
            }
        }
//        log.info("---popData集合大小----" + list.size());

        redisTemplate.delete(popDataKey);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list;
    }


    /**
     * 新增或更新
     *
     * @param key
     * @param value
     */
    @Override
    public void setOrUpdateData(String key, String value) {
        redisTemplate.opsForValue().set(key, value);
    }


    /**
     * 获取值
     *
     * @param key
     * @return
     */
    @Override
    public String getData(String key) {
        return (String) redisTemplate.opsForValue().get(key);
    }

    /**
     * 批量删除
     *
     * @param key 前缀
     */
    @Override
    public void deleteData(String key) {
        redisTemplate.delete(redisTemplate.keys(key + "*"));

    }

}
