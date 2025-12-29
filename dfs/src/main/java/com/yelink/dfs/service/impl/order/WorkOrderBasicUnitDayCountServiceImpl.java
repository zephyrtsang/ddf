package com.yelink.dfs.service.impl.order;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitCountEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitDayCountEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.mapper.order.WorkOrderBasicUnitDayCountMapper;
import com.yelink.dfs.mapper.order.WorkOrderMapper;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitCountService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitDayCountService;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.NullableDouble;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * @author idea
 */
@Service
@Slf4j
public class WorkOrderBasicUnitDayCountServiceImpl extends ServiceImpl<WorkOrderBasicUnitDayCountMapper, WorkOrderBasicUnitDayCountEntity> implements WorkOrderBasicUnitDayCountService {

    @Resource
    private WorkOrderMapper workOrderMapper;
    @Resource
    private DictService dictService;
    @Resource
    private WorkOrderBasicUnitCountService workOrderBasicUnitCountService;
    @Resource
    private WorkCenterService workCenterService;
    @Override
    public void batchUpsertByUniCode(List<WorkOrderBasicUnitDayCountEntity> originResults, boolean refreshAll) {
        // 校验 + 格式化： 防脏
        List<WorkOrderBasicUnitDayCountEntity> results = originResults.stream().filter(e -> {
            if(e == null) {
                return false;
            }
            boolean valid = e.isValid();
            if(!valid) {
                log.warn(String.format("%s 判断为脏数据, 忽略本条数据", e.getUniCode()));
            }
            return valid;
        }).peek(e -> e.setRecordDate(DateUtil.formatToDate(e.getRecordDate(), DateUtil.DATE_FORMAT))).collect(Collectors.toList());
        // 无新数据
        if(CollUtil.isEmpty(results)) {
            return ;
        }
        List<String> uniCodes = results.stream().map(WorkOrderBasicUnitDayCountEntity::getUniCode).distinct().collect(Collectors.toList());
        // 旧数据(同工单+生产基本单元)
        List<String> basicCodes = results.stream().map(WorkOrderBasicUnitDayCountEntity::buildBasicCode).distinct().collect(Collectors.toList());
        List<WorkOrderBasicUnitDayCountEntity> existDayCounts;
        if(refreshAll) {
            existDayCounts = this.lambdaQuery().and(o -> {
                for (String basicCode : basicCodes) {
                    o.or().likeRight(WorkOrderBasicUnitDayCountEntity::getUniCode, basicCode + Constant.UNDERLINE);
                }
            }).list();
        }else {
            existDayCounts = this.lambdaQuery().in(WorkOrderBasicUnitDayCountEntity::getUniCode, uniCodes).list();
        }
        Map<String, WorkOrderBasicUnitDayCountEntity> existUniCodeMap = existDayCounts.stream().collect(Collectors.toMap(WorkOrderBasicUnitDayCountEntity::getUniCode, Function.identity()));
        // 是否刷新所有的, 之前存在但本次不存在的uniCode数据被剔除
        if(refreshAll) {
            // 单差集
            Collection<String> subtract = CollUtil.subtract(existUniCodeMap.keySet(), uniCodes);
            if(CollUtil.isNotEmpty(subtract)) {
                this.lambdaUpdate().in(WorkOrderBasicUnitDayCountEntity::getUniCode, subtract).remove();
            }
        }

        // 如有遗漏的物料相关信息
        Map<String, String> workOrderNumberMaterialCodeMap = Collections.emptyMap();
        List<WorkOrderBasicUnitDayCountEntity> lossMaterialResults = results.stream().filter(e -> StrUtil.isBlank(e.getMaterialCode())).collect(Collectors.toList());
        if(CollUtil.isNotEmpty(lossMaterialResults)) {
            List<String> workOrderNumbers = lossMaterialResults.stream().map(WorkOrderBasicUnitDayCountEntity::getWorkOrderNumber).collect(Collectors.toList());
            workOrderNumberMaterialCodeMap = workOrderMapper.selectList(Wrappers.lambdaQuery(WorkOrderEntity.class).in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers))
                    .stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, WorkOrderEntity::getMaterialCode));
        }
        // 构建插入更新的数据
        Date now = new Date();
        List<WorkOrderBasicUnitDayCountEntity> upsertList = new ArrayList<>();
        for (WorkOrderBasicUnitDayCountEntity result : results) {
            // 其他数据补充
            if(StrUtil.isBlank(result.getMaterialCode())) {
                result.setMaterialCode(workOrderNumberMaterialCodeMap.get(result.getWorkOrderNumber()));
            }
            // 判断是新增还是更新
            WorkOrderBasicUnitDayCountEntity old = existUniCodeMap.get(result.getUniCode());
            if(old != null) {
                result.setId(old.getId());
                // 数据不变则不更新
                boolean compareSame = EqualsBuilder.reflectionEquals(old, result, Arrays.asList("uniCode", "updateTime"));
                if(compareSame) {
                    continue;
                }
            }
            result.setUpdateTime(now);
            upsertList.add(result);
        }
        this.saveOrUpdateBatch(upsertList);

    }

    @Override
    public void upsert(WorkOrderBasicUnitDayCountEntity result) {
        this.batchUpsertByUniCode(Collections.singletonList(result), false);
    }

    @Override
    public void updateByMac(WorkOrderEntity workOrder, Integer productionBasicUnitId, boolean isMain) {
        if(workOrder == null || productionBasicUnitId == null) {
            return;
        }
        Date recordDate = dictService.getRecordDate(new Date());
        String workOrderNumber = workOrder.getWorkOrderNumber();
        String productionBasicUnitType;
        if(isMain) {
            productionBasicUnitType = workOrder.getWorkCenterType();
        }else {
            WorkCenterEntity workCenter = workCenterService.getByIdCache(workOrder.getWorkCenterId());
            productionBasicUnitType = workCenter.getRelevanceType();
            if(StringUtils.isBlank(productionBasicUnitType)) {
                log.error("计数器刷新报工统计, 工单:{}不存在关联资源：{}", workOrderNumber, productionBasicUnitId);
                return;
            }
        }
        // 理论上这里要有值了
        WorkOrderBasicUnitCountEntity basicUnitCount = workOrderBasicUnitCountService.lambdaQuery()
                .eq(WorkOrderBasicUnitCountEntity::getWorkOrderNumber, workOrderNumber)
                .eq(WorkOrderBasicUnitCountEntity::getProductionBasicUnitType, productionBasicUnitType)
                .eq(WorkOrderBasicUnitCountEntity::getProductionBasicUnitId, productionBasicUnitId)
                .last("limit 1")
                .one();
        double total = Optional.ofNullable(basicUnitCount).map(WorkOrderBasicUnitCountEntity::getCount).orElse(0d);
        double totalUnqualified = Optional.ofNullable(basicUnitCount).map(WorkOrderBasicUnitCountEntity::getUnqualified).orElse(0d);
        // 找今天之前的dayCount
        List<WorkOrderBasicUnitDayCountEntity> dayCountsBeforeToday = this.lambdaQuery()
                .eq(WorkOrderBasicUnitDayCountEntity::getWorkOrderNumber, workOrderNumber)
                .eq(WorkOrderBasicUnitDayCountEntity::getProductionBasicUnitType, productionBasicUnitType)
                .eq(WorkOrderBasicUnitDayCountEntity::getProductionBasicUnitId, productionBasicUnitId)
                .lt(WorkOrderBasicUnitDayCountEntity::getRecordDate, recordDate)
                .list();
        double totalBeforeToday = dayCountsBeforeToday.stream().map(WorkOrderBasicUnitDayCountEntity::getCount).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
        double totalUnqualifiedBeforeToday = dayCountsBeforeToday.stream().map(WorkOrderBasicUnitDayCountEntity::getUnqualified).filter(Objects::nonNull).reduce(Double::sum).orElse(0d);
        // 用完成数量减去今天之前的完成数，求出今天的数量
        double todayCount = NullableDouble.of(total).sub(totalBeforeToday).lower(0).cal(0);
        double todayUnqualified = NullableDouble.of(totalUnqualified).sub(totalUnqualifiedBeforeToday).lower(0).cal(0);
        this.upsert(
                WorkOrderBasicUnitDayCountEntity.builder()
                        .workOrderNumber(workOrderNumber)
                        .productionBasicUnitType(productionBasicUnitType)
                        .productionBasicUnitId(productionBasicUnitId)
                        .recordDate(recordDate)
                        .count(todayCount)
                        .unqualified(todayUnqualified)
                        .isMain(isMain)
                        .build()
        );
    }
}
