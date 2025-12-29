package com.yelink.inner.service;

import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.inner.constant.ProductInfoConstant;
import com.yelink.inner.data.access.SensorIotSetInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @description: 命令下发策略控制器
 * @author: shuang
 * @time: 2020/8/12
 */
@Slf4j
@Component
public class CommandStrategyContext {

    /**
     * 使用线程安全的ConcurrentHashMap存储所有实现CommandService接口的Bean
     * key: productId :传感器对应物联平台的产品id
     * value：实现CommandService接口Bean
     */
    private final Map<String, CommandService> strategyMap = new ConcurrentHashMap<>();

    /**
     * 注入所有实现了CommandService接口的Bean
     *
     * @param strategyMap
     */
    @Autowired
    public CommandStrategyContext(Map<String, CommandService> strategyMap) {
        this.strategyMap.putAll(strategyMap);
    }

    /**
     * 下发命令
     *
     * @param sensorIotSetInfo 命令下发对象
     */
    public ResponseData sendCommand(SensorIotSetInfo sensorIotSetInfo) {
        try {
            String productId = sensorIotSetInfo.getProductId();
            CommandService commandService = StringUtils.isBlank(productId) ? strategyMap.get(ProductInfoConstant.COMMAND_DEFAULT) : strategyMap.get(productId);
            if (commandService == null) {
                log.info("The commandService cannot be found");
                return ResponseData.fail("The commandService cannot be found");
            }
            return commandService.sendCommand(sensorIotSetInfo);
        } catch (Exception e) {
            log.error("The send command strategy cannot be found", e);
        }
        return ResponseData.fail();
    }
}
