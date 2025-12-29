package com.yelink.dfs.service.impl.target.workorder;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.order.OrderStateEnum;
import com.yelink.dfs.constant.order.WorkOrderCirculationStateEnum;
import com.yelink.dfs.constant.order.WorkOrderPlanStateEnum;
import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.entity.order.OrderWorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderProcedureRelationEntity;
import com.yelink.dfs.entity.product.CraftEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.ProcedureControllerConfigEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.open.v1.aksk.ams.ExtProductOrderInterface;
import com.yelink.dfs.open.v1.workOrder.dto.WorkOrderDetailDTO;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.notice.InfoNoticeConfigService;
import com.yelink.dfs.service.order.OrderWorkOrderService;
import com.yelink.dfs.service.order.WorkOrderProcedureRelationService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.product.CraftService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.product.ProcedureControllerConfigService;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.notice.NoticeTypeEnum;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.dto.OperationOrderDTO;
import com.yelink.dfscommon.dto.ams.open.order.ProductOrderSelectOpenDTO;
import com.yelink.dfscommon.dto.dfs.NoticeConfigBuilder;
import com.yelink.dfscommon.entity.ams.ProductOrderEntity;
import com.yelink.dfscommon.entity.ams.ProductOrderMaterialEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.utils.MathUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


/**
 * @Description: 工单流转时长指标处理
 * @Author: zengzhengfu
 * @Date: 2022/6/27
 */
@Slf4j
@AllArgsConstructor
@Service(MethodConst.CIRCULATION_DURATION)
public class OrderCirculationDurationImpl implements MethodService {

    private RedisTemplate<String, Object> redisTemplate;
    private CraftService craftService;
    private CraftProcedureService craftProcedureService;
    private WorkOrderService workOrderService;
    private OrderWorkOrderService orderWorkOrderService;
    private WorkOrderProcedureRelationService workOrderProcedureRelationService;
    private ProcedureControllerConfigService controllerConfigService;
    private MaterialService materialService;
    private InfoNoticeConfigService infoNoticeConfigService;
    //    private AssignmentInterface assignmentInterface;
    private WorkCenterService workCenterService;
    private final ExtProductOrderInterface extProductOrderInterface;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deal(TargetModelEntity entity) {
        //加锁，避免本次没处理完，下一个周期被触发，引起cpu飙高
        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(MethodConst.CIRCULATION_DURATION, 0, 20, TimeUnit.MINUTES);
        if (lockStatus == null || !lockStatus) {
            return;
        }

        try {
            dealCirculationDuration();
        } catch (Exception e) {
            log.error("订单指标处理过程发送错误", e);
        } finally {
            redisTemplate.delete(MethodConst.CIRCULATION_DURATION);
        }

    }

    private void dealCirculationDuration() {
        PageResult<ProductOrderEntity> page = extProductOrderInterface.getPage(ProductOrderSelectOpenDTO.builder().state(OrderStateEnum.RELEASED.getCode()).build());
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return;
        }

