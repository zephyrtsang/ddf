package com.yelink.dfs.service.impl.intelligentcreation.production;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.yelink.dfs.entity.intelligentcreation.production.ProcedureHoursDetailVO;
import com.yelink.dfs.entity.intelligentcreation.production.ProcedureHoursVO;
import com.yelink.dfs.entity.intelligentcreation.production.ProcedureProcessVO;
import com.yelink.dfs.entity.intelligentcreation.production.ProcessDetailsVO;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderDayCountEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderProcedureRelationEntity;
import com.yelink.dfs.entity.order.dto.OperationOrderDTO;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.open.v1.aksk.ams.ExtProductOrderInterface;
import com.yelink.dfs.service.intelligentcreation.production.ProductionOrderProgressService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.order.OrderWorkOrderService;
import com.yelink.dfs.service.order.RecordWorkOrderLineDayCountService;
import com.yelink.dfs.service.order.WorkOrderProcedureRelationService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.OrderNumTypeEnum;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.dto.ams.open.order.ProductOrderDetailDTO;
import com.yelink.dfscommon.entity.ams.ProductOrderEntity;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.MathUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author xiong
 * @Date 2022/5/26 11:35
 */
@Slf4j
@Service
@AllArgsConstructor
public class ProductionOrderProgressServiceImpl implements ProductionOrderProgressService {
    private SysUserService userService;
    private WorkOrderService workOrderService;
    private ProductionLineService lineService;
    //    private AssignmentInterface assignmentInterface;
    private OrderWorkOrderService orderWorkOrderService;
    private CraftProcedureService craftProcedureService;
    private WorkOrderProcedureRelationService workOrderProcedureRelationService;
    private WorkCenterService workCenterService;
    private ExtProductOrderInterface extProductOrderInterface;
    private RecordWorkOrderLineDayCountService recordWorkOrderLineDayCountService;

