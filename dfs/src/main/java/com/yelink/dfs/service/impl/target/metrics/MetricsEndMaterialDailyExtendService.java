package com.yelink.dfs.service.impl.target.metrics;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.target.metrics.MetricsEndMaterialDailyEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsMaterialDailyExportDTO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsMaterialDailySelectDTO;
import com.yelink.dfs.service.target.metrics.MetricsEndMaterialDailyService;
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
public class MetricsEndMaterialDailyExtendService {
    private final MetricsEndMaterialDailyService metricsEndMaterialDailyService;

    /**
     * 分页查询
     *
     * @param selectDTO
     * @return
     */
    public Page<MetricsEndMaterialDailyEntity> pageList(MetricsMaterialDailySelectDTO selectDTO) {
        Page<MetricsEndMaterialDailyEntity> page = metricsEndMaterialDailyService.lambdaQuery()
                .like(StringUtils.isNotBlank(selectDTO.getMaterialCode()), MetricsEndMaterialDailyEntity::getMaterialCode, selectDTO.getMaterialCode())
                .between(Objects.nonNull(selectDTO.getRecordDateStartTime()) && Objects.nonNull(selectDTO.getRecordDateEndTime()),
                        MetricsEndMaterialDailyEntity::getRecordDate, selectDTO.getRecordDateStartTime(), selectDTO.getRecordDateEndTime())
                .page(new Page<>(selectDTO.getCurrent(), selectDTO.getSize()));
        return page;
    }

    /**
     * convertToExportDTO
     *
     * @param records
     * @return
     */
    public List<MetricsMaterialDailyExportDTO> convertToExportDTO(List<MetricsEndMaterialDailyEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return new ArrayList<>();
        }
        List<MetricsMaterialDailyExportDTO> exportList = records.stream().map(res -> MetricsMaterialDailyExportDTO.builder()
                .recordDate(res.getRecordDate())
                .materialCode(res.getMaterialCode())
                .produceQuantity(res.getProduceQuantity())
                .unqualifiedQuantity(res.getUnqualifiedQuantity())
                .directAccessQuantity(res.getDirectAccessQuantity())
                .perWorkingHours(res.getPerWorkingHours())
                .qualifiedRate(res.getQualifiedRate())
                .directAccessRate(res.getDirectAccessRate())
                .build())
                .collect(Collectors.toList());
        return exportList;
    }
}
