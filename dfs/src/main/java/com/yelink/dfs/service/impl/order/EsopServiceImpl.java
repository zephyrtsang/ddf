package com.yelink.dfs.service.impl.order;

import com.yelink.dfs.entity.order.OrderExecuteSeqEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.dto.CraftFileNewDTO;
import com.yelink.dfs.service.order.EsopService;
import com.yelink.dfs.service.order.OrderExecuteSeqService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author idea
 */
@Slf4j
@Service
public class EsopServiceImpl implements EsopService {

    @Resource
    private WorkOrderService workOrderService;

    @Resource
    private OrderExecuteSeqService orderExecuteSeqService;

    @Override
    public List<CraftFileNewDTO> getNewestEsop(Integer lineId, Integer fid, String targetWorkOrderNumber) {
        // 判断入参
        if(lineId == null && StringUtils.isEmpty(targetWorkOrderNumber)) {
            throw new ResponseException("请输入产线或者工单号");
        }
        if(lineId != null && !StringUtils.isEmpty(targetWorkOrderNumber)) {
            throw new ResponseException("产线或者工单号2选1");
        }
        List<String> sortWorkOrderNumbers;
        if(lineId != null) {
            // 查产线下正在投产的工单
            List<WorkOrderEntity> workOrderList = workOrderService.lambdaQuery()
                    .eq(WorkOrderEntity::getLineId, lineId)
                    .eq(WorkOrderEntity::getState, WorkOrderStateEnum.INVESTMENT.getCode()).list();
            List<String> workOrderNumbers = workOrderList.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
            if(CollectionUtils.isEmpty(workOrderNumbers)) {
                log.warn("产线：{}下的工单：{}, 均没有投产的记录", lineId, workOrderNumbers);
                return Collections.emptyList();
            }
            // 查工单的投产顺序
            List<OrderExecuteSeqEntity> orderExecuteSeqEntities = orderExecuteSeqService.lambdaQuery()
                    .eq(OrderExecuteSeqEntity::getLineId, lineId)
                    .in(OrderExecuteSeqEntity::getOrderNumber, workOrderNumbers)
                    .orderByDesc(OrderExecuteSeqEntity::getId)
                    .list();
            List<String> innerSortWorkOrderNumbers = orderExecuteSeqEntities.stream().map(OrderExecuteSeqEntity::getOrderNumber).collect(Collectors.toList());
            // 由于已经投产的工单，顺序表可能找不到。 这里将有顺序的放在前面，再合并去重
            sortWorkOrderNumbers = Stream.of(innerSortWorkOrderNumbers, workOrderNumbers).flatMap(Collection::stream).distinct().collect(Collectors.toList());

        }else {
            sortWorkOrderNumbers = Collections.singletonList(targetWorkOrderNumber);
        }

        // 工单列表
        List<WorkOrderEntity> workOrderEntities = workOrderService.lambdaQuery()
                .in(WorkOrderEntity::getWorkOrderNumber, sortWorkOrderNumbers)
                .list();
        Map<String, WorkOrderEntity> workOrderEntityMap = workOrderEntities.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, Function.identity(), (v1, v2) -> v1));
        return sortWorkOrderNumbers.stream()
                .map(workOrderNumber -> {
                    WorkOrderEntity workOrder = workOrderEntityMap.get(workOrderNumber);
                    if(workOrder == null) {
                        return null;
                    }
                    List<CraftFileNewDTO> files = new ArrayList<>();
                    List<CraftFileNewDTO> procedureFiles = workOrderService.getProcedureFiles(workOrderNumber, fid,null);
                    List<CraftFileNewDTO> workOrderFiles = workOrderService.getWorkOrderFiles(workOrder.getWorkOrderId());
                    List<CraftFileNewDTO> materialFiles = workOrderService.getMaterialFiles(workOrder.getMaterialCode());
                    files.addAll(procedureFiles);
                    files.addAll(workOrderFiles);
                    files.addAll(materialFiles);
                    // 查
                    return files;
                })
                .filter(Objects::nonNull)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
    }
}
