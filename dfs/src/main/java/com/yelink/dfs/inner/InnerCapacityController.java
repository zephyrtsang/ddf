package com.yelink.dfs.inner;

import cn.hutool.core.collection.CollUtil;
import com.google.common.collect.Maps;
import com.yelink.dfs.entity.capacity.CapacityEntity;
import com.yelink.dfs.entity.datax.DataxProductOrderMaterialEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.ShowExtraNameDTO;
import com.yelink.dfs.service.capacity.CapacityService;
import com.yelink.dfs.service.datax.DataxProductOrderMaterialService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfscommon.api.dfs.CapacityInterface;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.NullableDouble;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author sunwu
 * @Date 2023/1/4 18:22
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerCapacityController implements CapacityInterface {
    private final CapacityService capacityService;
    private WorkOrderService workOrderService;
    private DataxProductOrderMaterialService productOrderMaterialService;
    @Override
    public ResponseData getDefaultCapacity() {
        List<DictEntity> list = capacityService.getDefaultCapacity();
        return ResponseData.success(list);
    }

    @Override
    public ResponseData getCapacity(String lineCode, String code) {
        CapacityEntity one = capacityService.lambdaQuery()
                .eq(CapacityEntity::getProductionBasicUnitCode, lineCode)
                .eq(CapacityEntity::getMaterialCode, code)
                .one();
        return ResponseData.success(one);
    }



    @Override
    public ResponseData getTheoryHourMap(List<String> allProductOrderNumbers) {
        if(CollUtil.isEmpty(allProductOrderNumbers)) {
            return ResponseData.success(Maps.newHashMap());
        }
        // 关联工单 + 工序 -> 工单,工时 映射
        List<WorkOrderEntity> allWorkOrders = workOrderService.lambdaQuery().in(WorkOrderEntity::getProductOrderNumber, allProductOrderNumbers).list();
        workOrderService.showWorkOrdersExtraName(allWorkOrders, ShowExtraNameDTO.builder().procedure(true).build());
        Map<String, Double> workOrderTheoryHourMap = workOrderService.workOrderTheoryHourMap(allWorkOrders);
        // 所有订单信息
        List<DataxProductOrderMaterialEntity> allProductMaterials = productOrderMaterialService.lambdaQuery().in(DataxProductOrderMaterialEntity::getProductOrderNumber, allProductOrderNumbers)
                .list().stream().filter(e -> e.getPlanQuantity() != null).collect(Collectors.toList());
        // 订单号, 计划数量 映射
        Map<String, Double> productOrderNumberPlanQuantityMap = allProductMaterials.stream().collect(Collectors.toMap(
                DataxProductOrderMaterialEntity::getProductOrderNumber, DataxProductOrderMaterialEntity::getPlanQuantity, (v1, v2) -> v1)
        );

        // 生产订单号分组
        Map<String, List<WorkOrderEntity>> productOrderNumberWorkOrdersGroup = allWorkOrders.stream().collect(Collectors.groupingBy(WorkOrderEntity::getProductOrderNumber));
        // 包含工单的订单, 用工单工时求和 / 计划数
        Map<String, Double> result1 = productOrderNumberWorkOrdersGroup.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> {
                    Double planQuantity = productOrderNumberPlanQuantityMap.get(entry.getKey());
                    double sum = entry.getValue().stream().mapToDouble(o -> workOrderTheoryHourMap.getOrDefault(o.getWorkOrderNumber(), 0d)).sum();
                    return NullableDouble.of(sum).div(planQuantity).cal(0);
                }
        ));

        // 不包含工单的订单用物料去算
        List<DataxProductOrderMaterialEntity> productMaterials = allProductMaterials.stream().filter(e -> !productOrderNumberWorkOrdersGroup.containsKey(e.getProductOrderNumber())).collect(Collectors.toList());
        List<String> materialCodes = productMaterials.stream().map(DataxProductOrderMaterialEntity::getMaterialCode).distinct().collect(Collectors.toList());
        // 物料的产能
        List<CapacityEntity> capacities = CollUtil.isEmpty(materialCodes) ? Collections.emptyList() : capacityService.lambdaQuery().in(CapacityEntity::getMaterialCode, materialCodes).list();
        Map<String, CapacityEntity> materialCodeCapacityMap = capacities.stream().collect(Collectors.toMap(CapacityEntity::getMaterialCode, Function.identity(), (v1, v2) -> v1));
        Map<String, Double> result2 = productMaterials.stream().collect(Collectors.toMap(
                DataxProductOrderMaterialEntity::getProductOrderNumber,
                e -> {
                    CapacityEntity capacity = materialCodeCapacityMap.get(e.getMaterialCode());
                    if(capacity != null) {
                        // 单位是 {x}/h, 即每小时的输出量，因此需要取倒数
                        return NullableDouble.of(1).div(capacity.getCapacity()).cal(0);
                    }
                    return 0d;
                }, (n, o) -> o
        ));

        // 多个Map合并
        Map<String, Double> result = Stream.of(result1.entrySet(), result2.entrySet())
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(Map.Entry::getKey, e -> NullableDouble.of(e.getValue()).scale(2).cal(0), (v1, v2) -> v1));
        return ResponseData.success(result);
    }
}
