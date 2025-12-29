package com.yelink.dfs.service.impl.target.metrics;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.target.metrics.MetricsProductOrderDailyEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsProductOrderDailyExportDTO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsProductOrderDailySelectDTO;
import com.yelink.dfs.service.target.metrics.MetricsProductOrderDailyService;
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
public class MetricsProductOrderDailyExtendService {
    private final MetricsProductOrderDailyService metricsProductOrderDailyService;

    /**
     * 分页查询
     *
     * @param selectDTO
     * @return
     */
    public Page<MetricsProductOrderDailyEntity> pageList(MetricsProductOrderDailySelectDTO selectDTO) {
        Page<MetricsProductOrderDailyEntity> page = metricsProductOrderDailyService.lambdaQuery()
                .like(StringUtils.isNotBlank(selectDTO.getProductOrderNumber()), MetricsProductOrderDailyEntity::getProductOrderNumber, selectDTO.getProductOrderNumber())
                .between(Objects.nonNull(selectDTO.getRecordDateStartTime()) && Objects.nonNull(selectDTO.getRecordDateEndTime()),
                        MetricsProductOrderDailyEntity::getRecordDate, selectDTO.getRecordDateStartTime(), selectDTO.getRecordDateEndTime())
                .page(new Page<>(selectDTO.getCurrent(), selectDTO.getSize()));
        return page;
    }

    /**
     * convertToExportDTO
     *
     * @param records
     * @return
     */
    public List<MetricsProductOrderDailyExportDTO> convertToExportDTO(List<MetricsProductOrderDailyEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return new ArrayList<>();
        }
        List<MetricsProductOrderDailyExportDTO> exportList = records.stream().map(res -> MetricsProductOrderDailyExportDTO.builder()
                .recordDate(res.getRecordDate())
                .productOrderNumber(res.getProductOrderNumber())
                .endPlanQuantity(res.getEndPlanQuantity())
                .endUnqualifiedQuantity(res.getEndPlanQuantity())
                .endProduceQuantity(res.getEndProduceQuantity())
                .endQualifiedRate(res.getEndQualifiedRate())
                .planQuantity(res.getPlanQuantity())
                .unqualifiedQuantity(res.getUnqualifiedQuantity())
                .produceQuantity(res.getProduceQuantity())
                .qualifiedRate(res.getQualifiedRate())
//                .unqualifiedRecordQuantity(res.getUnqualifiedRecordQuantity())
                .unqualifiedRecordItemQuantity(res.getUnqualifiedRecordItemQuantity())
//                .endUnqualifiedRecordQuantity(res.getEndUnqualifiedRecordQuantity())
                .endUnqualifiedRecordItemQuantity(res.getEndUnqualifiedRecordItemQuantity())
                .build())
                .collect(Collectors.toList());
        return exportList;
    }
}
