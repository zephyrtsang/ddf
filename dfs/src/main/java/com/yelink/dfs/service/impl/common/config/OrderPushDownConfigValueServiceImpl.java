package com.yelink.dfs.service.impl.common.config;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.mapper.common.config.OrderPushDownConfigValueMapper;
import com.yelink.dfs.service.common.config.OrderPushDownConfigValueService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.entity.dfs.OrderPushDownConfigValueEntity;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author makejava
 * @since 2022-09-21 10:48:30
 */
@Slf4j
@Service
public class OrderPushDownConfigValueServiceImpl extends ServiceImpl<OrderPushDownConfigValueMapper, OrderPushDownConfigValueEntity> implements OrderPushDownConfigValueService {

    @Autowired
    RedisTemplate redisTemplate;

    @Override
    public List<OrderPushDownConfigValueEntity> getValueList(Integer itemId) {
        return this.lambdaQuery()
                .eq(OrderPushDownConfigValueEntity::getItemId, itemId)
                .list();
    }

    @Override
    public List<OrderPushDownConfigValueEntity> getAllValueList(String fullPathCode) {
        if (StringUtils.isNotBlank(fullPathCode)) {
            fullPathCode = fullPathCode.concat(Constants.SPOT);
        }
        return this.lambdaQuery().likeRight(OrderPushDownConfigValueEntity::getValueFullPathCode, fullPathCode).list();
    }

    @Override
    public String getValue(String valueFullPathCode) {
        OrderPushDownConfigValueEntity entity = this.lambdaQuery().select(OrderPushDownConfigValueEntity::getValue)
                .eq(OrderPushDownConfigValueEntity::getValueFullPathCode, valueFullPathCode).one();
        if (entity != null) {
            return entity.getValue();
        }
        return null;
    }

    @Override
    public String getValueByRedis(String valueFullPathCode) {
        //先从缓存取
        String key = RedisKeyPrefix.getBusinessConfigKey(valueFullPathCode);
        String value = (String) redisTemplate.opsForValue().get(key);
        if (StringUtils.isNotBlank(value)) {
            return value;
        }
        //从数据库获取
        value = this.getValue(valueFullPathCode);
        if (StringUtils.isNotBlank(value)) {
            redisTemplate.opsForValue().set(key, value);
        }
        return value;
    }
}

