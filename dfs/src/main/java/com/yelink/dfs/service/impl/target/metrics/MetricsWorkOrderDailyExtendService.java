package com.yelink.dfs.service.impl.target.metrics;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderDailyEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsWorkOrderDailyExportDTO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsWorkOrderDailySelectDTO;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrderDailyService;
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
 * @Date 2023/8/17 16:40
 */
@Service
@AllArgsConstructor
public class MetricsWorkOrderDailyExtendService {
    private final MetricsWorkOrderDailyService metricsWorkOrderDailyService;

    /**
     * 分页查询
     *
     * @param selectDTO
     * @return
     */
    public Page<MetricsWorkOrderDailyEntity> pageList(MetricsWorkOrderDailySelectDTO selectDTO) {
        Page<MetricsWorkOrderDailyEntity> page = metricsWorkOrderDailyService.lambdaQuery()
                .like(StringUtils.isNotBlank(selectDTO.getWorkOrderNumber()), MetricsWorkOrderDailyEntity::getWorkOrderNumber, selectDTO.getWorkOrderNumber())
                .between(Objects.nonNull(selectDTO.getRecordDateStartTime()) && Objects.nonNull(selectDTO.getRecordDateEndTime()),
                        MetricsWorkOrderDailyEntity::getRecordDate, selectDTO.getRecordDateStartTime(), selectDTO.getRecordDateEndTime())
                .page(new Page<>(selectDTO.getCurrent(), selectDTO.getSize()));
        return page;
    }

    /**
     * convertToExportDTO
     *
     * @param records
     * @return
     */
    public List<MetricsWorkOrderDailyExportDTO> convertToExportDTO(List<MetricsWorkOrderDailyEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return new ArrayList<>();
        }
        List<MetricsWorkOrderDailyExportDTO> exportList = records.stream().map(res -> MetricsWorkOrderDailyExportDTO.builder()
                .workOrderNumber(res.getWorkOrderNumber())
                .planQuantity(res.getPlanQuantity())
                .produceQuantity(res.getProduceQuantity())
                .unqualifiedQuantity(res.getUnqualifiedQuantity())
                .directAccessQuantity(res.getDirectAccessQuantity())
//                .workingPeopleQuantity(res.getWorkingPeopleQuantity())
//                .actualWorkingHour(res.getActualWorkingHour())
                .theoryWorkingHour(res.getTheoryWorkingHour())
                .qualifiedRate(res.getQualifiedRate())
//                .productEfficiencyRate(res.getProductEfficiencyRate())
//                .achievements(res.getAchievements())
                .repairQuantity(res.getRepairQuantity())
                .repairQualifiedQuantity(res.getRepairQualifiedQuantity())
//                .repairQuantityRate(res.getRepairQuantityRate())
                .recordDate(res.getRecordDate())
                .time(res.getTime())
//                .unqualifiedRecordQuantity(res.getUnqualifiedRecordQuantity())
                .unqualifiedRecordItemQuantity(res.getUnqualifiedRecordItemQuantity())
                .build())
                .collect(Collectors.toList());
        return exportList;
    }
}
