package com.yelink.dfs.service.impl.target.metrics;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.target.metrics.MetricsProductOrderMonthlyEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsProductOrderMonthlyExportDTO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsProductOrderMonthlySelectDTO;
import com.yelink.dfs.service.target.metrics.MetricsProductOrderMonthlyService;
import com.yelink.dfscommon.utils.DateUtil;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author shiqidi
 */
@Service
public class MetricsProductOrderMonthlyExtendService {
    @Resource
    private MetricsProductOrderMonthlyService metricsProductOrderMonthlyService;

    /**
     * 分页查询
     *
     * @param selectDTO
     * @return
     */
    public Page<MetricsProductOrderMonthlyEntity> pageList(MetricsProductOrderMonthlySelectDTO selectDTO) {
        Page<MetricsProductOrderMonthlyEntity> page = metricsProductOrderMonthlyService.lambdaQuery()
                .like(StringUtils.isNotBlank(selectDTO.getProductOrderNumber()), MetricsProductOrderMonthlyEntity::getProductOrderNumber, selectDTO.getProductOrderNumber())
                .between(Objects.nonNull(selectDTO.getRecordMonthStartTime()) && Objects.nonNull(selectDTO.getRecordMonthEndTime()),
                        MetricsProductOrderMonthlyEntity::getRecordMonth, selectDTO.getRecordMonthStartTime(), selectDTO.getRecordMonthEndTime())
                .page(new Page<>(selectDTO.getCurrent(), selectDTO.getSize()));
        return page;
    }

    /**
     * convertToExportDTO
     *
     * @param records
     * @return
     */
    public List<MetricsProductOrderMonthlyExportDTO> convertToExportDTO(List<MetricsProductOrderMonthlyEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return new ArrayList<>();
        }
        List<MetricsProductOrderMonthlyExportDTO> exportList = records.stream().map(res -> MetricsProductOrderMonthlyExportDTO.builder()
                .recordMonth(DateUtil.format(res.getRecordMonth(), DateUtil.MONTH_FORMAT))
                .productOrderNumber(res.getProductOrderNumber())
                .endPlanQuantity(res.getEndPlanQuantity())
                .endProduceQuantity(res.getEndProduceQuantity())
                .build())
                .collect(Collectors.toList());
        return exportList;
    }


}
