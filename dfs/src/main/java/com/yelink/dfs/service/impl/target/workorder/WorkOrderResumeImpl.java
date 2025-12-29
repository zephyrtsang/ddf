package com.yelink.dfs.service.impl.target.workorder;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.entity.order.RecordWorkOrderResumeEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.service.order.RecordWorkOrderResumeService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 工单履历指标
 * @author shiqidi
 */
@Slf4j
@Service("workOrderResume")
public class WorkOrderResumeImpl implements MethodService {
    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private RecordWorkOrderResumeService recordWorkOrderResumeService;


    @Override
    public void deal(TargetModelEntity entity) {
        // 工单状态列表
        List<Integer> states = Arrays.asList(WorkOrderStateEnum.INVESTMENT.getCode(), WorkOrderStateEnum.HANG_UP.getCode());
        // 需要入库的工单号
        List<WorkOrderEntity> workOrders = workOrderService.lambdaQuery().in(WorkOrderEntity::getState, states).list();
        List<String> workOrderNumbers = workOrders.stream().map(WorkOrderEntity::getWorkOrderNumber).filter(Objects::nonNull).collect(Collectors.toList());
        if(CollUtil.isEmpty(workOrderNumbers)) {
            return;
        }
        // 各个工单的最后一条数据
        List<RecordWorkOrderResumeEntity> lastWorkOrderResumes = recordWorkOrderResumeService.batchQueryLast(workOrderNumbers);
        Map<String, RecordWorkOrderResumeEntity> numberLastWorkOrderResumeMap = lastWorkOrderResumes.stream()
                .collect(Collectors.toMap(RecordWorkOrderResumeEntity::getWorkOrderNumber, Function.identity()));

        // 逐条处理
        for(WorkOrderEntity workOrder: workOrders) {
            String workOrderNumber = workOrder.getWorkOrderNumber();
            if(StringUtils.isEmpty(workOrderNumber)) {
                continue;
            }
            RecordWorkOrderResumeEntity lastResume = numberLastWorkOrderResumeMap.get(workOrderNumber);
            recordWorkOrderResumeService.deal(workOrder, lastResume, null);
        }

    }



}
