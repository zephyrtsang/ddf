package com.yelink.dfs.service.impl.target.workorder;

import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.order.OrderExecuteSeqService;
import com.yelink.dfs.service.order.RecordWorkOrderDayCountService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.sensor.MemoryCalApplyService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.entity.dfs.FacCalEuiEntity;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 工位投入数处理
 *
 * @author zengzhengfu
 * @Date 2021-03-03 15:47
 */
@Slf4j
@Service(Constant.INPUT_RECORD + Constant.MCA_SERVICE)
public class InputMcaServiceImpl implements MemoryCalApplyService {

    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private RedissonClient redissonClient;
    //    @Resource
//    private AssignmentInterface assignmentInterface;
    @Resource
    protected RecordWorkOrderDayCountService recordWorkOrderDayCountService;
    @Resource
    private WorkCenterService workCenterService;
    @Resource
    private OrderExecuteSeqService orderExecuteSeqService;

    @Override
    public void deal(String eui, Integer currentCountId, double count, FacCalEuiEntity entity) {

        /*if (Boolean.TRUE.equals(workCenterService.isOperationByLineId(entity.getLineId()))) {
            //作业工单特性
            assignmentInterface.inputRecordMemoryCal(eui, currentCountId, count, entity.getLineId());
            return;
        }*/

        //查询正在报工的工单
        List<String> orderExecuteSeqEntities = orderExecuteSeqService.getCalOrder(entity.getDeviceId(), entity.getLineId(), false);

        // 如果无记录则直接返回
        if (CollectionUtils.isEmpty(orderExecuteSeqEntities)) {
            return;
        }
        String workOrderNumber = orderExecuteSeqEntities.get(0);

        RLock lock = redissonClient.getLock(RedisKeyPrefix.MEMORY_CAL_INPUT_WORK_ORDER + workOrderNumber);
        try {
            int waitTime = 30;
            int leaseTime = 30;
            if (lock.tryLock(waitTime, leaseTime, TimeUnit.SECONDS)) {
                //只有一个线程能该操作该工单（绑定多个计数器的情况）
                InputMcaServiceImpl inputMcaService = SpringUtil.getBean(InputMcaServiceImpl.class);
                inputMcaService.dealInput(eui, currentCountId, count, workOrderNumber);
                //解锁
                if (lock.isHeldByCurrentThread()) {
                    lock.unlock();
                }
            }
        } catch (Exception e) {
            //解锁
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
            log.error("", e);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void dealInput(String eui, Integer currentCountId, double count, String workOrderNumber) {
        if (!isExecute(workOrderNumber)) {
            return;
        }
        WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
        Double inputTotal = workOrder.getInputTotal();
        inputTotal = inputTotal == null ? 0 : inputTotal;

        count = getCountOfDiffScenarios(count, workOrder);

        WorkOrderEntity build = WorkOrderEntity.builder().workOrderId(workOrder.getWorkOrderId()).inputTotal(inputTotal + count).build();
        workOrderService.updateById(build);

        workOrder.setInputTotal(build.getInputTotal());
        recordWorkOrderDayCountService.updateWorkOrderDayInput(workOrder);
    }

    /**
     * 该方法供子类进行逻辑判断
     *
     * @param workOrderNumber
     * @return
     */
    protected boolean isExecute(String workOrderNumber) {
        return true;
    }

    /**
     * 该方法供子类进行数量转换
     *
     * @param count
     * @param workOrder
     * @return
     */
    protected Double getCountOfDiffScenarios(Double count, WorkOrderEntity workOrder) {
        return count;
    }

}
