package com.yelink.dfs.service.impl.common.config;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.mapper.common.config.QueryFieldConfigMapper;
import com.yelink.dfs.service.common.config.QueryFieldConfigService;
import com.yelink.dfscommon.constant.RedisKeyPrefix;
import com.yelink.dfscommon.entity.dfs.QueryFieldConfigEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * @author zhenghengqiu
 * @since 2023-04-19 10:48:30
 */
@Slf4j
@Service
public class QueryFieldConfigServiceImpl extends ServiceImpl<QueryFieldConfigMapper, QueryFieldConfigEntity> implements QueryFieldConfigService, ApplicationRunner {

    @Resource
    private RedisTemplate redisTemplate;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        this.refreshCache();
    }

    @Override
    public List<QueryFieldConfigEntity> refreshCache() {
        List<QueryFieldConfigEntity> list = this.list();
        redisTemplate.opsForValue().set(RedisKeyPrefix.QUERY_FIELD_CACHE, JacksonUtil.toJSONString(list));
        return list;
    }

    @Override
    public List<QueryFieldConfigEntity> getList() {
        // 查询缓存
        Object object = redisTemplate.opsForValue().get(RedisKeyPrefix.QUERY_FIELD_CACHE);
        if (object != null) {
            return JacksonUtil.parseArray(object.toString(), QueryFieldConfigEntity.class);
        }
        // 刷新缓存
        return this.refreshCache();
    }
}

