package com.yelink.dfs.service.impl.synchronize.common;

import com.yelink.dfscommon.api.synchronize.SynchronizeInterface;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


/**
 * @author huangxiaocheng
 * @description: 表数据系统同步命令下发策略控制器
 * @time 2021/8/26 10:43
 */
@Slf4j
@Component
public class TableSynStrategyContext {
    @Autowired
    private SynchronizeInterface synchronizeInterface;
    /**
     * 使用线程安全的ConcurrentHashMap存储所有实现ModelSpecialService接口的Bean
     * key: workCenterName
     * value：实现ModelSpecialService接口Bean
     */
    private final Map<String, TableSynService> strategyMap = new ConcurrentHashMap<>();


    /**
     * 失败20分钟重试一次
     *
     * @param dictEntityList
     */
    @Retryable(value = {ResponseException.class},
            maxAttemptsExpression = "${syn.restartNumber}",
            backoff = @Backoff(delayExpression = "${syn.restartTime}", multiplierExpression = "${syn.multiplier}", maxDelayExpression = "${syn.maxDelay}"))
    public void synchronizeTable(List<DictEntity> dictEntityList) {
        log.info("==============================定时同步执行");
        boolean result = true;
        for (int i = 0; i < dictEntityList.size(); i++) {
            if (!this.deal(dictEntityList.get(i).getCode())) {
                result = false;
            }
        }
        if (!result) {
            throw new ResponseException("定时同步失败");
        }
    }

    /**
     * 注入所有实现了ModelSpecialService接口的Bean
     *
     * @param strategyMap
     */
    @Autowired
    public TableSynStrategyContext(Map<String, TableSynService> strategyMap) {
        this.strategyMap.clear();
        strategyMap.forEach((k, v) -> this.strategyMap.put(k, v));
    }


    /**
     * 请求同步
     */
    public Boolean deal(String modelName) {
        synchronizeInterface.synTable(modelName);
        return true;
    }


    /**
     * 处理分发同步数据
     */
    public Boolean dealData(String tableName, String data) {
        TableSynService tableSynService = strategyMap.get(tableName);
        if (tableSynService != null) {
            if (!StringUtils.isEmpty(data)) {
                tableSynService.deal(data);
            }
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("workCenterName:").append(tableName)
                    .append("模块找不到相应的处理同步数据方法");
            log.warn(sb.toString());
            throw new ResponseException(sb.toString());
        }
        return true;
    }
}
