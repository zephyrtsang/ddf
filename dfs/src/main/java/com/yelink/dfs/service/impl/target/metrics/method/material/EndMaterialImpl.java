package com.yelink.dfs.service.impl.target.metrics.method.material;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.entity.datax.DataxSaleOrderMaterialEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsEndMaterialEntity;
import com.yelink.dfs.service.datax.DataxSaleOrderMaterialService;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.target.metrics.MetricsEndMaterialService;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.utils.NullableDouble;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 产成品： 整体统计
 * @author shiqidi
 */
@Slf4j
@Service("endMaterial")
public class EndMaterialImpl extends AbstractMethodServiceImpl {

    @Resource
    private WorkOrderService workOrderService;

    @Resource
    private MetricsEndMaterialService metricsEndMaterialService;

    @Resource
    private DataxSaleOrderMaterialService dataxSaleOrderMaterialService;
    @Resource
    private MaterialService materialService;

    @Override
    public void deal(TargetModelEntity entity) {
        List<WorkOrderEntity> originWorkOrders = workOrderService.lambdaQuery().in(WorkOrderEntity::getState,
                WorkOrderStateEnum.INVESTMENT.getCode(),
                WorkOrderStateEnum.HANG_UP.getCode(),
                WorkOrderStateEnum.FINISHED.getCode(),
                WorkOrderStateEnum.CLOSED.getCode()
        ).list();
        // 产成品 工单有关联订单的 -> 需要是最后一道工序的
        List<WorkOrderEntity> allWorkOrders = workOrderService.filterLastProcedureWorkOrders(originWorkOrders);
        if(CollUtil.isEmpty(allWorkOrders)) {
            log.info("[产成品： 整体统计]当前没有产成品工单");
            return;
        }
        // 所有涉及到的订单
        List<String> allSaleOrderNumbers = allWorkOrders.stream().map(WorkOrderEntity::getSaleOrderNumber).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<DataxSaleOrderMaterialEntity> allSaleOrders = CollUtil.isNotEmpty(allSaleOrderNumbers)?
                dataxSaleOrderMaterialService.lambdaQuery().in(DataxSaleOrderMaterialEntity::getSaleOrderNumber, allSaleOrderNumbers).list() :
                Collections.emptyList();

        // 按照物料分组
        Map<String, List<WorkOrderEntity>> materialWorkOrdersMap = allWorkOrders.stream().collect(Collectors.groupingBy(WorkOrderEntity::getMaterialCode));
        Map<String, String> materialCodeNameMap = materialService.getMaterialCodeNameMap(materialWorkOrdersMap.keySet());
        // 构建数据
        List<MetricsEndMaterialEntity> results = materialWorkOrdersMap.entrySet().stream().map(entry -> {
            List<WorkOrderEntity> workOrders = entry.getValue();
            String materialCode = entry.getKey();
            // 生产数
            double produceQuantity = workOrders.stream().map(WorkOrderEntity::getFinishCount).reduce(Double::sum).orElse(0d);
            // 不良数
            double unqualifiedQuantity = workOrders.stream().map(WorkOrderEntity::getUnqualified).reduce(Double::sum).orElse(0d);
            // 销售数 -> 涉及的销售订单求和
            Set<String> saleOrderNumberSet = workOrders.stream().map(WorkOrderEntity::getSaleOrderNumber).filter(Objects::nonNull).collect(Collectors.toSet());
            List<DataxSaleOrderMaterialEntity> saleOrders = allSaleOrders.stream().filter(e -> saleOrderNumberSet.contains(e.getSaleOrderNumber())).collect(Collectors.toList());
            Double saleQuantity = saleOrders.stream().map(DataxSaleOrderMaterialEntity::getSalesQuantity).reduce(Double::sum).orElse(0d);
            // 所有工时
            double allWorkingHours = workOrders.stream().map(WorkOrderEntity::getActualWorkingHours).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
            return MetricsEndMaterialEntity.builder()
                    .materialCode(materialCode)
                    .materialName(materialCodeNameMap.get(materialCode))
                    .produceQuantity(produceQuantity)
                    .unqualifiedQuantity(unqualifiedQuantity)
                    .saleQuantity(saleQuantity)
                    .qualifiedRate(NullableDouble.of(produceQuantity).div(produceQuantity + unqualifiedQuantity).cal())
                    .perWorkingHours(NullableDouble.of(allWorkingHours).div(produceQuantity).cal())
                    .time(new Date())
                    .build();
        }).collect(Collectors.toList());
        if(CollUtil.isNotEmpty(results)) {
            metricsEndMaterialService.saveOrUpdateBatchByUnique(results);
            targetAlarmService.triggerAlarmInner(entity, results);
        }
    }

}
