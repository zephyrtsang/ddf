package com.yelink.dfs.service.impl.target.metrics.method.top;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsTopWorkOrderEntity;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.impl.target.AbstractTopServiceImpl;
import com.yelink.dfs.service.maintain.MaintainRecordService;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.target.metrics.MetricsTopWorkOrderService;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 工单排行
 * @author idea
 */
@Slf4j
@Service("topWorkOrder")
public class TopWorkOrderImpl extends AbstractTopServiceImpl {
    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private DictService dictService;
    @Resource
    private RecordWorkOrderUnqualifiedService recordWorkOrderUnqualifiedService;
    @Resource
    private MaintainRecordService maintainRecordService;
    @Resource
    private MetricsTopWorkOrderService metricsTopWorkOrderService;

    @Override
    public void deal(TargetModelEntity entity) {
        // 时间
        Date now = new Date();
        Date startTime = dictService.getDayOutputBeginTime(now);
        Date endTime = DateUtil.addDate(startTime, 1);
        // 获取正在投产的工单
        List<WorkOrderEntity> workOrders = workOrderService.lambdaQuery()
                .select(WorkOrderEntity::getWorkOrderNumber)
                .in(WorkOrderEntity::getState, WorkOrderStateEnum.INVESTMENT.getCode(), WorkOrderStateEnum.HANG_UP.getCode())
                .or(wrapper -> wrapper
                        .eq(WorkOrderEntity::getState, WorkOrderStateEnum.FINISHED.getCode())
                        .ge(WorkOrderEntity::getStateChangeTime, startTime)
                        .lt(WorkOrderEntity::getStateChangeTime, endTime)
                )
                .list();
        List<String> workOrderNumbers = workOrders.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
        // 不良
        List<RecordWorkOrderUnqualifiedEntity> allDefects = recordWorkOrderUnqualifiedService.lambdaQuery()
                .in(RecordWorkOrderUnqualifiedEntity::getWorkOrderNumber, workOrderNumbers)
                .isNotNull(RecordWorkOrderUnqualifiedEntity::getDefectId)
                .select(RecordWorkOrderUnqualifiedEntity::getFid,
                        RecordWorkOrderUnqualifiedEntity::getDefectId,
                        RecordWorkOrderUnqualifiedEntity::getAbnormalName,
                        RecordWorkOrderUnqualifiedEntity::getWorkOrderNumber
                ).list();
        // 维修
        List<MaintainRecordEntity> allMaintains = maintainRecordService.lambdaQuery()
                .in(MaintainRecordEntity::getWorkOrder, workOrderNumbers)
                .isNotNull(MaintainRecordEntity::getMaintainId)
                .select(MaintainRecordEntity::getFid,
                        MaintainRecordEntity::getMaintainId,
                        MaintainRecordEntity::getMaintainName,
                        MaintainRecordEntity::getWorkOrder
                ).list();

        // 工位-模型相关
        FacResult facResult = buildFac(allDefects, allMaintains);
        Map<Integer, FacilitiesEntity> fidMap = facResult.getFidMap();
        Map<Integer, String> modelIdNameMap = facResult.getModelIdNameMap();


        // 构造数据
        List<MetricsTopWorkOrderEntity> results = new ArrayList<>();
        for (String workOrderNumber : workOrderNumbers) {
            // 不良
            List<RecordWorkOrderUnqualifiedEntity> defects = allDefects.stream().filter(e -> Objects.equals(e.getWorkOrderNumber(), workOrderNumber)).collect(Collectors.toList());
            Map<Integer, String> defectIdNameMap = defects.stream().collect(Collectors.toMap(RecordWorkOrderUnqualifiedEntity::getDefectId, RecordWorkOrderUnqualifiedEntity::getAbnormalName, (v1, v2) -> v1));
            Map<Integer, Long> defectIdCountMap = defects.stream().collect(Collectors.groupingBy(RecordWorkOrderUnqualifiedEntity::getDefectId, Collectors.counting()));
            List<TopI<Integer>> defectTop = getTop(defectIdCountMap);

            // 维修
            List<MaintainRecordEntity> maintains = allMaintains.stream().filter(e -> Objects.equals(e.getWorkOrder(), workOrderNumber)).collect(Collectors.toList());
            Map<Integer, Long> maintainIdCountMap = maintains.stream().collect(Collectors.groupingBy(MaintainRecordEntity::getMaintainId, Collectors.counting()));
            Map<Integer, String> maintainIdNameMap = maintains.stream().collect(Collectors.toMap(MaintainRecordEntity::getMaintainId, MaintainRecordEntity::getMaintainName, (v1, v2) -> v1));
            List<TopI<Integer>> maintainTop = getTop(maintainIdCountMap);

            // 不良上报的工位类型
            Map<Integer, Long>  defectFacModelIdCountMap = defects.stream().filter(e -> fidMap.containsKey(e.getFid()))
                    .collect(Collectors.groupingBy(e -> fidMap.get(e.getFid()).getModelId(), Collectors.counting()));
            List<TopI<Integer>> defectFacModelTop = getTop(defectFacModelIdCountMap);

            // 维修上报的工位类型
            Map<Integer, Long> maintainFacModelIdCountMap = maintains.stream().filter(e -> fidMap.containsKey(e.getFid()))
                    .collect(Collectors.groupingBy(e -> fidMap.get(e.getFid()).getModelId(), Collectors.counting()));
            List<TopI<Integer>> maintainFacModelTop = getTop(maintainFacModelIdCountMap);

            for(int i = 0; i < TOP_N; i++) {
                TopI<Integer> defectTopI = defectTop.get(i);
                TopI<Integer> maintainTopI = maintainTop.get(i);
                // 工位模型
                TopI<Integer> defectFacModelTopI = defectFacModelTop.get(i);
                TopI<Integer> maintainFacModelTopI = maintainFacModelTop.get(i);

                MetricsTopWorkOrderEntity result = MetricsTopWorkOrderEntity.builder()
                        .workOrderNumber(workOrderNumber)
                        .rank(i+1)
                        .time(now)
                        // 不良
                        .defectId(defectTopI.getO())
                        .defectName(defectIdNameMap.get(defectTopI.getO()))
                        .defectCount(defectTopI.getCount())
                        // 维修
                        .maintainId(maintainTopI.getO())
                        .maintainName(maintainIdNameMap.get(maintainTopI.getO()))
                        .maintainCount(maintainTopI.getCount())
                        // 不良上报的工位类型
                        .defectFacModelId(defectFacModelTopI.getO())
                        .defectFacModelName(modelIdNameMap.get(defectFacModelTopI.getO()))
                        .defectFacModelCount(defectFacModelTopI.getCount())
                        // 维修上报的工位类型
                        .maintainFacModelId(maintainFacModelTopI.getO())
                        .maintainFacModelName(modelIdNameMap.get(maintainFacModelTopI.getO()))
                        .maintainFacModelCount(maintainFacModelTopI.getCount())
                        .build();
                results.add(result);
            }
        }
        if(CollUtil.isNotEmpty(results)) {
            metricsTopWorkOrderService.saveOrUpdateBatchByUnique(results);
            targetAlarmService.triggerAlarmInner(entity, results);
        }
    }

}
