package com.yelink.dfs.service.impl.common.config;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.mapper.common.config.BusinessConfigValueMapper;
import com.yelink.dfs.service.common.config.BusinessConfigValueService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.entity.dfs.BusinessConfigValueEntity;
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
public class BusinessConfigValueServiceImpl extends ServiceImpl<BusinessConfigValueMapper, BusinessConfigValueEntity> implements BusinessConfigValueService {

    @Autowired
    RedisTemplate redisTemplate;

    @Override
    public List<BusinessConfigValueEntity> getValueList(String fullPathCode) {
        return this.lambdaQuery().eq(BusinessConfigValueEntity::getConfigFullPathCode, fullPathCode).list();
    }

    @Override
    public List<BusinessConfigValueEntity> getAllValueList(String fullPathCode) {
        if (StringUtils.isNotBlank(fullPathCode)) {
            fullPathCode = fullPathCode.concat(Constants.SPOT);
        }
        return this.lambdaQuery().likeRight(BusinessConfigValueEntity::getValueFullPathCode, fullPathCode).list();
    }

    @Override
    public String getValue(String valueFullPathCode) {
        BusinessConfigValueEntity entity = this.lambdaQuery().select(BusinessConfigValueEntity::getValue)
                .eq(BusinessConfigValueEntity::getValueFullPathCode, valueFullPathCode).one();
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
            value = value.replace("\"", "");
            redisTemplate.opsForValue().set(key, value);
        }
        return value;
    }
}

