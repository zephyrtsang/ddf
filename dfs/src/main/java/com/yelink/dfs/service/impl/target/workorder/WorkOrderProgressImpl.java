package com.yelink.dfs.service.impl.target.workorder;

import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.constant.target.TargetLimitTypeEnum;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.service.impl.target.limit.WorkOrderTargetLimitHandler;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.dfs.service.target.record.RecordLineInputOutputOrderService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static java.util.stream.Collectors.toList;

/**
 * 工单指标处理
 *
 * @author zengzhengfu
 * @Date 2021-03-03 15:47
 */
@Slf4j
@AllArgsConstructor
@Service(MethodConst.WORK_ORDER_PROGRESS)
public class WorkOrderProgressImpl implements MethodService {

    private WorkOrderService workOrderService;
    private RecordLineInputOutputOrderService recordLineInputOutputOrderService;

    private WorkOrderTargetLimitHandler workOrderTargetLimitHandler;
    private RedisTemplate redisTemplate;


    @Async
    @Override
    public void deal(TargetModelEntity entity) {
        //加锁，避免本次没处理完，下一个周期被触发，引起cpu飙高
        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(MethodConst.WORK_ORDER_PROGRESS, 0, 20, TimeUnit.MINUTES);
        if (lockStatus == null || !lockStatus) {
            return;
        }

        try {
            dealData();
        } catch (Exception e) {
            log.error("工单指标处理过程发送错误", e);
        } finally {
            redisTemplate.delete(MethodConst.WORK_ORDER_PROGRESS);
        }
    }

    private void dealData() {
        List<WorkOrderEntity> workOrderEntities = workOrderService.getProgressWorkOrder();
        if (CollectionUtils.isEmpty(workOrderEntities)) {
            return;
        }
        // 获取放行的集合
        Set<String> forbiddenSet = workOrderTargetLimitHandler.forbidUniCodes(
                workOrderEntities.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(toList()),
                TargetLimitTypeEnum.WORK_ORDER
        );
        log.info("本次处理工单:{}", workOrderEntities.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(toList()));
        Date now = new Date();


        for (WorkOrderEntity workOrderEntity : workOrderEntities) {
            if (forbiddenSet.contains(workOrderEntity.getWorkOrderNumber()) || workOrderEntity.getLineId() == null) {
                continue;
            }
            //更新投入产出表(一分钟一条)
            recordLineInputOutputOrderService.insertPerMin(
                    now,
                    workOrderEntity.getLineId(),
                    workOrderEntity.getWorkOrderNumber(),
                    workOrderEntity.getInputTotal(),
                    workOrderEntity.getFinishCount());
        }

    }

    /*public void dealState(List<WorkOrderEntity> workOrderEntities) {
        //插入工单状态实时表
        Date now = new Date();
        for (WorkOrderEntity workOrderEntity : workOrderEntities) {
            recordWorkOrderStateMapper.insertConstantRecord(workOrderEntity.getWorkOrderNumber(), workOrderEntity.getState(), now);
        }
    }*/

}
