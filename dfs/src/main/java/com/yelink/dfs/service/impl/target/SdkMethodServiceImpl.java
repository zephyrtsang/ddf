package com.yelink.dfs.service.impl.target;

import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.metrics.core.TriggerHandler;
import com.yelink.metrics.core.constant.Constant;
import com.yelink.metrics.core.domain.TargetModel;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * SDK方法驱动
 * @author idea
 */
@Slf4j
@Service(Constant.SDK_METHOD_NAME)
public class SdkMethodServiceImpl extends AbstractMethodServiceImpl{
    @Resource
    private TriggerHandler triggerHandler;
    @Resource
    private KafkaTemplate<String, String> kafkaTemplate;
    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public void deal(TargetModelEntity entity) {
        // 触发时加锁，回调时释放
        Boolean lock = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.getMetricsLock(entity.getTargetName()), 0, 15, TimeUnit.MINUTES);
        if (lock == null || !lock) {
            log.warn("【metrics-SDK方法驱动】指标：{} 获取锁失败，本次放弃", entity.getTargetCnname());
            return;
        }
        String sdkModule = entity.getSdkModule();
        if(StringUtils.isBlank(sdkModule)) {
            log.warn("【metrics-SDK方法驱动】指标：{} 没有指定模块，本次放弃", entity.getTargetCnname());
            return;
        }
        TargetModel triggerParam = TargetModel.builder()
                .id(entity.getId())
                .targetName(entity.getTargetName())
                .build();
        log.info("【metrics-SDK方法驱动】指标：{} ---> {}模块", entity.getTargetCnname(), sdkModule);
        // dfs模块用直接触发，其他模块发kafka消息
        if(Constant.DEFAULT_MODULE.equals(sdkModule)) {
            triggerHandler.trigger(triggerParam);
        }else {
            String topic = Constant.KAFKA_TOPIC_PREFIX + sdkModule;
            kafkaTemplate.send(topic, JacksonUtil.toJSONString(entity));
        }
    }
}
