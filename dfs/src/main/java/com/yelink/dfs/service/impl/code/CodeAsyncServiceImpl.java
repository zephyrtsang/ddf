package com.yelink.dfs.service.impl.code;

import cn.hutool.core.bean.BeanUtil;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordEntity;
import com.yelink.dfs.entity.code.dto.ProductFlowCodeEndDTO;
import com.yelink.dfs.event.ProductFlowCodeEndEvent;
import com.yelink.dfs.service.code.ProductFlowCodeRecordService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2022-04-11 10:43
 */
@Service
@Slf4j
@AllArgsConstructor
public class CodeAsyncServiceImpl {

    private ProductFlowCodeRecordService productFlowCodeRecordService;
    private RedisTemplate redisTemplate;
    private ApplicationContext applicationContext;
    /**
     * 补全该工位上一次扫码的结束时间
     *
     * @param fid
     * @param date
     */
    @Async
    public void complementEndTime(Integer fid, Date date) {
        //分布式锁
        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.COMPLEMENT_END_TIME + fid , new Date(), 1, TimeUnit.MINUTES);
        if (lockStatus == null || !lockStatus) {
            return;
        }
        try {
            List<ProductFlowCodeRecordEntity> list = productFlowCodeRecordService.lambdaQuery()
                    .eq(ProductFlowCodeRecordEntity::getFacId, fid)
                    .isNull(ProductFlowCodeRecordEntity::getEndTime).list();
            if(!CollectionUtils.isEmpty(list)) {
                list.forEach(e -> e.setEndTime(date));
                productFlowCodeRecordService.updateBatchById(list);
                // 发送一条消息
                applicationContext.publishEvent(new ProductFlowCodeEndEvent(this, BeanUtil.copyProperties(list.get(0), ProductFlowCodeEndDTO.class)));
            }
        } finally {
            redisTemplate.delete(RedisKeyPrefix.COMPLEMENT_END_TIME + fid);
        }
    }


//    public void reportLine(String workOrderNumber, Date date){
//        //分布式锁
//        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.REPORT_LINE_MCA + workOrderNumber + date, new Date(), 1, TimeUnit.MINUTES);
//        if (lockStatus == null || !lockStatus) {
//            return;
//        }
//        try {
//            Thread.sleep(10000);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//        try {
//            WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
//            Double finishCount = recordWorkOrderDayCountMapper.selectReportCount(workOrderNumber, null);
//            ;
//            //更新自动报工记录成功，更新工单
//            WorkOrderEntity build = WorkOrderEntity.builder().workOrderId(workOrder.getWorkOrderId())
//                    .finishCount(finishCount).build();
//            build.setProgress(build.getFinishCount() / getQuantity(workOrder));
//            workOrderService.updateById(build);
//
//            //更新工单每日完成量
//            workOrder.setFinishCount(build.getFinishCount());
//
//            recordWorkOrderDayCountService.updateWorkOrderDayCountFlowCode(workOrder, date);
//
//            //更新投入产出表(一分钟一条)
//            //recordLineInputOutputOrderService.insertPerMin(now, workOrder.getLineId(), workOrder.getWorkOrderNumber(), null, build.getFinishCount());
//            //发送websocket消息
//            workOrderService.sendWebSocket(workOrderNumber);
//
//        } finally {
//            redisTemplate.delete(RedisKeyPrefix.REPORT_LINE_MCA + workOrderNumber + date);
//        }
//    }
}
