package com.yelink.dfs.service.impl.target.metrics.method.maintain;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.constant.code.MaintainTypeEnum;
import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsMaintainTeamDailyEntity;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.maintain.MaintainRecordService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.target.metrics.MetricsMaintainTeamDailyService;
import com.yelink.dfs.service.user.SysTeamService;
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
 * 维修指标 - 班组维度 每日
 * @author idea
 */
@Slf4j
@Service("maintainTeamDaily")
public class MaintainTeamDaily extends AbstractMethodServiceImpl {

    @Resource
    private SysTeamService sysTeamService;
    @Resource
    private MaterialService materialService;
    @Resource
    private MaintainRecordService maintainRecordService;
    @Resource
    private MetricsMaintainTeamDailyService metricsMaintainTeamDailyService;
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
                // 班组不为 null
                .isNotNull(MaintainRecordEntity::getTeamId)
                .list();
        if(CollUtil.isEmpty(maintainRecords)) {
            return;
        }
        // 关联属性
        List<String> workOrderNumbers = maintainRecords.stream().map(MaintainRecordEntity::getWorkOrder).distinct().collect(Collectors.toList());
        // 工位 - 产线 Map  /  工单号 - 物料 Map
        List<WorkOrderEntity> workOrders = workOrderService.lambdaQuery().in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers).list();
        Map<String, String> workOrderMaterialMap = workOrders.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, WorkOrderEntity::getMaterialCode));
        // 物料
        List<String> materialCodes = workOrders.stream().map(WorkOrderEntity::getMaterialCode).distinct().collect(Collectors.toList());
        Map<String, String> materialCodeNameMap = materialService.getMaterialCodeNameMap(materialCodes);
        List<MetricsMaintainTeamDailyEntity> results = new ArrayList<>();
        // 1. 按照班组分组
        Map<Integer, List<MaintainRecordEntity>> teamIdRecordsMap = maintainRecords.stream().collect(Collectors.groupingBy(MaintainRecordEntity::getTeamId));
        Map<Integer, String> teamIdNameMap = sysTeamService.getIdNameMap(teamIdRecordsMap.keySet());
        for(Map.Entry<Integer, List<MaintainRecordEntity>> teamIdEntry: teamIdRecordsMap.entrySet()) {
            Integer teamId = teamIdEntry.getKey();
            // 2. 按照物料分组
            Map<String, List<MaintainRecordEntity>> materialRecordsMap = teamIdEntry.getValue().stream().filter(e -> workOrderMaterialMap.containsKey(e.getWorkOrder()))
                    .collect(Collectors.groupingBy(e -> workOrderMaterialMap.get(e.getWorkOrder())));
            for(Map.Entry<String, List<MaintainRecordEntity>> materialEntry: materialRecordsMap.entrySet()) {
                String materialCode = materialEntry.getKey();
                List<MaintainRecordEntity> records = materialEntry.getValue();
                double defectItemCount = records.size();
                // 根据流水码去重
                double maintainCount = records.stream().map(MaintainRecordEntity::getBarCode).distinct().count();
                // 报废数
                double scrapCount = records.stream()
                        .filter(e -> MaintainTypeEnum.SCRAP.getCode().equals(e.getMaintainResultType()))
                        .map(MaintainRecordEntity::getBarCode)
                        .distinct()
                        .count();
                // 其他的均为成功的
                double finishCount = defectItemCount - scrapCount;
                MetricsMaintainTeamDailyEntity result = MetricsMaintainTeamDailyEntity.builder()
                        .teamId(teamId)
                        .teamName(teamIdNameMap.get(teamId))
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
            metricsMaintainTeamDailyService.saveOrUpdateBatchByUnique(results);
            targetAlarmService.triggerAlarmInner(entity, results);
        }
    }
}
