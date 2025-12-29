package com.yelink.dfs.service.target.record;

import com.yelink.dfs.constant.model.ModelConstant;
import com.yelink.dfs.entity.target.record.RecordManualCollectionEntity;
import com.yelink.dfs.entity.target.record.RecordYzjSpecialTargetEntity;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author huangxiaocheng
 * @description: 特殊指标计算命令下发策略控制器
 * @time 2021/7/5 10:43
 */
@Slf4j
@Component
public class ModelSpecialStrategyContext {
    /**
     * 使用线程安全的ConcurrentHashMap存储所有实现ModelSpecialService接口的Bean
     * key: workCenterName
     * value：实现ModelSpecialService接口Bean
     */
    private final Map<String, ModelSpecialService> strategyMap = new ConcurrentHashMap<>();


    /**
     * 注入所有实现了ModelSpecialService接口的Bean
     *
     * @param strategyMap
     */
    @Autowired
    public ModelSpecialStrategyContext(Map<String, ModelSpecialService> strategyMap) {
        this.strategyMap.putAll(strategyMap);
    }


    /**
     * 处理指标
     *
     * @param recordYzjSpecialTargetEntity 公共实体，set指标名和值插入
     * @param manualCollectionEntities     同一批次记录
     */
    public void deal(RecordYzjSpecialTargetEntity recordYzjSpecialTargetEntity, List<RecordManualCollectionEntity> manualCollectionEntities, String modelName) {
        if (StringUtils.isBlank(modelName)) {
            return;
        }
        ModelSpecialService modelSpecialService = strategyMap.get(ModelConstant.SPECIAL + modelName);
        if (modelSpecialService != null) {
            modelSpecialService.deal(recordYzjSpecialTargetEntity, manualCollectionEntities);
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("workCenterName:" + modelName)
                    .append("模块找不到相应的特殊指标处理方法");
            log.info(sb.toString());
        }
    }

}
