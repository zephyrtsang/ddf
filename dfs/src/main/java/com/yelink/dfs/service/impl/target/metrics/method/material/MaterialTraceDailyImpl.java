package com.yelink.dfs.service.impl.target.metrics.method.material;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.constant.product.MaterialSortEnum;
import com.yelink.dfs.entity.order.RecordWorkOrderLineDayCountEntity;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.entity.product.BomRawMaterialEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsMaterialTraceDailyEntity;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.order.RecordWorkOrderLineDayCountService;
import com.yelink.dfs.service.product.BomRawMaterialService;
import com.yelink.dfs.service.product.BomService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.target.metrics.MetricsMaterialTraceDailyService;
import com.yelink.dfscommon.utils.NullableDouble;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 物料追踪： 日统计
 * @author shiqidi
 */
@Slf4j
@Service("materialTraceDaily")
public class MaterialTraceDailyImpl extends AbstractMethodServiceImpl {
    @Resource
    private MaterialService materialService;
    @Resource
    private BomService bomService;
    @Resource
    private BomRawMaterialService bomRawMaterialService;
    @Resource
    private RecordWorkOrderLineDayCountService recordWorkOrderLineDayCountService;
    @Resource
    private DictService dictService;
    @Resource
    private MetricsMaterialTraceDailyService metricsMaterialTraceDailyService;
    @Resource
    private ProductionLineService lineService;


