package com.yelink.dfs.service.impl.target.metrics.method.procedure;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.entity.code.CodeReportEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsProcedureHourlyEntity;
import com.yelink.dfs.service.code.CodeReportService;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.target.metrics.MetricsProcedureHourlyService;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.NullableDouble;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;


/**
 * 工序小时统计
 * @author idea
 */
@Slf4j
@Service("procedureHourly")
public class ProcedureHourlyImpl extends AbstractMethodServiceImpl {

    @Resource
    private CodeReportService codeReportService;
    @Resource
    private CraftProcedureService craftProcedureService;
    @Resource
    private MetricsProcedureHourlyService metricsProcedureHourlyService;


    @Override
    public void deal(TargetModelEntity entity) {
        Date now = new Date();
        // 获取当前整时
        Date recordTime = DateUtil.getTimeIgnoreMs(now);
        Date endTime = DateUtil.addHour(recordTime, 1);

        // 查产出
        List<CodeReportEntity> reportList = codeReportService.lambdaQuery()
                .eq(CodeReportEntity::getIsReport, true)
                .ge(CodeReportEntity::getReportTime, recordTime)
                .lt(CodeReportEntity::getReportTime, endTime)
                .isNotNull(CodeReportEntity::getReportProdureId)
                .list();

        // 查投入
        List<CodeReportEntity> inputList = codeReportService.lambdaQuery()
                .eq(CodeReportEntity::getIsInput, true)
                .ge(CodeReportEntity::getInputTime, recordTime)
                .lt(CodeReportEntity::getInputTime, endTime)
                .isNotNull(CodeReportEntity::getReportProdureId)
                .list();

        // 查不良
        List<CodeReportEntity> unqualifiedList = codeReportService.lambdaQuery()
                .eq(CodeReportEntity::getIsUnqualified, true)
                .ge(CodeReportEntity::getUnqualifiedTime, recordTime)
                .lt(CodeReportEntity::getUnqualifiedTime, endTime)
                .isNotNull(CodeReportEntity::getReportProdureId)
                .list();
        // 按照工艺工序分组
        Map<Integer, List<CodeReportEntity>> reportMap = reportList.stream().collect(Collectors.groupingBy(CodeReportEntity::getReportProdureId));
        Map<Integer, List<CodeReportEntity>> inputMap = inputList.stream().collect(Collectors.groupingBy(CodeReportEntity::getReportProdureId));
        Map<Integer, List<CodeReportEntity>> unqualifiedMap = unqualifiedList.stream().collect(Collectors.groupingBy(CodeReportEntity::getReportProdureId));

        // 工艺工序的id集合
        Set<Integer> craftProcedureIds = Stream.of(reportList, inputList, unqualifiedList).flatMap(Collection::stream).map(CodeReportEntity::getReportProdureId).collect(Collectors.toSet());
        if(CollUtil.isEmpty(craftProcedureIds)) {
            log.info("正在 [工序小时统计] 当前没有需要统计的记录");
            return;
        }

        List<CraftProcedureEntity> craftProcedures = craftProcedureService.listByIds(craftProcedureIds);
        List<MetricsProcedureHourlyEntity> results = craftProcedures.stream().map(craftProcedure -> {
            double produceQuantity = getQuantity(reportMap, craftProcedure);
            double inputQuantity = getQuantity(inputMap, craftProcedure);
            double unqualifiedQuantity = getQuantity(unqualifiedMap, craftProcedure);
            return MetricsProcedureHourlyEntity.builder()
                    .produceQuantity(produceQuantity)
                    .inputQuantity(inputQuantity)
                    .unqualifiedQuantity(unqualifiedQuantity)
                    .qualifiedRate(NullableDouble.of(produceQuantity).div(produceQuantity + unqualifiedQuantity).cal())
                    .time(now)
                    .recordTime(recordTime)
                    .procedureId(craftProcedure.getProcedureId())
                    .procedureName(craftProcedure.getProcedureName())
                    .build();
        }).collect(Collectors.toList());
        log.info("正在 [工序小时统计], 共{}条数据", results.size());
        if(CollUtil.isNotEmpty(results)) {
            metricsProcedureHourlyService.saveOrUpdateBatchByUnique(results, recordTime);
            targetAlarmService.triggerAlarmInner(entity, results);
        }
    }

    private double getQuantity(Map<Integer, List<CodeReportEntity>> reportMap, CraftProcedureEntity craftProcedure) {
        return reportMap.getOrDefault(craftProcedure.getId(), Collections.emptyList()).size();
    }
}