        for (ProductOrderEntity orderEntity : page.getRecords()) {
            try {
                dealOrderCirculationDuration(orderEntity);
            } catch (ResponseException e) {
                log.error("生产订单号：" + orderEntity.getProductOrderNumber() + "," + e.getMessage());
            } catch (Exception e) {
                log.error(orderEntity.getProductOrderNumber() + "计算流转时长报错：", e);
            }
        }
    }

    private void dealOrderCirculationDuration(ProductOrderEntity orderEntity) {
        //拿到订单对应物料的最小生产批量，TODO 后续需改成拿订单自己的最小生产批量
        ProductOrderMaterialEntity productOrderMaterialEntity = orderEntity.getProductOrderMaterials().get(0);
        MaterialEntity materialEntity = materialService.getSimpleMaterialByCode(productOrderMaterialEntity.getMaterialCode());
        if (materialEntity == null) {
            return;
        }
        Double minimumProductionLot = materialEntity.getMinimumProductionLot();
        //如果是0的话拿订单计划数量
        if (minimumProductionLot.equals(0.0)) {
            minimumProductionLot = orderEntity.getProductOrderMaterials().get(0).getPlanQuantity();
        }
        String key = RedisKeyPrefix.getProcedureLineModel(orderEntity.getProductOrderId());
        //通过缓存查询工序组
        List<ProcedureLineModel> procedureLineModelList = JSON.parseArray((String) redisTemplate.opsForValue().get(key), ProcedureLineModel.class);
        if (CollectionUtils.isEmpty(procedureLineModelList)) {
            //通过订单查询物料工序
            CraftEntity craft = craftService.getCraftByMaterialCode(productOrderMaterialEntity.getMaterialCode());
            if (craft == null) {
                return;
            }
            //工艺工序树
            List<CraftProcedureEntity> craftRouteTree = craftProcedureService.getCraftTree(craft.getCraftId());
            if (CollectionUtils.isEmpty(craftRouteTree)) {
                return;
            }
            //以生产订单为起点，聚合相同产线模型的工序，按工序排列
            //方便流转时长的计算
            procedureLineModelList = new ArrayList<>();
            List<Integer> procedures = new ArrayList<>();
            CraftProcedureEntity craftProcedure = craftRouteTree.get(0);
            procedures.add(craftProcedure.getId());
            procedureLineModelList.add(
                    ProcedureLineModel.builder().lineModelId(craftProcedure.getLineModelId()).craftProcedures(procedures).build()
            );
            if (!CollectionUtils.isEmpty(craftProcedure.getChildren())) {
                //子工序的递归处理
                dealSubProcedure(craftProcedure.getChildren().get(0), craftProcedure, procedureLineModelList);
            }

            redisTemplate.opsForValue().set(key, JSON.toJSONString(procedureLineModelList), 24, TimeUnit.HOURS);
        }
        //遍历每组工序
        Date lastActualEndDate = null;
        Double minimumProductionTotal = null;
        for (int i = 0; i < procedureLineModelList.size(); i++) {
            ProcedureLineModel procedureLineModel = procedureLineModelList.get(i);

            //条件1：关联该订单的工单
            List<OrderWorkOrderEntity> byOrderId = orderWorkOrderService.listByOrderId(orderEntity.getProductOrderId());
            List<Integer> workOrderIdCollect = byOrderId.stream().map(OrderWorkOrderEntity::getWorkOrderId).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(workOrderIdCollect)) {
                continue;
            }

            //条件2：关联该工艺工序的工单
            List<WorkOrderProcedureRelationEntity> workOrderProcedureRelationEntities = workOrderProcedureRelationService.lambdaQuery()
                    .in(WorkOrderProcedureRelationEntity::getCraftProcedureId, procedureLineModel.getCraftProcedures())
                    .in(WorkOrderProcedureRelationEntity::getWorkOrderId, workOrderIdCollect).list();

            List<String> workOrderNumberCollect = workOrderProcedureRelationEntities.stream().map(WorkOrderProcedureRelationEntity::getWorkOrderNumber).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(workOrderNumberCollect)) {
                continue;
            }

            //条件3：创建、取消的工单不计算在内
            List<WorkOrderEntity> workOrderEntities = workOrderService.lambdaQuery()
                    .in(WorkOrderEntity::getWorkOrderNumber, workOrderNumberCollect)
                    .notIn(WorkOrderEntity::getState, WorkOrderStateEnum.CREATED.getCode(), WorkOrderStateEnum.CANCELED.getCode())
                    .list();
            //获取最晚完成时间
            List<WorkOrderEntity> actualEndEntities = workOrderEntities.stream().filter(o -> o.getActualEndDate() != null).collect(Collectors.toList());
            //第一组需要刷新
            if (i == 0) {
                for (WorkOrderEntity workOrderEntity : workOrderEntities) {
                    LambdaUpdateWrapper<WorkOrderEntity> wrapper = new LambdaUpdateWrapper<>();
                    wrapper.eq(WorkOrderEntity::getWorkOrderId, workOrderEntity.getWorkOrderId());
                    if (WorkOrderStateEnum.RELEASED.getCode().equals(workOrderEntity.getState())) {
                        //流转状态变为可流转
                        if (WorkOrderCirculationStateEnum.UNABLE.getCode().equals(workOrderEntity.getCirculationState())) {
                            wrapper.set(WorkOrderEntity::getCirculationState, WorkOrderCirculationStateEnum.ENABE.getCode());
                            workOrderService.update(wrapper);
                        }
                        //排产状态变为可排产
                        if (WorkOrderPlanStateEnum.UNABLE.getCode().equals(workOrderEntity.getPlanState())) {
                            wrapper.set(WorkOrderEntity::getPlanState, WorkOrderPlanStateEnum.ENABE.getCode());
                            workOrderService.update(wrapper);
                        }
                    } else {
                        //流转状态变为已流转
                        wrapper.set(WorkOrderEntity::getCirculationState, WorkOrderCirculationStateEnum.PLANED.getCode());
                        workOrderService.update(wrapper);
                    }
                    //如果选择了产线或者有关联作业工单，排产状态改为已排产
                    if (workOrderEntity.getLineId() != null) {
                        wrapper.set(WorkOrderEntity::getPlanState, WorkOrderPlanStateEnum.PLANED.getCode());
                        workOrderService.update(wrapper);
                    }
                    //作业工单模式下有作业工单就为已排产
                    /*if (workCenterService.isOperationWorkOrder(workOrderEntity.getWorkOrderId())) {
                        ResponseData response = assignmentInterface.getOperationOrder(workOrderEntity.getWorkOrderNumber());
                        List<OperationOrderDTO> operationOrder = JacksonUtil.getResponseArray(response, OperationOrderDTO.class);
                        if (!CollectionUtils.isEmpty(operationOrder)) {
                            wrapper.set(WorkOrderEntity::getPlanState, WorkOrderPlanStateEnum.PLANED.getCode());
                            workOrderService.update(wrapper);
                        }
                    }*/
                }
            }
            //第一组不需要计算流转时长
            if (i != 0) {
                ProcedureLineModel prevProcedureLineModel = procedureLineModelList.get(i - 1);
                // 获取上一个工序组的第一道工序
                Integer prevFirstCraftProcedureId = prevProcedureLineModel.getCraftProcedures().get(0);
                LambdaQueryWrapper<CraftProcedureEntity> qw = new LambdaQueryWrapper<>();
                qw.eq(CraftProcedureEntity::getId, prevFirstCraftProcedureId);
                CraftProcedureEntity prevEntity = craftProcedureService.getOne(qw);

                for (WorkOrderEntity workOrderEntity : workOrderEntities) {
                    List<WorkOrderProcedureRelationEntity> collect = workOrderProcedureRelationEntities.stream().filter(o -> o.getWorkOrderNumber().equals(workOrderEntity.getWorkOrderNumber())).collect(Collectors.toList());
                    Integer procedureId = CollectionUtils.isEmpty(collect) ? null : collect.get(0).getProcedureId();
                    String procedureName = CollectionUtils.isEmpty(collect) ? null : collect.get(0).getCraftProcedureName();

                    //已经(投产、挂起、完成、关闭)且有流转时长则不用计算
                    if (WorkOrderStateEnum.RELEASED.getCode().equals(workOrderEntity.getState()) || workOrderEntity.getCirculationDuration() == null) {
                        Date actualStartDate = workOrderEntity.getActualStartDate();
                        if (actualStartDate == null) {
                            actualStartDate = new Date();
                        }
                        //上一组工序有结束时间才计算
                        if (lastActualEndDate != null) {
                            long circulationDuration = actualStartDate.getTime() < lastActualEndDate.getTime() ? 0 :
                                    actualStartDate.getTime() - lastActualEndDate.getTime();

                            Double circulationDurationDouble = MathUtil.round((double) circulationDuration / 1000 / 60 / 60, 3);
                            LambdaUpdateWrapper<WorkOrderEntity> wrapper = new LambdaUpdateWrapper<>();
                            wrapper.set(WorkOrderEntity::getCirculationDuration, circulationDurationDouble)
                                    .eq(WorkOrderEntity::getWorkOrderId, workOrderEntity.getWorkOrderId());
                            //流转状态变为可流转
                            if (WorkOrderCirculationStateEnum.UNABLE.getCode().equals(workOrderEntity.getCirculationState())) {
                                wrapper.set(WorkOrderEntity::getCirculationState, WorkOrderCirculationStateEnum.ENABE.getCode());
                            }
                            workOrderService.update(wrapper);
                            // 工单的流转时长，如超出标准流转时长，触发消息通知
                            // 如果存在多个工序，则取该工序组第一道工序的标准流转时长
                            try {
                                circulationDurationJudge(procedureLineModel, procedureId, procedureName, workOrderEntity, prevEntity, orderEntity);
                            } catch (Exception e) {
                                log.error("流转时长消息通知异常：", e);
                            }
                        }

                    }
                    //已经(投产、挂起、完成、关闭),流转状态不是已流转的都需要改成已流转,排产状态不是已排产的都要改成已排产
                    if (!WorkOrderStateEnum.RELEASED.getCode().equals(workOrderEntity.getState())) {
                        LambdaUpdateWrapper<WorkOrderEntity> wrapper = new LambdaUpdateWrapper<>();
                        wrapper.set(WorkOrderEntity::getCirculationState, WorkOrderCirculationStateEnum.PLANED.getCode())
                                .eq(WorkOrderEntity::getWorkOrderId, workOrderEntity.getWorkOrderId());
                        if (!WorkOrderCirculationStateEnum.PLANED.getCode().equals(workOrderEntity.getCirculationState())) {
                            wrapper.set(WorkOrderEntity::getCirculationState, WorkOrderCirculationStateEnum.PLANED.getCode());
                            workOrderService.update(wrapper);
                        }

                    }
                    //如果上一组工序的完成数达到订单的最小生产批量或者已经完成，并且当前工单并没有选择产线(作业工单模式下未绑定作业工单)，触发取料和送料通知
                    List<OperationOrderDTO> operationOrder = null;
                    /*if (workCenterService.isOperationWorkOrder(workOrderEntity.getWorkOrderId())) {
                        ResponseData response = assignmentInterface.getOperationOrder(workOrderEntity.getWorkOrderNumber());
                        operationOrder = JacksonUtil.getResponseArray(response, OperationOrderDTO.class);
                    }*/
                    if ((minimumProductionTotal >= minimumProductionLot || lastActualEndDate != null)) {
                        if (WorkOrderStateEnum.RELEASED.getCode().equals(workOrderEntity.getState())) {
                            WorkOrderEntity entity = getWorkOrderEntity(workOrderEntity);
                            //取料通知和送料通知
                            //取料通知
                            NoticeConfigBuilder noticeConfigBuilder = NoticeConfigBuilder.builder()
                                    .workOrderNumber(entity.getWorkOrderNumber())
                                    .lineId(entity.getLineId())
                                    .lineName(entity.getLineName())
                                    .noticeType(NoticeTypeEnum.TAKE_MATERIAL_NOTICE.getCode())
                                    .procedureId(String.valueOf(procedureId))
                                    .procedureName(procedureName)
                                    .preProcedureName(prevEntity.getProcedureName())
                                    .productOrderNumber(orderEntity.getProductOrderNumber())
                                    .productionQuantity(minimumProductionTotal)
                                    .materialCode(entity.getMaterialCode())
                                    .materialName(materialEntity.getName())
                                    .workCenterName(entity.getWorkCenterName())
                                    .productionBasicUnitName(entity.getProductionBasicUnitName())
                                    .redisKey(NoticeTypeEnum.TAKE_MATERIAL_NOTICE.getCode() + entity.getWorkOrderNumber() + procedureId)
                                    .build();
                            infoNoticeConfigService.sendInfoNotice(noticeConfigBuilder);
                            //送料通知
                            NoticeConfigBuilder noticeConfigBuilderTwo = NoticeConfigBuilder.builder()
                                    .workOrderNumber(entity.getWorkOrderNumber())
                                    .lineId(entity.getLineId())
                                    .lineName(entity.getLineName())
                                    .noticeType(NoticeTypeEnum.SEND_MATERIAL_NOTICE.getCode())
                                    .procedureId(String.valueOf(prevEntity.getProcedureId()))
                                    .procedureName(prevEntity.getProcedureName())
                                    .backProcedureName(procedureName)
                                    .productOrderNumber(orderEntity.getProductOrderNumber())
                                    .productionQuantity(minimumProductionTotal)
                                    .materialCode(entity.getMaterialCode())
                                    .materialName(materialEntity.getName())
                                    .workCenterName(entity.getWorkCenterName())
                                    .productionBasicUnitName(entity.getProductionBasicUnitName())
                                    .redisKey(NoticeTypeEnum.SEND_MATERIAL_NOTICE.getCode() + entity.getWorkOrderNumber() + procedureId)
                                    .build();
                            infoNoticeConfigService.sendInfoNotice(noticeConfigBuilderTwo);
                        }
                        if (workOrderEntity.getLineId() == null && CollectionUtils.isEmpty(operationOrder)) {
                            if (!workOrderEntity.getPlanState().equals(WorkOrderPlanStateEnum.ENABE.getCode())) {
                                //刷新排产状态
                                LambdaUpdateWrapper<WorkOrderEntity> wrapper = new LambdaUpdateWrapper<>();
                                wrapper.set(WorkOrderEntity::getPlanState, WorkOrderPlanStateEnum.ENABE.getCode())
                                        .eq(WorkOrderEntity::getWorkOrderId, workOrderEntity.getWorkOrderId());
                                workOrderService.update(wrapper);
                            }
                        } else if (workOrderEntity.getLineId() != null || !CollectionUtils.isEmpty(operationOrder)) {
                            //选了产线或者关联作业工单不为空的，排产状态变为已排产
                            if (!workOrderEntity.getPlanState().equals(WorkOrderPlanStateEnum.PLANED.getCode())) {
                                //刷新排产状态为已排产
                                LambdaUpdateWrapper<WorkOrderEntity> wrapper = new LambdaUpdateWrapper<>();
                                wrapper.set(WorkOrderEntity::getPlanState, WorkOrderPlanStateEnum.PLANED.getCode())
                                        .eq(WorkOrderEntity::getWorkOrderId, workOrderEntity.getWorkOrderId());
                                workOrderService.update(wrapper);
                            }
                        }
                    } else if (!workOrderEntity.getPlanState().equals(WorkOrderPlanStateEnum.UNABLE.getCode())) {
                        //刷新排产状态为不可排产
                        LambdaUpdateWrapper<WorkOrderEntity> wrapper = new LambdaUpdateWrapper<>();
                        wrapper.set(WorkOrderEntity::getPlanState, WorkOrderPlanStateEnum.UNABLE.getCode())
                                .eq(WorkOrderEntity::getWorkOrderId, workOrderEntity.getWorkOrderId());
                        workOrderService.update(wrapper);
                    }

                }
            }
            //没有全部结束，则不需要计算则为空，即下道工序流转时长为空
            if (CollectionUtils.isEmpty(actualEndEntities) || actualEndEntities.size() != workOrderEntities.size()) {
                lastActualEndDate = null;
            } else {
                lastActualEndDate = actualEndEntities.stream().max(Comparator.comparing(WorkOrderEntity::getActualEndDate)).get().getActualEndDate();
            }
            minimumProductionTotal = workOrderEntities.stream().mapToDouble(WorkOrderEntity::getFinishCount).sum();
        }
    }

    /**
     * 获取工单
     *
     * @param
     * @return
     */
    private WorkOrderEntity getWorkOrderEntity(WorkOrderEntity workOrderEntity) {
        WorkOrderDetailDTO detailDTO = WorkOrderDetailDTO.builder()
                .workOrderNumber(workOrderEntity.getWorkOrderNumber())
                // 关联的工作中心及生产基本单元
                .isShowWorkCenterAndProductBasicUnitInfo(true)
                .build();
        return workOrderService.getWorkOrderById(detailDTO);
    }

    /**
     * 工单的流转时长，如超出标准流转时长，触发消息通知
     * 如果存在多个工序，则取该工序组第一道工序的标准流转时长
     */
    private void circulationDurationJudge(ProcedureLineModel procedureLineModel,
                                          Integer procedureId,
                                          String procedureName,
                                          WorkOrderEntity workOrderEntity,
                                          CraftProcedureEntity prevEntity,
                                          ProductOrderEntity orderEntity) {
        Integer thisFirstCraftProcedureId = procedureLineModel.getCraftProcedures().get(0);
        LambdaQueryWrapper<ProcedureControllerConfigEntity> controllerWrapper = new LambdaQueryWrapper<>();
        controllerWrapper.eq(ProcedureControllerConfigEntity::getCraftProcedureId, thisFirstCraftProcedureId);
        ProcedureControllerConfigEntity controllerConfigEntity = controllerConfigService.getOne(controllerWrapper);
        if (controllerConfigEntity == null) {
            return;
        }
        double standardCirculationDuration = controllerConfigEntity.getStandardCirculationDuration();
        Double diff = workOrderService.getCirculationTimeOutByNumber(workOrderEntity.getWorkOrderNumber());
        if (standardCirculationDuration != 0 && diff > 0.0) {
            WorkOrderEntity entity = getWorkOrderEntity(workOrderEntity);
            //发送取料超时和送料超时通知
            //取料超时
            NoticeConfigBuilder noticeConfigBuilder = NoticeConfigBuilder.builder()
                    .workOrderNumber(entity.getWorkOrderNumber())
                    .lineId(entity.getLineId())
                    .lineName(entity.getLineName())
                    .noticeType(NoticeTypeEnum.TAKE_MATERIAL_TIME_OUT_NOTICE.getCode())
                    .procedureId(String.valueOf(procedureId))
                    .procedureName(procedureName)
                    .preProcedureName(prevEntity.getProcedureName())
                    .productOrderNumber(orderEntity.getProductOrderNumber())
                    .materialCode(entity.getMaterialCode())
                    .materialName(entity.getMaterialFields().getName())
                    .workCenterName(entity.getWorkCenterName())
                    .productionBasicUnitName(entity.getProductionBasicUnitName())
                    .redisKey(NoticeTypeEnum.TAKE_MATERIAL_TIME_OUT_NOTICE.getCode() + entity.getWorkOrderNumber() + procedureId)
                    .build();
            infoNoticeConfigService.sendInfoNotice(noticeConfigBuilder);
            //送料超时
            NoticeConfigBuilder noticeConfigBuilderTwo = NoticeConfigBuilder.builder()
                    .workOrderNumber(entity.getWorkOrderNumber())
                    .lineId(entity.getLineId())
                    .lineName(entity.getLineName())
                    .noticeType(NoticeTypeEnum.SEND_MATERIAL_TIME_OUT_NOTICE.getCode())
                    .procedureId(String.valueOf(prevEntity.getProcedureId()))
                    .procedureName(prevEntity.getProcedureName())
                    .backProcedureName(procedureName)
                    .productOrderNumber(orderEntity.getProductOrderNumber())
                    .materialCode(entity.getMaterialCode())
                    .materialName(entity.getMaterialFields().getName())
                    .workCenterName(entity.getWorkCenterName())
                    .productionBasicUnitName(entity.getProductionBasicUnitName())
                    .redisKey(NoticeTypeEnum.SEND_MATERIAL_TIME_OUT_NOTICE.getCode() + entity.getWorkOrderNumber() + procedureId)
                    .build();
            infoNoticeConfigService.sendInfoNotice(noticeConfigBuilderTwo);

            //刷新流转状态为超时
            if (!WorkOrderCirculationStateEnum.OVER.getCode().equals(entity.getCirculationState())) {
                LambdaUpdateWrapper<WorkOrderEntity> wrapper = new LambdaUpdateWrapper<>();
                wrapper.set(WorkOrderEntity::getCirculationState, WorkOrderCirculationStateEnum.OVER.getCode())
                        .eq(WorkOrderEntity::getWorkOrderId, entity.getWorkOrderId());
                workOrderService.update(wrapper);
            }

        }
    }


    private void dealSubProcedure(CraftProcedureEntity children, CraftProcedureEntity father, List<ProcedureLineModel> procedureLineModelList) {
        if (father.getLineModelId() == null) {
            throw new ResponseException("工序:" + father.getProcedureName() + "产线模型为空的工序，不计算流转时长");
        }
        //上级工序对应的产线模型一致
        if (father.getLineModelId().equals(children.getLineModelId())) {
            procedureLineModelList.get(procedureLineModelList.size() - 1).getCraftProcedures().add(children.getId());
        } else {
            //不一致，则新建一个对象
            List<Integer> procedures = new ArrayList<>();
            procedures.add(children.getId());
            procedureLineModelList.add(
                    ProcedureLineModel.builder().lineModelId(children.getLineModelId()).craftProcedures(procedures).build()
            );
        }
        if (!CollectionUtils.isEmpty(children.getChildren())) {
            dealSubProcedure(children.getChildren().get(0), children, procedureLineModelList);
        }
    }

    /**
     * 工序组
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    private static class ProcedureLineModel {
        //工序
        private List<Integer> craftProcedures;
        //产线模型id
        private Integer lineModelId;


    }

}
