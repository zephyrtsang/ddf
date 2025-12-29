package com.yelink.dfs.service.target;

import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.metrics.core.constant.Constant;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @description: 命令下发策略控制器
 * @author: shuang
 * @time: 2020/8/12
 */
@Slf4j
@Component
public class MethodStrategyContext {

    /**
     * 使用线程安全的ConcurrentHashMap存储所有实现CommandService接口的Bean
     * key: productId :传感器对应物联平台的产品id
     * value：实现CommandService接口Bean
     */
    private final Map<String, MethodService> strategyMap = new ConcurrentHashMap<>();

    @Resource
    private TargetModelService targetModelService;

    /**
     * 注入所有实现了CommandService接口的Bean
     *
     * @param strategyMap
     */
    @Autowired
    public MethodStrategyContext(Map<String, MethodService> strategyMap) {
        this.strategyMap.putAll(strategyMap);
    }

    /**
     * 处理指标
     *
     * @param entity 指标处理对象
     */
    @Async
    public void deal(TargetModelEntity entity) {
        if (StringUtils.isBlank(entity.getMethodName())) {
            return;
        }
        MethodService methodService = strategyMap.get(entity.getMethodName());
        if (methodService != null) {
            methodService.deal(entity);
            // 刷新时间
            if(!Constant.SDK_METHOD_NAME.equals(entity.getMethodName())) {
                targetModelService.lambdaUpdate()
                        .eq(TargetModelEntity::getId, entity.getId())
                        .set(TargetModelEntity::getLastTime, new Date())
                        .update();
            }
        }
    }
}
