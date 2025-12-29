package com.yelink.dfs.service.impl.target.limit;

import com.yelink.dfs.constant.target.TargetLimitActionEnum;
import com.yelink.dfs.entity.order.RecordWorkOrderDayCountEntity;
import com.yelink.dfs.event.LimitWorkOrderDayCountDeleteEvent;
import com.yelink.dfs.event.LimitWorkOrderDayCountUpdateEvent;
import com.yelink.dfs.event.listener.LimitWorkOrderDayCountListener;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 工单指标限制器
 * @author idea
 */
@Service
@Slf4j
public class WorkOrderTargetLimitHandler extends AbstractTargetLimitHandler implements LimitWorkOrderDayCountListener {

    @Resource
    private WorkOrderService workOrderService;

    @Override
    protected String uniName() {
        return "WO";
    }


    @Override
    public void dayCountUpdateListener(LimitWorkOrderDayCountUpdateEvent event) {
        if(event.getOldEntity() == null) {
            return;
        }
        redisTemplate.opsForValue().set(
                buildRedisPrefix(TargetLimitActionEnum.UPDATE, event.getOldEntity().getWorkOrderNumber()),
                DateUtil.dateTimeStr(new Date())
        );

    }

    @Override
    public void dayCountDeleteListener(LimitWorkOrderDayCountDeleteEvent event) {
        List<String> workOrderNumbers = event.getChangeProp(RecordWorkOrderDayCountEntity::getWorkOrderNumber);
        for (String workOrderNumber : workOrderNumbers) {
            redisTemplate.delete(buildRedisPrefix(TargetLimitActionEnum.UPDATE, workOrderNumber));
        }
    }

    @Override
    protected List<OriginData> buildLatestData() {
        return workOrderService.list().stream()
                .map(e -> OriginData.builder().code(e.getWorkOrderNumber()).updateTime(e.getUpdateDate()).build())
                .collect(Collectors.toList());
    }
}
