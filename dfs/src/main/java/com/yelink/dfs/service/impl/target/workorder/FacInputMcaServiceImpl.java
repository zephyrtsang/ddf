package com.yelink.dfs.service.impl.target.workorder;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.order.FacInputRecordEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.order.FacInputRecordService;
import com.yelink.dfs.service.order.OrderExecuteSeqService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.sensor.MemoryCalApplyService;
import com.yelink.dfscommon.entity.dfs.FacCalEuiEntity;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 工位投入数处理
 *
 * @author zengzhengfu
 * @Date 2021-03-03 15:47
 */
@Slf4j
@Service(Constant.FAC_INPUT_RECORD + Constant.MCA_SERVICE)
public class FacInputMcaServiceImpl implements MemoryCalApplyService {
    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private RedissonClient redissonClient;
    @Resource
    private FacInputRecordService facInputRecordService;
    @Resource
    private FacilitiesService facilitiesService;
    @Resource
    private OrderExecuteSeqService orderExecuteSeqService;
    @Lazy
    @Resource
    private FacInputMcaServiceImpl facInputMcaService;

    @Override
    public void deal(String eui, Integer currentCountId, double count, FacCalEuiEntity entity) {

        //查询正在报工的工单
        List<String> orderExecuteSeqEntities = orderExecuteSeqService.getCalOrder(entity.getDeviceId(), entity.getLineId(), false);

        // 如果无记录则直接返回
        if (CollectionUtils.isEmpty(orderExecuteSeqEntities)) {
            return;
        }
        String workOrderNumber = orderExecuteSeqEntities.get(0);

        RLock lock = redissonClient.getLock(RedisKeyPrefix.MEMORY_CAL_FAC_INPUT_WORK_ORDER + entity.getFid() + "_" + workOrderNumber);
        try {
            int waitTime = 30;
            int leaseTime = 30;
            if (lock.tryLock(waitTime, leaseTime, TimeUnit.SECONDS)) {
                //只有一个线程能该操作该工单（绑定多个计数器的情况）
                facInputMcaService.dealFacInput(count, entity, workOrderNumber);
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
    public void dealFacInput(double count, FacCalEuiEntity entity, String workOrderNumber) {
        Date now = new Date();
        WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);

        LambdaQueryWrapper<FacInputRecordEntity> facInputRecordWrapper = new LambdaQueryWrapper<>();
        facInputRecordWrapper.eq(FacInputRecordEntity::getWorkOrder, workOrderNumber)
                .eq(FacInputRecordEntity::getFid, entity.getFid());
        FacInputRecordEntity facInputRecordEntity = facInputRecordService.getOne(facInputRecordWrapper);
        if (facInputRecordEntity == null) {
            // 新增工位投入量记录
            FacInputRecordEntity build = FacInputRecordEntity.builder()
                    .fid(entity.getFid())
                    .workOrder(workOrderNumber)
                    .lastRecordTime(workOrder.getActualStartDate())
                    .inputRecordTime(now)
                    .inputCount(count)
                    .lossCount(0.0)
                    .defectCount(0.0)
                    .build();
            facInputRecordService.save(build);
        } else {
            // 更新工位投入量记录，投入量 = 上次投入累计量 + 新增的投入量
            LambdaUpdateWrapper<FacInputRecordEntity> facInputRecordUpdate = new LambdaUpdateWrapper<>();
            facInputRecordUpdate.eq(FacInputRecordEntity::getWorkOrder, workOrderNumber)
                    .eq(FacInputRecordEntity::getFid, entity.getFid())
                    .set(FacInputRecordEntity::getInputRecordTime, now)
                    .set(FacInputRecordEntity::getLastRecordTime, facInputRecordEntity.getInputRecordTime())
                    .set(FacInputRecordEntity::getInputCount, facInputRecordEntity.getInputCount() + count);
            facInputRecordService.update(facInputRecordUpdate);
        }
        //发送websocket
        facilitiesService.getFacCountByWorkOrder(workOrderNumber, entity.getFid());
    }


}
