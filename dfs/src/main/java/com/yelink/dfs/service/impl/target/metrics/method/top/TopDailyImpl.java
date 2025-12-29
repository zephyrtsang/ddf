package com.yelink.dfs.service.impl.target.metrics.method.top;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsTopDailyEntity;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.impl.target.AbstractTopServiceImpl;
import com.yelink.dfs.service.maintain.MaintainRecordService;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfs.service.target.metrics.MetricsTopDailyService;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 每日排行
 * @author idea
 */
@Slf4j
@Service("topDaily")
public class TopDailyImpl extends AbstractTopServiceImpl {

    @Resource
    private RecordWorkOrderUnqualifiedService recordWorkOrderUnqualifiedService;
    @Resource
    private DictService dictService;
    @Resource
    private MaintainRecordService maintainRecordService;
    @Resource
    private MetricsTopDailyService metricsTopDailyService;

    @Override
    public void deal(TargetModelEntity entity) {
        Date now = new Date();
        // 记录日期
        Date recordDate = dictService.getRecordDate(now);
        Date startTime = dictService.getDayOutputBeginTime(now);
        Date endTime = DateUtil.addDate(startTime, 1);
        // 不良
        List<RecordWorkOrderUnqualifiedEntity> defects = recordWorkOrderUnqualifiedService.lambdaQuery()
                .eq(RecordWorkOrderUnqualifiedEntity::getRecordDate, recordDate)
                .isNotNull(RecordWorkOrderUnqualifiedEntity::getDefectId)
                .select(RecordWorkOrderUnqualifiedEntity::getFid,
                        RecordWorkOrderUnqualifiedEntity::getDefectId,
                        RecordWorkOrderUnqualifiedEntity::getAbnormalName
                ).list();
        Map<Integer, String> defectIdNameMap = defects.stream().collect(Collectors.toMap(RecordWorkOrderUnqualifiedEntity::getDefectId, RecordWorkOrderUnqualifiedEntity::getAbnormalName, (v1, v2) -> v1));
        Map<Integer, Long> defectIdCountMap = defects.stream().collect(Collectors.groupingBy(RecordWorkOrderUnqualifiedEntity::getDefectId, Collectors.counting()));
        List<TopI<Integer>> defectTop = getTop(defectIdCountMap);

        // 维修
        List<MaintainRecordEntity> maintains = maintainRecordService.lambdaQuery()
                .between(MaintainRecordEntity::getCreateTime, startTime, endTime)
                .isNotNull(MaintainRecordEntity::getMaintainId)
                .select(MaintainRecordEntity::getFid,
                        MaintainRecordEntity::getMaintainId,
                        MaintainRecordEntity::getMaintainName
                ).list();
        Map<Integer, Long> maintainIdCountMap = maintains.stream().collect(Collectors.groupingBy(MaintainRecordEntity::getMaintainId, Collectors.counting()));
        List<TopI<Integer>> maintainTop = getTop(maintainIdCountMap);
        Map<Integer, String> maintainIdNameMap = maintains.stream().collect(Collectors.toMap(MaintainRecordEntity::getMaintainId, MaintainRecordEntity::getMaintainName, (v1, v2) -> v1));

        // 工位-模型相关
        FacResult facResult = buildFac(defects, maintains);
        Map<Integer, FacilitiesEntity> fidMap = facResult.getFidMap();
        Map<Integer, String> modelIdNameMap = facResult.getModelIdNameMap();

        // 不良上报的工位类型
        Map<Integer, Long>  defectFacModelIdCountMap = defects.stream().filter(e -> fidMap.containsKey(e.getFid()))
                .collect(Collectors.groupingBy(e -> fidMap.get(e.getFid()).getModelId(), Collectors.counting()));
        List<TopI<Integer>> defectFacModelTop = getTop(defectFacModelIdCountMap);

        // 维修上报的工位类型
        Map<Integer, Long> maintainFacModelIdCountMap = maintains.stream().filter(e -> fidMap.containsKey(e.getFid()))
                .collect(Collectors.groupingBy(e -> fidMap.get(e.getFid()).getModelId(), Collectors.counting()));
        List<TopI<Integer>> maintainFacModelTop = getTop(maintainFacModelIdCountMap);

        // 构造数据
        List<MetricsTopDailyEntity> results = new ArrayList<>();
        for(int i = 0; i < TOP_N; i++) {
            TopI<Integer> defectTopI = defectTop.get(i);
            TopI<Integer> maintainTopI = maintainTop.get(i);
            // 工位模型
            TopI<Integer> defectFacModelTopI = defectFacModelTop.get(i);
            TopI<Integer> maintainFacModelTopI = maintainFacModelTop.get(i);

            MetricsTopDailyEntity result = MetricsTopDailyEntity.builder()
                    .recordDate(recordDate)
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
        if(CollUtil.isNotEmpty(results)) {
            metricsTopDailyService.saveOrUpdateBatchByUnique(results);
            targetAlarmService.triggerAlarmInner(entity, results);
        }
    }

}
