package com.yelink.dfs.service.impl.target.metrics;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderHourlyEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsWorkOrderHourlyExportDTO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsWorkOrderHourlySelectDTO;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrderHourlyService;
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
 * @Date 2023/8/17 16:43
 */
@Service
@AllArgsConstructor
public class MetricsWorkOrderHourlyExtendService {
    private final MetricsWorkOrderHourlyService metricsWorkOrderHourlyService;

    /**
     * 分页查询
     *
     * @param selectDTO
     * @return
     */
    public Page<MetricsWorkOrderHourlyEntity> pageList(MetricsWorkOrderHourlySelectDTO selectDTO) {
        Page<MetricsWorkOrderHourlyEntity> page = metricsWorkOrderHourlyService.lambdaQuery()
                .like(StringUtils.isNotBlank(selectDTO.getWorkOrderNumber()), MetricsWorkOrderHourlyEntity::getWorkOrderNumber, selectDTO.getWorkOrderNumber())
                .between(Objects.nonNull(selectDTO.getRecordTimeStartTime()) && Objects.nonNull(selectDTO.getRecordTimeEndTime()),
                        MetricsWorkOrderHourlyEntity::getRecordTime, selectDTO.getRecordTimeStartTime(), selectDTO.getRecordTimeEndTime())
                .page(new Page<>(selectDTO.getCurrent(), selectDTO.getSize()));
        return page;
    }

    /**
     * convertToExportDTO
     *
     * @param records
     * @return
     */
    public List<MetricsWorkOrderHourlyExportDTO> convertToExportDTO(List<MetricsWorkOrderHourlyEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return new ArrayList<>();
        }
        List<MetricsWorkOrderHourlyExportDTO> exportList = records.stream().map(res -> MetricsWorkOrderHourlyExportDTO.builder()
                .workOrderNumber(res.getWorkOrderNumber())
                .produceQuantity(res.getProduceQuantity())
                .inspectionQuantity(res.getInspectionQuantity())
                .unqualifiedQuantity(res.getUnqualifiedQuantity())
                .inputQuantity(res.getInputQuantity())
                .makingQuantity(res.getMakingQuantity())
                .qualifiedRate(res.getQualifiedRate())
//                .isSum(res.getIsSum())
                .recordTime(res.getRecordTime())
                .time(res.getTime())
//                .unqualifiedRecordQuantity(res.getUnqualifiedRecordQuantity())
                .unqualifiedRecordItemQuantity(res.getUnqualifiedRecordItemQuantity())
                .directAccessQuantity(res.getDirectAccessQuantity())
                .build())
                .collect(Collectors.toList());
        return exportList;
    }

}
