package com.yelink.dfs.service.impl.target.metrics.method.workorder;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.ShowExtraNameDTO;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderProcedureEntity;
import com.yelink.dfs.service.code.ProductFlowCodeRecordService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrderProcedureService;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.dfs.code.ProductFlowCodeRecordStateEnum;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.NullableDouble;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 工单工序统计
 * @author idea
 */
@Deprecated
@Service("workOrderProcedure")
@Slf4j
public class WorkOrderProcedureImpl extends AbstractMethodServiceImpl {

    @Resource
    private ProductFlowCodeRecordService productFlowCodeRecordService;
    @Resource
    private CraftProcedureService craftProcedureService;
    @Resource
    private MetricsWorkOrderProcedureService metricsWorkOrderProcedureService;
    @Resource
    private DictService dictService;
    @Resource
    private WorkOrderService workOrderService;

    @Override
    public void deal(TargetModelEntity entity) {
        // 时间
        Date now = new Date();
        Date startTime = dictService.getDayOutputBeginTime(now);
        Date endTime = DateUtil.addDate(startTime, 1);
        // 挂起 + 投产 + 当日已完成
        List<WorkOrderEntity> workOrders = workOrderService.lambdaQuery()
                .in(WorkOrderEntity::getState, WorkOrderStateEnum.INVESTMENT.getCode(), WorkOrderStateEnum.HANG_UP.getCode())
                .or(wrapper -> wrapper
                        .eq(WorkOrderEntity::getState, WorkOrderStateEnum.FINISHED.getCode())
                        .ge(WorkOrderEntity::getStateChangeTime, startTime)
                        .lt(WorkOrderEntity::getStateChangeTime, endTime)
                )
                .list();
        if(CollUtil.isEmpty(workOrders)) {
            log.info(" [工单工序统计] 当前没有需要统计的工单");
            return;
        }
        workOrderService.showWorkOrdersExtraName(workOrders, ShowExtraNameDTO.builder().material(true).build());
        Map<String, WorkOrderEntity> workOrderNumberMap = workOrders.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, Function.identity()));
        // 过站记录
        List<ProductFlowCodeRecordEntity> allFlowCodeRecords = productFlowCodeRecordService.lambdaQuery()
                .in(ProductFlowCodeRecordEntity::getRelationNumber, workOrderNumberMap.keySet())
                .isNotNull(ProductFlowCodeRecordEntity::getProdureId)
                .list();
        if(CollUtil.isEmpty(allFlowCodeRecords)) {
            log.info(" [工单工序统计] 当前涉及的工单没有过站记录");
            return;
        }
        // 工艺工序名称映射
        List<Integer> craftProcedureIds = allFlowCodeRecords.stream().map(ProductFlowCodeRecordEntity::getProdureId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Integer, CraftProcedureEntity> craftProcedureIdMap = craftProcedureService.listByIds(craftProcedureIds).stream().collect(Collectors.toMap(CraftProcedureEntity::getId, Function.identity()));
        List<MetricsWorkOrderProcedureEntity> results = new ArrayList<>();
        // 1. 按工单分组
        Map<String, List<ProductFlowCodeRecordEntity>> workOrderRecordGroup = allFlowCodeRecords.stream().collect(Collectors.groupingBy(ProductFlowCodeRecordEntity::getRelationNumber));
        for (Map.Entry<String, List<ProductFlowCodeRecordEntity>> workOrderEntry : workOrderRecordGroup.entrySet()) {
            String workOrderNumber = workOrderEntry.getKey();
            WorkOrderEntity workOrder = workOrderNumberMap.get(workOrderNumber);
            String materialCode = workOrder.getMaterialCode();
            String materialName = workOrder.getMaterialName();

            List<ProductFlowCodeRecordEntity> flowCodeRecords = workOrderEntry.getValue();

            // 2. 按工艺工序分组
            Map<Integer, List<ProductFlowCodeRecordEntity>> craftProcedureRecordGroup = flowCodeRecords.stream().collect(Collectors.groupingBy(ProductFlowCodeRecordEntity::getProdureId));
            for (Map.Entry<Integer, List<ProductFlowCodeRecordEntity>> craftProcedureEntry : craftProcedureRecordGroup.entrySet()) {
                Integer craftProcedureId = craftProcedureEntry.getKey();
                CraftProcedureEntity craftProcedure = craftProcedureIdMap.get(craftProcedureId);
                if(craftProcedure == null) {
                    continue;
                }
                List<ProductFlowCodeRecordEntity> reports = craftProcedureEntry.getValue();
                // 不良数
                long crossingQuantity = reports.stream().map(ProductFlowCodeRecordEntity::getProductFlowCode).distinct().count();
                long unqualifiedQuantity = reports.stream().filter(e -> Boolean.TRUE.equals(e.getIsUnqualified())).map(ProductFlowCodeRecordEntity::getProductFlowCode).distinct().count();
                long crossingFinishQuantity = reports.stream().filter(e -> ProductFlowCodeRecordStateEnum.COMPLETE.getCode().equals(e.getState())).map(ProductFlowCodeRecordEntity::getProductFlowCode).distinct().count();
                // 所有上一道工序过站完成
                Long allSupCrossingFinishQuantity = getAllSupCrossingFinishQuantity(craftProcedure, craftProcedureIdMap, craftProcedureRecordGroup);
                MetricsWorkOrderProcedureEntity result = MetricsWorkOrderProcedureEntity.builder()
                        .workOrderNumber(workOrderNumber)
                        .materialCode(materialCode)
                        .materialName(materialName)
                        .craftProcedureId(craftProcedureId)
                        .craftProcedureName(craftProcedure.getProcedureName())
                        .crossingQuantity((double) crossingQuantity)
                        .unqualifiedQuantity((double) unqualifiedQuantity)
                        .crossingFinishQuantity((double) crossingFinishQuantity)
                        // 损耗率： 所有上一道工序过站完成 - $过站完成数 / 所有上一道工序过站完成
                        .attritionRate(
                                NullableDouble.of(
                                        NullableDouble.of(allSupCrossingFinishQuantity).sub(crossingFinishQuantity).cal()
                                ).div(allSupCrossingFinishQuantity).cal()
                        )
                        .time(now)
                        .build();
                results.add(result);
            }
        }
        if(CollUtil.isNotEmpty(results)) {
            metricsWorkOrderProcedureService.saveOrUpdateBatchByUnique(results);
            targetAlarmService.triggerAlarmInner(entity, results);
        }
    }

    /**
     * 获取上游所有的工序的过站完成数
     * <p>*上一道工序的下游数 > 1, 则当前工序不统计 （上游右分支会导致存在遗漏, 这种场景不进行统计）</p>
     * @param craftProcedureRecordGroup 当前工单下，过站记录按工艺工序分组
     */
    public static Long getAllSupCrossingFinishQuantity(CraftProcedureEntity craftProcedure, Map<Integer, CraftProcedureEntity> craftProcedureIdMap, Map<Integer, List<ProductFlowCodeRecordEntity>> craftProcedureRecordGroup) {
        String supProcedureIdsStr = craftProcedure.getSupProcedureId();
        if(StrUtil.isBlank(supProcedureIdsStr)) {
            return null;
        }
        List<Integer> supProcedureIds;
        try {
            supProcedureIds = Arrays.stream(supProcedureIdsStr.split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
        }catch (Exception ex) {
            log.warn("[工单工序统计] 上一道工序ID格式不正确: {}", supProcedureIdsStr);
            return  null;
        }
        long result = 0L;
        for (Integer supProcedureId : supProcedureIds) {
            CraftProcedureEntity supProcedure = craftProcedureIdMap.get(supProcedureId);
            List<ProductFlowCodeRecordEntity> supReports = craftProcedureRecordGroup.getOrDefault(supProcedureId, Collections.emptyList());
            // 上一道工序没有扫码过站记录
            if(CollUtil.isEmpty(supReports)) {
                continue;
            }
            // 这里的craftProcedureIdMap可能不包含完整的工艺工序(提炼自过站记录)，找不到直接看下一个
            if(supProcedure == null) {
                continue;
            }
            // 理论上应该有的，排除一波脏数据
            if(StrUtil.isBlank(supProcedure.getNextProcedureId())) {
                continue;
            }
            // 上一道工序存在多个下游
            if(supProcedure.getNextProcedureId().contains(Constant.SEP)) {
                return null;
            }
            result += supReports.stream().filter(e -> ProductFlowCodeRecordStateEnum.COMPLETE.getCode().equals(e.getState())).map(ProductFlowCodeRecordEntity::getProductFlowCode).distinct().count();
        }
        return result;
    }

}
