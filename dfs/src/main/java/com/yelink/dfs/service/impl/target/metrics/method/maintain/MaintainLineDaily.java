package com.yelink.dfs.service.impl.target.metrics.method.maintain;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.constant.code.MaintainTypeEnum;
import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsMaintainLineDailyEntity;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.maintain.MaintainRecordService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.target.metrics.MetricsMaintainLineDailyService;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.NullableDouble;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 维修指标 - 产线维度 每日
 * @author idea
 */
@Slf4j
@Service("maintainLineDaily")
public class MaintainLineDaily extends AbstractMethodServiceImpl {
    @Resource
    private ProductionLineService productionLineService;
    @Resource
    private MaterialService materialService;
    @Resource
    private MaintainRecordService maintainRecordService;
    @Resource
    private FacilitiesService facilitiesService;
    @Resource
    private MetricsMaintainLineDailyService metricsMaintainLineDailyService;
    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private DictService dictService;

    @Override
    public void deal(TargetModelEntity entity) {
        Date now = new Date();
        Date recordDate = dictService.getRecordDate(now);
        // 开始时间 - 结束时间
        Date startTime = dictService.getDayOutputBeginTime(now);
        Date endTime = DateUtil.addDate(startTime, 1);

        List<MaintainRecordEntity> maintainRecords = maintainRecordService.lambdaQuery()
                .between(MaintainRecordEntity::getCreateTime, startTime, endTime)
                // 工位不为 null 即属于 产线
                .isNotNull(MaintainRecordEntity::getFid)
                .list();
        if(CollUtil.isEmpty(maintainRecords)) {
            return;
        }
        // 关联属性
        List<Integer> fids = maintainRecords.stream().map(MaintainRecordEntity::getFid).distinct().collect(Collectors.toList());
        List<String> workOrderNumbers = maintainRecords.stream().map(MaintainRecordEntity::getWorkOrder).distinct().collect(Collectors.toList());
        //
        List<FacilitiesEntity> facilities = facilitiesService.listByIds(fids);
        List<WorkOrderEntity> workOrders = workOrderService.lambdaQuery().in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers).list();
        // 工位 - 产线 Map  /  工单号 - 物料 Map
        Map<Integer, Integer> fidLinedIdMap = facilities.stream().filter(e -> e.getProductionLineId() != null).collect(Collectors.toMap(FacilitiesEntity::getFid, FacilitiesEntity::getProductionLineId));
        Map<String, String> workOrderMaterialMap = workOrders.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, WorkOrderEntity::getMaterialCode));
        // 工位id - 工位名称 Map
        Map<Integer, String> fidNameMap = facilities.stream().collect(Collectors.toMap(FacilitiesEntity::getFid, FacilitiesEntity::getFname));
        // 产线id - 产线名称 Map
        Map<Integer, String> lineIdNameMap = productionLineService.selectNameByLineIds(fidLinedIdMap.values());
        // 物料 Map
        List<String> materialCodes = workOrders.stream().map(WorkOrderEntity::getMaterialCode).distinct().collect(Collectors.toList());
        Map<String, String> materialCodeNameMap = materialService.getMaterialCodeNameMap(materialCodes);


        List<MetricsMaintainLineDailyEntity> results = new ArrayList<>();
        // 1. 按照工位分组（无需按照产线分，因为工位跟产线的关系是一对多）
        Map<Integer, List<MaintainRecordEntity>> fidRecordsMap = maintainRecords.stream().filter(e -> fidLinedIdMap.containsKey(e.getFid()))
                .collect(Collectors.groupingBy(MaintainRecordEntity::getFid));
        for(Map.Entry<Integer, List<MaintainRecordEntity>> fidEntry: fidRecordsMap.entrySet()) {
            Integer fid = fidEntry.getKey();
            Integer lineId = fidLinedIdMap.get(fid);
            // 2. 按照物料分组
            Map<String, List<MaintainRecordEntity>> materialRecordsMap = fidEntry.getValue().stream().filter(e -> workOrderMaterialMap.containsKey(e.getWorkOrder()))
                    .collect(Collectors.groupingBy(e -> workOrderMaterialMap.get(e.getWorkOrder())));
            for(Map.Entry<String, List<MaintainRecordEntity>> materialEntry: materialRecordsMap.entrySet()) {
                String materialCode = materialEntry.getKey();
                List<MaintainRecordEntity> records = materialEntry.getValue();
                double defectItemCount = records.size();
                // 根据流水码去重
                double maintainCount = records.stream().map(MaintainRecordEntity::getBarCode).distinct().count();
                // 报废数
                double scrapCount =  records.stream()
                        .filter(e -> MaintainTypeEnum.SCRAP.getCode().equals(e.getMaintainResultType()))
                        .map(MaintainRecordEntity::getBarCode)
                        .distinct()
                        .count();
                // 其他的均为成功的
                double finishCount = defectItemCount - scrapCount;
                MetricsMaintainLineDailyEntity result = MetricsMaintainLineDailyEntity.builder()
                        .lineId(lineId)
                        .lineName(lineIdNameMap.get(lineId))
                        .fid(fid)
                        .fname(fidNameMap.get(fid))
                        .materialCode(materialCode)
                        .materialName(materialCodeNameMap.get(materialCode))
                        .maintainQuantity(maintainCount)
                        .defectItemQuantity(defectItemCount)
                        .scrapQuantity(scrapCount)
                        .finishQuantity(finishCount)
                        .successRate(NullableDouble.of(finishCount).div(defectItemCount).cal())
                        .recordDate(recordDate)
                        .time(now)
                        .build();
                results.add(result);
            }
        }
        if(CollUtil.isNotEmpty(results)) {
            metricsMaintainLineDailyService.saveOrUpdateBatchByUnique(results);
            targetAlarmService.triggerAlarmInner(entity, results);
        }
    }
}
