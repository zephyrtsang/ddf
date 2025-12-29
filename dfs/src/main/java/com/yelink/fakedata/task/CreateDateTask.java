package com.yelink.fakedata.task;

import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.fakedata.service.CreateDataService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * @author
 * @description: 定时任务生成数据
 * @time 2021/8/25 16:58
 */
@Lazy(false)
@Component
@EnableScheduling
@Slf4j
public class CreateDateTask implements SchedulingConfigurer {

    private String cron = Constant.DEFAULT_CRON;
    @Autowired
    private WorkPropertise workPropertise;
    @Autowired
    private DictService dictService;
    @Autowired
    private RedisTemplate redisTemplate;
    @Autowired
    private CreateDataService createDataService;

    @Override
    public void configureTasks(ScheduledTaskRegistrar taskRegistrar) {
        //判断是否启动了模式
        if (workPropertise.getAutoExecutionTargetDate()) {
            DictEntity dictEntity = getCronString();
            DictEntity finalDictEntity = dictEntity == null ? new DictEntity() : dictEntity;
            taskRegistrar.addTriggerTask(() -> {
                //分布式锁
                Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.WORK_ORDER_FAKE_DATA, new Date(), 1, TimeUnit.MINUTES);
                if (lockStatus == null || !lockStatus) {
                    return;
                }
                //生成工单数据
                int count = StringUtils.isNumeric(finalDictEntity.getType()) ? Integer.valueOf(finalDictEntity.getType()) : 5;
                for (int i = 0; i < count; i++) {
                    createDataService.createWorkOrderData();
                }
                log.info("[自动生成工单数据]--自动创建工单完成");
                //工单生效
                createDataService.effectedWorkOrderData();
                log.info("[自动生成工单数据]--自动生效工单完成");
                //工单投产
                createDataService.investmentWorkOrderData();
                log.info("[自动生成工单数据]--自动投产工单完成");
                //工序记录,维修结果
                int flowCodeCount = StringUtils.isNumeric(finalDictEntity.getUrl()) ? Integer.valueOf(finalDictEntity.getUrl()) : 10;
                createDataService.createProcedureData(flowCodeCount);
                log.info("[自动生成工单数据]--自动创建工序记录,维修结果完成");
                //质检结果
            }, triggerContext -> {
                //根据工厂最早开始时间拿到cron表达式
                cron = StringUtils.isBlank(finalDictEntity.getName()) ? Constant.DEFAULT_CRON : finalDictEntity.getName();
                CronTrigger trigger;
                try {
                    trigger = new CronTrigger(cron);
                    return trigger.nextExecutionTime(triggerContext).toInstant();
                } catch (Exception e) {
                    //如果格式有问题就按默认的
                    trigger = new CronTrigger(Constant.DEFAULT_CRON);
                    return trigger.nextExecutionTime(triggerContext).toInstant();
                }
            });
        }
    }


    /**
     * 根据工厂最早班时间拿到cron表达式
     *
     * @return
     */
    private DictEntity getCronString() {
        //拿到cron表达式
        DictEntity dictEntity = dictService.lambdaQuery()
                .eq(DictEntity::getCode, "CREATE_DATA_CRON")
                .last("limit 1").one();
        return dictEntity;
    }

}
