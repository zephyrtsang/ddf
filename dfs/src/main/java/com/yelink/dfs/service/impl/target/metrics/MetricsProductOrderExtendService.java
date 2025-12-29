package com.yelink.dfs.service.impl.target.metrics;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.target.metrics.MetricsProductOrderEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsProductOrderExportDTO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsProductOrderSelectDTO;
import com.yelink.dfs.service.target.metrics.MetricsProductOrderService;
import lombok.AllArgsConstructor;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author sunwu
 * @Date 2023/8/17 16:46
 */
@Service
@AllArgsConstructor
public class MetricsProductOrderExtendService {
    private final MetricsProductOrderService metricsProductOrderService;

    /**
     * 分页查询
     *
     * @param selectDTO
     * @return
     */
    public Page<MetricsProductOrderEntity> pageList(MetricsProductOrderSelectDTO selectDTO) {
        Page<MetricsProductOrderEntity> page = metricsProductOrderService.lambdaQuery()
                .like(StringUtils.isNotBlank(selectDTO.getProductOrderNumber()), MetricsProductOrderEntity::getProductOrderNumber, selectDTO.getProductOrderNumber())
                .page(new Page<>(selectDTO.getCurrent(), selectDTO.getSize()));
        return page;
    }

    /**
     * convertToExportDTO
     *
     * @param records
     * @return
     */
    public List<MetricsProductOrderExportDTO> convertToExportDTO(List<MetricsProductOrderEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return new ArrayList<>();
        }
        List<MetricsProductOrderExportDTO> exportList = records.stream().map(res -> MetricsProductOrderExportDTO.builder()
                .productOrderNumber(res.getProductOrderNumber())
                .endPlanQuantity(res.getEndPlanQuantity())
                .endProduceQuantity(res.getEndProduceQuantity())
                .endUnqualifiedQuantity(res.getEndUnqualifiedQuantity())
                .orderPlanQuantity(res.getOrderPlanQuantity())
                .orderProduceQuantity(res.getOrderProduceQuantity())
                .allOrderCount(res.getAllOrderCount())
                .investedOrderCount(res.getInvestedOrderCount())
                .finishOrderCount(res.getFinishOrderCount())
                .delayOrderCount(res.getDelayOrderCount())
                .qualifiedRate(res.getQualifiedRate())
                .finishRate(res.getFinishRate())
                .unqualifiedRecordQuantity(res.getUnqualifiedRecordQuantity())
                .unqualifiedRecordItemQuantity(res.getUnqualifiedRecordItemQuantity())
                .build())
                .collect(Collectors.toList());
        return exportList;
    }
}
