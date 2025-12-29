package com.yelink.dfs.service.impl.common.config;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.common.CommonType;
import com.yelink.dfs.mapper.common.config.OrderPushDownConfigValueDictMapper;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.common.config.OrderPushDownConfigService;
import com.yelink.dfs.service.common.config.OrderPushDownConfigValueDictService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.entity.dfs.OrderPushDownConfigEntity;
import com.yelink.dfscommon.entity.dfs.OrderPushDownConfigValueDictEntity;
import com.yelink.dfscommon.entity.dfs.OrderPushDownConfigValueDictEntity;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author makejava
 * @since 2022-09-21 10:48:30
 */
@Slf4j
@Service
public class OrderPushDownConfigValueDictServiceImpl extends ServiceImpl<OrderPushDownConfigValueDictMapper, OrderPushDownConfigValueDictEntity> implements OrderPushDownConfigValueDictService {

    @Autowired
    RedisTemplate redisTemplate;
    @Resource
    private DictService dictService;
    @Resource
    @Lazy
    private OrderPushDownConfigService orderPushDownConfigService;

    @Override
    public List<OrderPushDownConfigValueDictEntity> getPushDownRuleDictByTypeCode(String typeCode, String fullPathCode) {
        List<OrderPushDownConfigValueDictEntity> dictEntities = this.lambdaQuery().eq(OrderPushDownConfigValueDictEntity::getConfigFullPathCode, typeCode).list();
        if (CollectionUtils.isEmpty(dictEntities)) {
            return new ArrayList<>();
        }
        // 如果为自定义下推类型，泽将树结构中的单据类型编码、appId、url字段带到自定义规则中
        if (typeCode.equals("custom")) {
            // 获取父路径的单据类型编码
            OrderPushDownConfigEntity entity = orderPushDownConfigService.lambdaQuery().eq(OrderPushDownConfigEntity::getFullPathCode, fullPathCode).one();
            OrderPushDownConfigEntity parentEntity = orderPushDownConfigService.lambdaQuery().eq(OrderPushDownConfigEntity::getFullPathCode, entity.getParentFullPathCode()).one();
            for (OrderPushDownConfigValueDictEntity dictEntity : dictEntities) {
                if (dictEntity.getValueFullPathCode().equals("custom.appId")) {
                    dictEntity.setValue(entity.getAppId());
                    continue;
                }
                if (dictEntity.getValueFullPathCode().equals("custom.url")) {
                    dictEntity.setValue(entity.getUrl());
                    continue;
                }
                if (dictEntity.getValueFullPathCode().equals("custom.targetOrderType")) {
                    dictEntity.setValue(entity.getTypeCode());
                    continue;
                }
                if (dictEntity.getValueFullPathCode().equals("custom.sourceOrderType")) {
                    dictEntity.setValue(parentEntity.getTypeCode());
                }
                if (dictEntity.getValueFullPathCode().equals("custom.applicationId")) {
                    dictEntity.setValue(entity.getAppId());
                }
            }
        }
        return dictEntities;
    }

    @Override
    public List<CommonType> getPushDownRuleType(String typeCode) {
        List<CommonType> types = dictService.lambdaQuery().eq(DictEntity::getType, typeCode)
                .list().stream()
                .map(o -> new CommonType(o.getCode(), o.getName(), o.getType()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(types)) {
            types = Collections.singletonList(CommonType.builder().code("custom").name("自定义").build());
        }
        return types;
    }
}

