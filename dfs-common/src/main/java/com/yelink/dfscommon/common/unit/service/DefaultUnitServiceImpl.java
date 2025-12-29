package com.yelink.dfscommon.common.unit.service;

import com.yelink.dfscommon.api.dfs.UnitInterface;
import com.yelink.dfscommon.cache.RedisCache;
import com.yelink.dfscommon.common.unit.entity.UnitEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.extern.slf4j.Slf4j;

import jakarta.annotation.Resource;

/**
 * <p>默认的单位接口， 当找不到的时注入</p>
 * 如ams, wms 等其他模块, 就会注册这个类
 * 然后feign调用dfs获取, 同时本地也加缓存
 * @author idea
 */
@Slf4j
public class DefaultUnitServiceImpl implements UnitService{

    @Resource
    private UnitInterface unitInterface;

    @Override
    @RedisCache(prefix = "UNIT_2:M", timeOut = 60)
    public UnitEntity queryUnitByMaterialCode(String materialCode) {
        UnitEntity r = null;
        try {
            r = JacksonUtil.getResponseObject(unitInterface.queryByMaterial(materialCode), UnitEntity.class);
        }catch (Exception e) {
            // 不抛出异常，以免影响整体业务
            log.error("从dfs获取精度失败, msg:{}", e.getMessage());
        }
        return r;
    }

    @Override
    @RedisCache(prefix = "UNIT_2:U", timeOut = 60)
    public UnitEntity queryUnitByUnitCode(String unitCode) {
        UnitEntity r = null;
        try {
            r = JacksonUtil.getResponseObject(unitInterface.queryByUnit(unitCode), UnitEntity.class);
        }catch (Exception e) {
            // 不抛出异常，以免影响整体业务
            log.error("从dfs获取精度失败, msg:{}", e.getMessage());
        }
        return r;
    }
}
