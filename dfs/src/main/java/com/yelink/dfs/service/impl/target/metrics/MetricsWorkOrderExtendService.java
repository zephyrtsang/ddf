package com.yelink.dfs.service.impl.target.metrics;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.order.CompletionRateEnum;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsWorkOrderExportDTO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsWorkOrderSelectDTO;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrderService;
import com.yelink.dfscommon.common.sort.SortDTO;
import lombok.AllArgsConstructor;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author sunwu
 * @Date 2023/8/17 16:46
 */
@Service
@AllArgsConstructor
public class MetricsWorkOrderExtendService {
    private final MetricsWorkOrderService metricsWorkOrderService;

    /**
     * 分页查询
     *
     * @param selectDTO
     * @return
     */
    public Page<MetricsWorkOrderEntity> pageList(MetricsWorkOrderSelectDTO selectDTO) {
        LambdaQueryWrapper<MetricsWorkOrderEntity> wrapper = new LambdaQueryWrapper<>();
        rateFilter(selectDTO.getQualifiedRate(), wrapper, MetricsWorkOrderEntity::getQualifiedRate);
        rateFilter(selectDTO.getFinishRate(), wrapper, MetricsWorkOrderEntity::getFinishRate);

        wrapper.in(CollectionUtils.isNotEmpty(selectDTO.getWorkOrderNumberList()), MetricsWorkOrderEntity::getWorkOrderNumber, selectDTO.getWorkOrderNumberList())
                .like(StringUtils.isNotBlank(selectDTO.getWorkOrderNumber()), MetricsWorkOrderEntity::getWorkOrderNumber, selectDTO.getWorkOrderNumber())
                .between(Objects.nonNull(selectDTO.getTimeStartTime()) && Objects.nonNull(selectDTO.getTimeEndTime()),
                        MetricsWorkOrderEntity::getTime, selectDTO.getTimeStartTime(), selectDTO.getTimeEndTime());
        if (CollectionUtils.isNotEmpty(selectDTO.getSortList())) {
            for (SortDTO sortDTO : selectDTO.getSortList()) {
                wrapper.orderBy("qualifiedRate".equals(sortDTO.getColumn()), Objects.isNull(sortDTO.getDesc()) || !sortDTO.getDesc(), MetricsWorkOrderEntity::getQualifiedRate);
            }
        }
        wrapper.orderByDesc(MetricsWorkOrderEntity::getTime)
                .orderByDesc(MetricsWorkOrderEntity::getId);
        Page<MetricsWorkOrderEntity> page = metricsWorkOrderService.page(new Page<>(selectDTO.getCurrent(), selectDTO.getSize()), wrapper);
        return page;
    }

    /**
     * convertToExportDTO
     *
     * @param records
     * @return
     */
    public List<MetricsWorkOrderExportDTO> convertToExportDTO(List<MetricsWorkOrderEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return new ArrayList<>();
        }
        List<MetricsWorkOrderExportDTO> exportList = records.stream().map(res -> MetricsWorkOrderExportDTO.builder()
                        .workOrderNumber(res.getWorkOrderNumber())
                        .planQuantity(res.getPlanQuantity())
                        .produceQuantity(res.getProduceQuantity())
                        .unqualifiedQuantity(res.getUnqualifiedQuantity())
                        .actualCapacity(res.getActualCapacity())
                        .actualWorkingHour(res.getActualWorkingHour())
                        .theoryWorkingHour(res.getTheoryWorkingHour())
                        .stopLineHour(res.getStopLineHour())
                        .finishRate(res.getFinishRate())
                        .qualifiedRate(res.getQualifiedRate())
                        .productEfficiencyRate(res.getProductEfficiencyRate())
                        .achievements(res.getAchievements())
                        .repairQuantity(res.getRepairQuantity())
                        .repairQualifiedQuantity(res.getRepairQualifiedQuantity())
                        .repairQuantityRate(res.getRepairQuantityRate())
                        .time(res.getTime())
                        .unqualifiedRecordQuantity(res.getUnqualifiedRecordQuantity())
                        .unqualifiedRecordItemQuantity(res.getUnqualifiedRecordItemQuantity())
                        .build())
                .collect(Collectors.toList());
        return exportList;
    }

    /**
     * 合格率过滤
     */
    private void rateFilter(String rate, LambdaQueryWrapper<MetricsWorkOrderEntity> wrapper, SFunction<MetricsWorkOrderEntity, ?> column) {
        if (StringUtils.isNotEmpty(rate) && Objects.nonNull(CompletionRateEnum.getByType(rate))) {
            switch (CompletionRateEnum.getByType(rate)) {
                // (0%,50%]
                case BETWEEN_ZERO_AND_FIFTY_PERCENT:
                    wrapper.gt(column, 0)
                            .le(column, 0.5);
                    break;
                // (50%,100)
                case BETWEEN_FIFTY_AND_ONE_HUNDRED_PERCENT:
                    wrapper.gt(column, 0.5)
                            .lt(column, 1);
                    break;
                // >=100%
                case GREATER_THAN_OR_EQUAL_TO_ONE_HUNDRED_PERCENT:
                    wrapper.ge(column, 1);
                    break;
                // <=0%或者完成率为空的
                default:
                    wrapper.and(o -> o.isNull(column)
                            .or().le(column, 0));
            }
        }
    }
}