    @Override
    public void deal(TargetModelEntity entity) {
        Date now = new Date();
        Date recordDate = dictService.getRecordDate(now);
        List<RecordWorkOrderLineDayCountEntity> allDayCounts = recordWorkOrderLineDayCountService.lambdaQuery().eq(RecordWorkOrderLineDayCountEntity::getTime, recordDate).list();
        if(CollUtil.isEmpty(allDayCounts)) {
            log.info("指标【物料追踪】当日没有产出");
            return;
        }
        List<String> materialCodes = allDayCounts.stream().map(RecordWorkOrderLineDayCountEntity::getMaterialCode).distinct().collect(Collectors.toList());
        List<BomEntity> bomList = bomService.lambdaQuery().in(BomEntity::getCode, materialCodes).list();
        if(CollUtil.isEmpty(bomList)) {
            log.info("指标【物料追踪】当日产出不包含bom");
            return;
        }
        // 有可能存在不同bomId对应同一个物料，这里需要取最新的物料(根据最新的一条id来)
        Map<String, Integer> materialCodeBomIdMap = bomList.stream().collect(Collectors.toMap(BomEntity::getCode, BomEntity::getId, Math::max));
        List<BomRawMaterialEntity> allBomRaws = bomRawMaterialService.lambdaQuery().in(BomRawMaterialEntity::getBomId, materialCodeBomIdMap.values()).list();
        if(CollUtil.isEmpty(allBomRaws)) {
            log.info("指标【物料追踪】当日产出的bom不包含子物料");
            return;
        }
        // 子物料只要A级采购品
        List<String> sonMaterialCodes = allBomRaws.stream().map(BomRawMaterialEntity::getCode).distinct().collect(Collectors.toList());
        List<MaterialEntity> sonMaterial = materialService.lambdaQuery()
                .in(MaterialEntity::getCode, sonMaterialCodes)
                .eq(MaterialEntity::getSort, MaterialSortEnum.PURCHASE.getCode())
                .eq(MaterialEntity::getLevel, "A")
                .list();
        if(CollUtil.isEmpty(sonMaterial)) {
            log.info("指标【物料追踪】当日产出的bom的子物料不包含A级采购品");
            return;
        }
        Set<String> filterMaterialCode = sonMaterial.stream().map(MaterialEntity::getCode).collect(Collectors.toSet());
        // 反转materialCodeBomIdMap, id是唯一的
        Map<Integer, String> bomIdMaterialCode = materialCodeBomIdMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey));
        // 按 bom的code (从bomId获取)分组 bom下的子项
        Map<String, List<BomRawMaterialEntity>> bomCodeBomRawGroup = allBomRaws.stream().filter(e -> filterMaterialCode.contains(e.getCode()))
                .collect(Collectors.groupingBy(
                        // 这里可以保证map一定取得到值了
                        e -> bomIdMaterialCode.get(e.getBomId())

                ));
        // 将订单每日统计按目标物料（需要统计的物料）过滤后,按line分组
        Map<Optional<Integer>, List<RecordWorkOrderLineDayCountEntity>> lineIdDayCountsGroup = allDayCounts.stream()
                .filter(e -> bomCodeBomRawGroup.containsKey(e.getMaterialCode()))
                .collect(Collectors.groupingBy(e -> Optional.ofNullable(e.getLineId())));
        List<Integer> lineIds = lineIdDayCountsGroup.keySet().stream().map(e -> e.orElse(null)).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Integer, String> lineIdNameMap = lineService.getIdNameMap(lineIds);
        // 物料
        List<String> searchMaterialCodes = Stream.concat(materialCodes.stream(), filterMaterialCode.stream()).distinct().collect(Collectors.toList());
        Map<String, String> materialCodeNameMap = materialService.getMaterialCodeNameMap(searchMaterialCodes);

        List<MetricsMaterialTraceDailyEntity> results = new ArrayList<>();
        for (Map.Entry<Optional<Integer>, List<RecordWorkOrderLineDayCountEntity>> lineGroupE : lineIdDayCountsGroup.entrySet()) {
            Integer lineId = lineGroupE.getKey().orElse(null);
            // 按产成品分组
            Map<String, List<RecordWorkOrderLineDayCountEntity>> procedureMaterialGroup = lineGroupE.getValue().stream().collect(Collectors.groupingBy(RecordWorkOrderLineDayCountEntity::getMaterialCode));
            for (Map.Entry<String, List<RecordWorkOrderLineDayCountEntity>> procedureMaterialGroupE : procedureMaterialGroup.entrySet()) {
                String produceMaterialCode = procedureMaterialGroupE.getKey();
                double produceQuantity = procedureMaterialGroupE.getValue().stream().map(RecordWorkOrderLineDayCountEntity::getCount).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
                // 上面已经过滤了，这里一定有值
                List<BomRawMaterialEntity> bomRaws = bomCodeBomRawGroup.get(produceMaterialCode);
                // 算bom子项, 按物料分组(由于子项可能是相同的物料，但用量的分子分母不一样)， 求和用量
                Map<String, Double> rawCodeNumber = bomRaws.stream().collect(Collectors.groupingBy(
                        BomRawMaterialEntity::getCode,
                        Collectors.summingDouble(e -> NullableDouble.of(e.getNum()).div(e.getNumber()).scale(4).cal(0))
                ));
                List<MetricsMaterialTraceDailyEntity> innerResults = rawCodeNumber.entrySet().stream().map(e ->
                        MetricsMaterialTraceDailyEntity.builder()
                                .lineId(lineId)
                                .lineName(lineIdNameMap.get(lineId))
                                // 子物料
                                .produceMaterialCode(produceMaterialCode)
                                .produceMaterialName(materialCodeNameMap.get(produceMaterialCode))
                                .recordDate(recordDate)
                                .materialCode(e.getKey())
                                .materialName(materialCodeNameMap.get(e.getKey()))
                                // 理论数量
                                .theoryQuantity(NullableDouble.of(e.getValue()).mul(produceQuantity).cal())
                                .produceQuantity(produceQuantity)
                                .time(now)
                                .build()
                ).collect(Collectors.toList());
                results.addAll(innerResults);
            }
        }
        if(CollUtil.isNotEmpty(results)) {
            metricsMaterialTraceDailyService.saveOrUpdateBatchByUnique(results);
            targetAlarmService.triggerAlarmInner(entity, results);
        }
    }


}
