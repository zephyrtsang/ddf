package com.yelink.dfs.service.common.impl;

import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfscommon.cache.RedisCache;
import com.yelink.dfscommon.common.unit.entity.UnitEntity;
import com.yelink.dfscommon.common.unit.service.UnitService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfscommon.common.unit.constant.UnitConstant;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * @author shiqidi
 */
@Slf4j
@Service(UnitConstant.SERVER_NAME)
public class UnitServiceImpl implements UnitService {

    public static final String CACHE_PREFIX_MATERIAL = "UNIT:M";

    public static final String CACHE_PREFIX_UNIT = "UNIT:U";
    @Resource
    private MaterialService materialService;

    @Resource
    private DictService dictService;

    @Override
    @RedisCache(prefix = CACHE_PREFIX_MATERIAL, timeOut = 3, timeUnit = TimeUnit.DAYS)
    public UnitEntity queryUnitByMaterialCode(String materialCode) {
        MaterialEntity material = materialService.getSimpleMaterialByCode(materialCode);
        if(material == null) {
            log.warn("找不到物料code:{}", materialCode);
            return null;
        }
        return queryUnitByUnitCode(material.getComp());
    }

    @Override
    @RedisCache(prefix = CACHE_PREFIX_UNIT, timeOut = 3, timeUnit = TimeUnit.DAYS)
    public UnitEntity queryUnitByUnitCode(String unitCode) {
        DictEntity r = dictService.lambdaQuery()
                .eq(DictEntity::getType, Constant.UNIT)
                .eq(DictEntity::getName, unitCode)
                .last("limit 1")
                .one();
        try{
            dictService.checkUnit(r);
            Integer accuracy = StringUtils.isNumeric(r.getUnit())? Integer.parseInt(r.getUnit()) : null;
            return UnitEntity.builder()
                    .roundingType(r.getValue())
                    .accuracy(accuracy)
                    .build();
        }catch (Exception e) {
            log.error("单位配置错误, msg:{}", e.getMessage());
            return null;
        }
    }

}
