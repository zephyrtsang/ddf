package com.yelink.dfs.service.impl.target.metrics.method.inspection;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.entity.datax.InspectionSheetMaterialView;
import com.yelink.dfs.entity.datax.InspectionSheetView;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsIncomingInspectionDailyEntity;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.datax.InspectionSheetMaterialService;
import com.yelink.dfs.service.datax.InspectionSheetService;
import com.yelink.dfs.service.impl.datax.MetricsCommonService;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.target.metrics.MetricsIncomingInspectionDailyService;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.NullableDouble;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 来料检验 每日指标
 * @author idea
 */
@Slf4j
@Service("incomingInspectionDaily")
public class IncomingInspectionDailyImpl extends AbstractMethodServiceImpl {

    @Resource
    private MetricsCommonService commonService;
    @Resource
    private InspectionSheetService inspectionSheetService;
    @Resource
    private InspectionSheetMaterialService inspectionSheetMaterialService;
    @Resource
    private DictService dictService;
    @Resource
    private MetricsIncomingInspectionDailyService metricsIncomingInspectionDailyService;
    @Resource
    private MaterialService materialService;

    @Override
    public void deal(TargetModelEntity entity) {
        // 不存在视图, 始接返回
        if(!commonService.exitView(InspectionSheetMaterialView.class)) {
            log.warn("未获取qms相关表");
            return;
        }
        // 开始时间 - 结束时间
        Date now = new Date();
        Date recordDate = dictService.getRecordDate(now);
        Date startTime = dictService.getDayOutputBeginTime(now);
        Date endTime = DateUtil.addDate(startTime, 1);

        List<InspectionSheetView> sheets = inspectionSheetService.lambdaQuery()
                .between(InspectionSheetView::getFinishedTime, startTime, endTime)
                // 单据类型: 5 - 送检单
                .eq(InspectionSheetView::getInspectionSheetType, 5)
                .list();
        if(CollUtil.isEmpty(sheets)) {
            log.info("今日没有完成的送检单");
            return;
        }
        Map<String, InspectionSheetView> sheetNumberMap = sheets.stream().collect(Collectors.toMap(InspectionSheetView::getInspectionSheetCode, Function.identity()));
        List<InspectionSheetMaterialView> sheetDetail = inspectionSheetMaterialService.lambdaQuery()
                .in(InspectionSheetMaterialView::getInspectionSheetNumber, sheetNumberMap.keySet()).list();
        if(CollUtil.isEmpty(sheetDetail)) {
            log.info("今日完成的送检单没有物料明细");
            return;
        }
        // 物料
        List<String> materialCodes = sheetDetail.stream().map(InspectionSheetMaterialView::getMaterialCode).distinct().collect(Collectors.toList());
        Map<String, String> materialCodeNameMap = materialService.getMaterialCodeNameMap(materialCodes);
        // 构造元数据
        Map<String, List<MetricsIncomingInspectionDailyEntity>> group = sheetDetail.stream().map(e -> {
            InspectionSheetView sheet = sheetNumberMap.get(e.getInspectionSheetNumber());
            return MetricsIncomingInspectionDailyEntity.builder()
                    .materialCode(e.getMaterialCode())
                    .materialName(materialCodeNameMap.get(e.getMaterialCode()))
                    .supplierCode(Optional.ofNullable(sheet).map(InspectionSheetView::getSupplierCode).orElse(null))
                    .supplierName(Optional.ofNullable(sheet).map(InspectionSheetView::getSupplierName).orElse(null))
                    .recordDate(recordDate)
                    .comingQuantity(e.getOriginalQuantity())
                    .samplingQuantity(e.getSamplingQuantity())
                    .unqualifiedQuantity(e.getUnqualifiedQuantity())
                    .qualifiedQuantity(e.getQualifiedQuantity())
                    .time(now)
                    .build();
            // 按照最细维度分组
        }).collect(Collectors.groupingBy(MetricsIncomingInspectionDailyEntity::getUniCode));

        // 聚合， 构造需要保存的数据
        List<MetricsIncomingInspectionDailyEntity> results = group.values().stream().map(mates -> {
            MetricsIncomingInspectionDailyEntity mate = mates.get(0);
            // 把基础数据复制一份 -> 聚合的数据
            MetricsIncomingInspectionDailyEntity combine = BeanUtil.copyProperties(mate, MetricsIncomingInspectionDailyEntity.class);
            double comingQuantity = fn(mates, MetricsIncomingInspectionDailyEntity::getComingQuantity);
            double samplingQuantity = fn(mates, MetricsIncomingInspectionDailyEntity::getSamplingQuantity);
            double unqualifiedQuantity = fn(mates, MetricsIncomingInspectionDailyEntity::getUnqualifiedQuantity);
            double qualifiedQuantity = fn(mates, MetricsIncomingInspectionDailyEntity::getQualifiedQuantity);
            combine.setComingQuantity(comingQuantity);
            combine.setSamplingQuantity(samplingQuantity);
            combine.setUnqualifiedQuantity(unqualifiedQuantity);
            combine.setQualifiedQuantity(qualifiedQuantity);
            // 合格率
            combine.setQualifiedRate(NullableDouble.of(qualifiedQuantity).div(samplingQuantity).cal());
            return combine;
        }).collect(Collectors.toList());

        if(CollUtil.isNotEmpty(results)) {
            metricsIncomingInspectionDailyService.saveOrUpdateBatchByUnique(results);
            targetAlarmService.triggerAlarmInner(entity, results);
        }
    }

    private <T> double fn(Collection<T> mates, Function<T, Double> fn) {
        return mates.stream().map(fn).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
    }
}
