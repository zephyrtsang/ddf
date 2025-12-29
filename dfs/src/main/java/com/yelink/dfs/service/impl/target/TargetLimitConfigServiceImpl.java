package com.yelink.dfs.service.impl.target;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.target.TargetLimitTypeEnum;
import com.yelink.dfs.entity.target.TargetLimitConfigEntity;
import com.yelink.dfs.mapper.target.TargetLimitConfigMapper;
import com.yelink.dfs.service.target.TargetLimitConfigService;
import com.yelink.dfscommon.cache.RedisCache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author shiqidi
 */
@Slf4j
@Service
public class TargetLimitConfigServiceImpl extends ServiceImpl<TargetLimitConfigMapper, TargetLimitConfigEntity> implements TargetLimitConfigService {

    @Override
    @RedisCache(prefix = "T_L_CONF", timeOut = 180)
    public List<TargetLimitConfigEntity> listByType(TargetLimitTypeEnum type) {
        return this.lambdaQuery().eq(TargetLimitConfigEntity::getType, type.name()).list();
    }
}
