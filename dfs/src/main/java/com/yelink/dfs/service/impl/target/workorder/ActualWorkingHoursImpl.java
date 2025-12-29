package com.yelink.dfs.service.impl.target.workorder;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderProcedureRelationEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.open.v1.workOrder.dto.WorkOrderDetailDTO;
import com.yelink.dfs.service.notice.InfoNoticeConfigService;
import com.yelink.dfs.service.order.WorkOrderProcedureRelationService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.dfs.service.target.record.RecordWorkOrderStateService;
import com.yelink.dfscommon.constant.dfs.notice.NoticeTypeEnum;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.dto.dfs.NoticeConfigBuilder;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


/**
 * @Description: 工单实际工时指标处理
 * @Author: zengzhengfu
 * @Date: 2022/6/27
 */
@Slf4j
@AllArgsConstructor
@Service(MethodConst.ACTUAL_WORKING_HOURS)
public class ActualWorkingHoursImpl implements MethodService {

    private RedisTemplate<String, Object> redisTemplate;
    private WorkOrderService workOrderService;
    private RecordWorkOrderStateService workOrderStateService;
    private InfoNoticeConfigService infoNoticeConfigService;
    private WorkOrderProcedureRelationService workOrderProcedureRelationService;

    @Override
    public void deal(TargetModelEntity entity) {
        //加锁，避免本次没处理完，下一个周期被触发，引起cpu飙高
        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(MethodConst.ACTUAL_WORKING_HOURS, 0, 20, TimeUnit.MINUTES);
        if (lockStatus == null || !lockStatus) {
            return;
        }

        try {
            dealWorkOrder();
        } catch (Exception e) {
            log.error("工单实际工时处理过程发送错误", e);
        } finally {
            redisTemplate.delete(MethodConst.ACTUAL_WORKING_HOURS);
        }

    }

    /**
     * 只刷新投产状态的工作时长
     */
    private void dealWorkOrder() {
        LambdaQueryWrapper<WorkOrderEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(WorkOrderEntity::getState, WorkOrderStateEnum.INVESTMENT.getCode());
        List<WorkOrderEntity> list = workOrderService.list(lambdaQueryWrapper);
        if (!CollectionUtils.isEmpty(list)) {
            for (WorkOrderEntity workOrderEntity : list) {
                try {
                    getWorkOrderProductDuration(workOrderEntity);
                } catch (Exception e) {
                    log.error("工单号：{}实际工时指标处理异常：", workOrderEntity.getWorkOrderNumber(), e);
                }
            }
        }
    }


    /**
     * 获取工单生产时长
     *
     * @param workOrderEntity
     */
    private void getWorkOrderProductDuration(WorkOrderEntity workOrderEntity) {
        //若 该工单没有完成状态，则是生产工单的 当前时间 与 投产状态 之间的时长
        //1.获取当前工单号在完工状态的最新时间
        //计算第一次投产到完成的时长(期间减去挂起的时长)
        Double workHours = workOrderStateService.getInvestmentToFinishedDuration(workOrderEntity.getWorkOrderNumber());
//                        工单的生产时长
        if (workHours < 0) {
            workHours = 0.0;
        }
        WorkOrderEntity workOrderEntityTemp = WorkOrderEntity.builder()
                .workOrderId(workOrderEntity.getWorkOrderId())
                .actualWorkingHours(workHours)
                .build();
        workOrderService.updateById(workOrderEntityTemp);

        //判断生产时长是否超时，是的话发生产超时通知
        Double outTime = workOrderService.getPlanWorkTimeOutByNumber(workOrderEntity.getWorkOrderNumber());
        if (outTime > 0.0) {
            List<WorkOrderProcedureRelationEntity> workOrderProcedureRelationEntities = workOrderProcedureRelationService.getWorkOrderProcedureRelationEntities(workOrderEntity.getWorkOrderNumber());
            String procedureIds = workOrderProcedureRelationEntities.stream().map(o -> String.valueOf(o.getProcedureId())).collect(Collectors.joining(Constant.SEP));
            String procedureNames = workOrderProcedureRelationEntities.stream().map(WorkOrderProcedureRelationEntity::getProcedureName).collect(Collectors.joining(Constant.SEP));

            WorkOrderDetailDTO detailDTO = WorkOrderDetailDTO.builder()
                    .workOrderNumber(workOrderEntity.getWorkOrderNumber())
                    .isShowMaterial(true)
                    .isShowWorkCenterAndProductBasicUnitInfo(true)
                    .build();
            WorkOrderEntity entity = workOrderService.getWorkOrderById(detailDTO);
            //生产超时
            NoticeConfigBuilder noticeConfigBuilder = NoticeConfigBuilder.builder()
                    .redisKey(NoticeTypeEnum.PRODUCT_TIME_OUT_NOTICE.getCode() + entity.getWorkOrderNumber())
                    .workOrderNumber(entity.getWorkOrderNumber())
                    .lineId(entity.getLineId())
                    .lineName(entity.getLineName())
                    .procedureId(procedureIds)
                    .procedureName(procedureNames)
                    .productOrderNumber(entity.getProductOrderNumber())
                    .materialCode(entity.getMaterialCode())
                    .materialName(entity.getMaterialFields().getName())
                    .workCenterName(entity.getWorkCenterName())
                    .productionBasicUnitName(entity.getProductionBasicUnitName())
                    .noticeType(NoticeTypeEnum.PRODUCT_TIME_OUT_NOTICE.getCode())
                    .build();
            infoNoticeConfigService.sendInfoNotice(noticeConfigBuilder);
        }
    }

}
