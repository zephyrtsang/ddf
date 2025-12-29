package com.yelink.dfs.service.common;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.common.RedisCallBackEntity;

import java.util.concurrent.TimeUnit;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-02-22 17:23
 */
public interface RedisCallBackService extends IService<RedisCallBackEntity> {

    /**
     * 根据key更新或删除
     *
     * @param callBackKey
     * @param callBackValue
     * @param timeOut
     * @param timeUnit
     */
    void saveOrUpdateByKey(String callBackKey, String callBackValue, Integer timeOut, TimeUnit timeUnit);
}