    /**
     * 获取工艺路线
     *
     * @param materialCode
     * @return
     */
    @Override
    public List<CraftProcedureEntity> getCraftProcedureList(String materialCode, List<WorkOrderEntity> workOrders) {
        List<CraftProcedureEntity> craftProcedureEntities = craftProcedureService.getCraftProcedureListByMaterialCode(materialCode);
        //排序
        HashMap<Integer, CraftProcedureEntity> map = new HashMap<>();
        craftProcedureEntities.forEach(o -> map.put(o.getId(), o));
        List<CraftProcedureEntity> entities = new ArrayList<>();
        Map<String, WorkOrderEntity> workOrderMap = workOrders.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, o -> o));
        for (CraftProcedureEntity procedureEntity : craftProcedureEntities) {
            addProcedureList(map, entities, procedureEntity);
            setProcedureColor(procedureEntity, workOrderMap);
        }
        return entities;
    }

    /**
     * 处理工序展示颜色
     *
     * @param procedureEntity
     * @param workOrderMap
     */
    private void setProcedureColor(CraftProcedureEntity procedureEntity, Map<String, WorkOrderEntity> workOrderMap) {
        if (CollectionUtils.isEmpty(workOrderMap)) {
            procedureEntity.setColorState(0);
            return;
        }
        LambdaQueryWrapper<WorkOrderProcedureRelationEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkOrderProcedureRelationEntity::getCraftProcedureId, procedureEntity.getId())
                .in(WorkOrderProcedureRelationEntity::getWorkOrderNumber, workOrderMap.keySet());
        List<WorkOrderProcedureRelationEntity> list = workOrderProcedureRelationService.list(wrapper);
        double planQuantitySum = 0;
        double finishCountSum = 0;
        for (WorkOrderProcedureRelationEntity entity : list) {
            WorkOrderEntity orderEntity = workOrderMap.get(entity.getWorkOrderNumber());
            planQuantitySum = planQuantitySum + orderEntity.getPlanQuantity();
            finishCountSum = orderEntity.getFinishCount() == null ? finishCountSum : finishCountSum + orderEntity.getFinishCount();
        }
        Integer colorState = finishCountSum == 0 ? 0 : finishCountSum < planQuantitySum ? 1 : 2;
        procedureEntity.setColorState(colorState);
    }


    /**
     * 递归查找父级工序并添加到list
     *
     * @param map
     * @param list
     * @param procedureEntity
     */
    private void addProcedureList(HashMap<Integer, CraftProcedureEntity> map, List<CraftProcedureEntity> list, CraftProcedureEntity procedureEntity) {
        if (list.contains(procedureEntity)) {
            return;
        }
        String supProcedureId = procedureEntity.getSupProcedureId();
        if (StringUtils.isBlank(supProcedureId)) {
            list.add(procedureEntity);
            return;
        }
        //父级id
        List<String> ids = Arrays.stream(supProcedureId.split(",")).collect(Collectors.toList());
        for (String id : ids) {
            if (map.containsKey(Integer.valueOf(id))) {
                //父级实体
                CraftProcedureEntity entity = map.get(Integer.valueOf(id));
                addProcedureList(map, list, entity);
            }
        }
        list.add(procedureEntity);
    }


    @Override
    public ProcessDetailsVO getProcedureDetail(String productionOrderNumber, Integer craftProcedureId) {
        List<WorkOrderEntity> workOrderEntityList = getWorkOrderListByOrderNumber(productionOrderNumber);
        if (CollectionUtils.isEmpty(workOrderEntityList)) {
            return null;
        }
        //获取工序对应的工单信息并组装成展示的对象，存在多个工单的情况则将所有记录求和
        List<ProcessDetailsVO> processDetails = getProcessDetailsVOList(craftProcedureId, workOrderEntityList);
        if (CollectionUtils.isEmpty(processDetails)) {
            return null;
        }
        processDetails.sort(Comparator.comparing(ProcessDetailsVO::getPlanEndDate, Comparator.nullsFirst(Date::compareTo)).reversed());
        Date planStartDate = processDetails.get(0).getPlanStartDate();
        processDetails.sort(Comparator.comparing(ProcessDetailsVO::getPlanEndDate, Comparator.nullsLast(Date::compareTo)));
        Date planEndDate = processDetails.get(0).getPlanEndDate();
        List<RecordWorkOrderDayCountEntity> allReportList = new ArrayList<>();
        List<OperationOrderDTO> allOperationOrders = new ArrayList<>();
        processDetails.forEach(o -> allReportList.addAll(o.getReportList()));
        processDetails.forEach(o -> allOperationOrders.addAll(o.getOperationOrderList()));
        double plannedQuantity = processDetails.stream().filter(o -> o.getPlannedQuantity() != null).mapToDouble(ProcessDetailsVO::getPlannedQuantity).sum();
        double finishQuantity = processDetails.stream().filter(o -> o.getFinishQuantity() != null).mapToDouble(ProcessDetailsVO::getFinishQuantity).sum();
        double unqualifiedQuantity = processDetails.stream().filter(o -> o.getUnqualifiedQuantity() != null).mapToDouble(ProcessDetailsVO::getUnqualifiedQuantity).sum();
        double progress = 0;
        if (plannedQuantity != 0 && finishQuantity != 0) {
            progress = MathUtil.divideDouble(finishQuantity, plannedQuantity, 4);
        }
        String workOrderNumbers = processDetails.stream().map(ProcessDetailsVO::getWorkOrderNumber).collect(Collectors.joining(","));
        String lineModelNames = processDetails.stream().map(ProcessDetailsVO::getLineModelName).collect(Collectors.joining(","));
        return ProcessDetailsVO.builder()
                .planStartDate(planStartDate)
                .planEndDate(planEndDate)
                .workOrderNumber(workOrderNumbers)
                .craftProcedureName(processDetails.get(0).getCraftProcedureName())
                .lineModelName(lineModelNames)
                .progress(progress)
                .plannedQuantity(plannedQuantity)
                .finishQuantity(finishQuantity)
                .unqualifiedQuantity(unqualifiedQuantity)
                .reportList(allReportList)
                .operationOrderList(allOperationOrders)
                .build();
    }

    @Override
    public List<ProcedureProcessVO> getProcedureProgress(String productionOrderNumber) {
        //1.根据生产订单获取对应的生产工单
        List<WorkOrderEntity> workOrderEntities = getWorkOrderListByOrderNumber(productionOrderNumber);
        if (CollectionUtils.isEmpty(workOrderEntities)) {
            return new ArrayList<>();
        }
        List<ProcedureProcessVO> processList = new ArrayList<>();
        List<CraftProcedureEntity> craftProcedures = new ArrayList<>();
        //2.遍历生产工单获取对应的工序列表
        for (WorkOrderEntity entity : workOrderEntities) {
            // 工单关联的工艺工序
            List<CraftProcedureEntity> craftProcedureEntityList = workOrderProcedureRelationService.getCraftProcedureListByWorkOrderNumber(entity.getWorkOrderNumber());
            if (CollectionUtils.isEmpty(craftProcedureEntityList)) {
                continue;
            }
            craftProcedures.addAll(craftProcedureEntityList);
            for (CraftProcedureEntity craftProcedureEntity : craftProcedureEntityList) {
                ProcedureProcessVO build = ProcedureProcessVO.builder()
                        .craftProcedureId(craftProcedureEntity.getId())
                        .craftProcedureName(craftProcedureEntity.getProcedureName())
                        .craftProcedureAlias(craftProcedureEntity.getAlias())
                        .finishQuantity(entity.getFinishCount())
                        .unqualifiedQuantity(entity.getUnqualified())
                        .plannedQuantity(entity.getPlanQuantity())
                        //流转数量
                        .inStockCount(entity.getInStockCount())
                        .build();
                processList.add(build);
            }
        }
        if (CollectionUtils.isEmpty(processList)) {
            return new ArrayList<>();
        }
        // 去除可能重复的工艺工序, 然后排序
        craftProcedures = craftProcedures.stream().collect(Collectors.groupingBy(CraftProcedureEntity::getId))
                .values().stream().map(list -> list.get(0)).collect(Collectors.toList());
        craftProcedures = craftProcedureService.sortCraftProceduresLine(craftProcedures);

        List<ProcedureProcessVO> result = new ArrayList<>();
        LinkedHashMap<String, List<ProcedureProcessVO>> collect = processList.stream()
                .collect(Collectors.groupingBy(ProcedureProcessVO::getCraftProcedureName, LinkedHashMap::new, Collectors.toList()));
        for (CraftProcedureEntity craftProcedure : craftProcedures) {
            List<ProcedureProcessVO> processDetails = collect.getOrDefault(craftProcedure.getProcedureName(), new ArrayList<>());

            double plannedQuantity = processDetails.stream().filter(o -> o.getPlannedQuantity() != null).mapToDouble(ProcedureProcessVO::getPlannedQuantity).sum();
            double finishQuantity = processDetails.stream().filter(o -> o.getFinishQuantity() != null).mapToDouble(ProcedureProcessVO::getFinishQuantity).sum();
            double unqualifiedQuantity = processDetails.stream().filter(o -> o.getUnqualifiedQuantity() != null).mapToDouble(ProcedureProcessVO::getUnqualifiedQuantity).sum();
            double inStockCount = processDetails.stream().filter(o -> o.getInStockCount() != null).mapToDouble(ProcedureProcessVO::getInStockCount).sum();
            double progress = 0;
            if (plannedQuantity != 0 && finishQuantity != 0) {
                progress = MathUtil.divideDouble(finishQuantity, plannedQuantity, 4);
            }
            double unqualifiedRate = 0;
            if (unqualifiedQuantity != 0 && finishQuantity != 0) {
                unqualifiedRate = MathUtil.divideDouble(unqualifiedQuantity, finishQuantity, 4);
            }
            result.add(ProcedureProcessVO.builder()
                    .craftProcedureId(craftProcedure.getId())
                    .craftProcedureName(craftProcedure.getProcedureName())
                    .craftProcedureAlias(craftProcedure.getAlias())
                    .finishQuantity(finishQuantity)
                    .unqualifiedQuantity(unqualifiedQuantity)
                    .plannedQuantity(plannedQuantity)
                    .progress(progress)
                    .unqualifiedRate(unqualifiedRate)
                    //流转数量
                    .inStockCount(inStockCount)
                    .build());
        }
        return result;
    }

    @Override
    public ProcedureHoursVO getProcedureHours(String productionOrderNumber) {
        // 推送至kafka，获取生产订单数据
        ProductOrderEntity orderEntity = extProductOrderInterface.selectProductOrderByNumber(ProductOrderDetailDTO.builder().productOrderNumber(productionOrderNumber).build());
        List<WorkOrderEntity> workOrderEntities = null;
        if (Objects.nonNull(orderEntity)) {
            workOrderEntities = orderWorkOrderService.listWorkOrderByOrderId(orderEntity.getProductOrderId(), OrderNumTypeEnum.PRODUCT_ORDER.getTypeCode());
        }
        if (CollectionUtils.isEmpty(workOrderEntities)) {
            return null;
        }
        List<ProcedureHoursDetailVO> detailList = new ArrayList<>();
        List<CraftProcedureEntity> craftProcedures = new ArrayList<>();
        for (WorkOrderEntity entity : workOrderEntities) {
            // 工单关联的工艺工序
            List<CraftProcedureEntity> craftProcedureEntityList = workOrderProcedureRelationService.getCraftProcedureListByWorkOrderNumber(entity.getWorkOrderNumber());
            if (CollectionUtils.isEmpty(craftProcedureEntityList)) {
                continue;
            }
            craftProcedures.addAll(craftProcedureEntityList);
            for (CraftProcedureEntity craftProcedure : craftProcedureEntityList) {
                Double circulationDuration = 0.0;
                if (craftProcedureEntityList.size() > 1) {
                    //一个工单有多个工序,取最小的流转时长
                    List<WorkOrderProcedureRelationEntity> workOrderProcedureRelationEntities = workOrderProcedureRelationService.lambdaQuery()
                            .eq(WorkOrderProcedureRelationEntity::getCraftProcedureId, craftProcedure.getId())
                            .list();
                    List<String> workOrderNumberCollect = workOrderProcedureRelationEntities.stream().map(WorkOrderProcedureRelationEntity::getWorkOrderNumber).collect(Collectors.toList());
                    if (CollectionUtils.isNotEmpty(workOrderNumberCollect)) {
                        LambdaQueryWrapper<WorkOrderEntity> queryWrapper = new LambdaQueryWrapper<>();
                        queryWrapper.in(WorkOrderEntity::getWorkOrderNumber, workOrderNumberCollect)
                                .notIn(WorkOrderEntity::getState, WorkOrderStateEnum.CREATED.getCode(), WorkOrderStateEnum.CANCELED.getCode());
                        List<WorkOrderEntity> workOrderEntityList = workOrderService.list(queryWrapper);
                        //流转时长按从小到大排列
                        List<Double> circulationDurationList = workOrderEntityList.stream().map(WorkOrderEntity::getCirculationDuration).collect(Collectors.toList());
                        if (CollectionUtils.isNotEmpty(circulationDurationList)) {
                            circulationDuration = circulationDurationList.size() > 1 ? DateUtil.ListDoubleArrayMin(circulationDurationList) : circulationDurationList.get(0);
                        }
                    }
                } else {
                    circulationDuration = entity.getCirculationDuration();
                }
                ProcedureHoursDetailVO build = ProcedureHoursDetailVO.builder()
                        .craftProcedureId(craftProcedure.getId())
                        .craftProcedureName(craftProcedure.getProcedureName())
                        .craftProcedureAlias(craftProcedure.getAlias())
                        .finishQuantity(entity.getFinishCount())
                        .plannedQuantity(entity.getPlanQuantity())
                        .totalWorkingHours(entity.getActualWorkingHours())
                        //流转时长
                        .circulationDuration(circulationDuration)
                        .build();
                detailList.add(build);
            }
        }
        if (CollectionUtils.isEmpty(detailList)) {
            return null;
        }
        // 去除可能重复的工艺工序, 然后排序
        craftProcedures = craftProcedures.stream().collect(Collectors.groupingBy(CraftProcedureEntity::getId))
                .values().stream().map(list -> list.get(0)).collect(Collectors.toList());
        craftProcedures = craftProcedureService.sortCraftProceduresLine(craftProcedures);

        List<ProcedureHoursDetailVO> result = new ArrayList<>();
        LinkedHashMap<String, List<ProcedureHoursDetailVO>> collect = detailList.stream()
                .collect(Collectors.groupingBy(ProcedureHoursDetailVO::getCraftProcedureName, LinkedHashMap::new, Collectors.toList()));
        for (CraftProcedureEntity craftProcedure : craftProcedures) {
            List<ProcedureHoursDetailVO> value = collect.getOrDefault(craftProcedure.getProcedureName(), new ArrayList<>());

            double plannedQuantity = value.stream().filter(o -> o.getPlannedQuantity() != null).mapToDouble(ProcedureHoursDetailVO::getPlannedQuantity).sum();
            double finishQuantity = value.stream().filter(o -> o.getFinishQuantity() != null).mapToDouble(ProcedureHoursDetailVO::getFinishQuantity).sum();
            double totalHours = value.stream().filter(o -> o.getTotalWorkingHours() != null).mapToDouble(ProcedureHoursDetailVO::getTotalWorkingHours).sum();
            double circulation = value.stream().filter(o -> o.getCirculationDuration() != null).mapToDouble(ProcedureHoursDetailVO::getCirculationDuration).sum();
            double workHours = 0;
            if (totalHours != 0 && finishQuantity != 0) {
                workHours = MathUtil.divideDouble(totalHours, finishQuantity, 2);
            }
            result.add(ProcedureHoursDetailVO.builder()
                    .craftProcedureId(craftProcedure.getId())
                    .finishQuantity(finishQuantity)
                    .plannedQuantity(plannedQuantity)
                    .workingHours(workHours)
                    .totalWorkingHours(totalHours)
                    .craftProcedureName(craftProcedure.getProcedureName())
                    .craftProcedureAlias(craftProcedure.getAlias())
                    .circulationDuration(circulation)
                    .build());
        }

        double workHoursSum = result.stream().filter(o -> o.getWorkingHours() != null).mapToDouble(ProcedureHoursDetailVO::getWorkingHours).sum();
        double workHoursTotalSum = result.stream().filter(o -> o.getTotalWorkingHours() != null).mapToDouble(ProcedureHoursDetailVO::getTotalWorkingHours).sum();
        return ProcedureHoursVO.builder()
                .detailList(result)
                .lossWorkingHoursTotal(0.0)
                .plannedQuantityTotal(orderEntity.getProductOrderMaterial() == null ? 0.0 : orderEntity.getProductOrderMaterial().getPlanQuantity())
                .workingHours(MathUtil.round(workHoursSum, 1))
                .totalWorkingHours(MathUtil.round(workHoursTotalSum, 1))
                .build();
    }

    /**
     * 通过生产订单获取绑定的工单信息
     *
     * @param orderNumber
     * @return
     */
    private List<WorkOrderEntity> getWorkOrderListByOrderNumber(String orderNumber) {
        ProductOrderEntity productOrderEntity = extProductOrderInterface.selectProductOrderByNumber(ProductOrderDetailDTO.builder().productOrderNumber(orderNumber).build());
        if (productOrderEntity == null) {
            return new ArrayList<>();
        }
        return orderWorkOrderService.listWorkOrderByOrderId(productOrderEntity.getProductOrderId(), OrderNumTypeEnum.PRODUCT_ORDER.getTypeCode());
    }

    /**
     * 获取工序对应的工单信息
     *
     * @param craftProcedureId
     * @param workOrderEntityList
     * @return
     */
    private List<ProcessDetailsVO> getProcessDetailsVOList(Integer craftProcedureId, List<WorkOrderEntity> workOrderEntityList) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("MM.dd");
        List<ProcessDetailsVO> processDetails = new ArrayList<>();
        for (WorkOrderEntity entity : workOrderEntityList) {
            String workOrderNumber = entity.getWorkOrderNumber();
            List<CraftProcedureEntity> craftProcedureEntityList = workOrderProcedureRelationService.getCraftProcedureListByWorkOrderNumber(workOrderNumber);
            if (CollectionUtils.isEmpty(craftProcedureEntityList)) {
                continue;
            }
            String createByName = userService.getNicknameByUsername(entity.getCreateBy());
            for (CraftProcedureEntity craftProcedureEntity : craftProcedureEntityList) {
                List<RecordWorkOrderDayCountEntity> reportList = new ArrayList<>();
                if (craftProcedureEntity.getId().equals(craftProcedureId)) {
                    //查询报工记录
//                    if (!workCenterService.isOperationWorkOrder(entity.getWorkOrderId())) {
                    //查询该工单产线的报工记录
                    reportList.addAll(recordWorkOrderLineDayCountService.getLineDayCountListByWorkOrder(workOrderNumber));
                    /*} else {
                        //查询该作业工单的报工记录
                        reportList.addAll(getOperationOrderReportList(workOrderNumber));
                    }*/
                    if (!CollectionUtils.isEmpty(reportList)) {
                        reportList.forEach(o -> {
                            o.setCreateByName(createByName);
                            o.setDate(dateFormat.format(o.getTime()));
                            if (o.getLineId() != null) {
                                ProductionLineEntity lineEntity = lineService.getById(o.getLineId());
                                o.setLineName(lineEntity != null ? lineEntity.getName() : null);
                            }
                        });
                    }
                    //查询该工单的作业工单
                    /*List<OperationOrderDTO> operationOrders = new ArrayList<>();
                    try {
                        ResponseData response = assignmentInterface.getOperationOrder(workOrderNumber);
                        operationOrders = JacksonUtil.getResponseArray(response, OperationOrderDTO.class);
                    } catch (Exception e) {
                        log.error("访问作业工单服务错误", e);
                    }
                    if (!CollectionUtils.isEmpty(operationOrders)) {
                        operationOrders.forEach(o -> {
                            double progress = 0;
                            if (o.getProductCount() != 0 && o.getFinishCount() != 0) {
                                progress = MathUtil.divideDouble(o.getFinishCount(), o.getProductCount(), 4);
                            }
                            o.setProgress(progress);
                        });
                    }*/
                    ProcessDetailsVO build = ProcessDetailsVO.builder()
                            .planStartDate(entity.getStartDate())
                            .planEndDate(entity.getEndDate())
                            .workOrderNumber(workOrderNumber)
                            .craftProcedureName(craftProcedureEntity.getProcedureName())
                            .lineModelName(entity.getWorkCenterName())
                            .progress(entity.getProgress())
                            .plannedQuantity(entity.getPlanQuantity())
                            .finishQuantity(entity.getFinishCount())
                            .unqualifiedQuantity(entity.getUnqualified())
                            .reportList(reportList)
//                            .operationOrderList(operationOrders)
                            .build();
                    processDetails.add(build);
                }
            }
        }
        return processDetails;
    }

    /**
     * 获取作业工单的报工记录
     *
     * @param workOrderNumber
     * @return
     */
    /*@Override
    public List<RecordWorkOrderDayCountEntity> getOperationOrderReportList(String workOrderNumber) {
        List<RecordWorkOrderDayCountEntity> list = new ArrayList<>();
        ResponseData reportList = assignmentInterface.getReportList(workOrderNumber);
        List<OperationOrderReportDTO> operationOrders = JacksonUtil.getResponseArray(reportList, OperationOrderReportDTO.class);
        if (!CollectionUtils.isEmpty(operationOrders)) {
            for (OperationOrderReportDTO operationOrder : operationOrders) {
                list.add(RecordWorkOrderDayCountEntity.builder()
                        .workOrderNumber(operationOrder.getOperationNumber())
                        .count(operationOrder.getCount())
                        .lineId(operationOrder.getLineId())
                        .materialCode(operationOrder.getMaterialCode())
                        .unqualified(operationOrder.getUnqualified())
                        .repairQualifiedNumber(operationOrder.getRepairQualifiedNumber())
                        .time(operationOrder.getTime())
                        .build());
            }
        }
        return list;
    }*/
}
