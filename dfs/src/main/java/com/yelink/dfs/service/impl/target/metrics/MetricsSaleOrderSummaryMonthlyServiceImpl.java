package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsSaleOrderSummaryMonthlyEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsSaleOrderSummaryMonthlyExportDTO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsSaleOrderSummaryMonthlySelectDTO;
import com.yelink.dfs.mapper.target.metrics.MetricsSaleOrderSummaryMonthlyMapper;
import com.yelink.dfs.service.target.metrics.MetricsSaleOrderSummaryMonthlyService;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author shiqidi
 */
@Service
@AllArgsConstructor
public class MetricsSaleOrderSummaryMonthlyServiceImpl extends ServiceImpl<MetricsSaleOrderSummaryMonthlyMapper, MetricsSaleOrderSummaryMonthlyEntity> implements MetricsSaleOrderSummaryMonthlyService {


    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsSaleOrderSummaryMonthlyEntity> results) {
        if (CollectionUtils.isEmpty(results)){
            return;
        }
        Map<String, MetricsSaleOrderSummaryMonthlyEntity> usernameResultMap = results.stream().collect(Collectors.toMap(MetricsSaleOrderSummaryMonthlyEntity::getUniCode, Function.identity()));
        List<MetricsSaleOrderSummaryMonthlyEntity> oldResults = lambdaQuery()
                .in(MetricsSaleOrderSummaryMonthlyEntity::getUniCode, usernameResultMap.keySet())
                .list();
        if (CollUtil.isNotEmpty(oldResults)) {
            for (MetricsSaleOrderSummaryMonthlyEntity oldResult : oldResults) {
                MetricsSaleOrderSummaryMonthlyEntity newResult = usernameResultMap.get(oldResult.getUniCode());
                if (newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            }
        }
        saveOrUpdateBatch(results);
    }

    @Override
    public Page<MetricsSaleOrderSummaryMonthlyEntity> pageList(MetricsSaleOrderSummaryMonthlySelectDTO selectDTO) {
        Page<MetricsSaleOrderSummaryMonthlyEntity> page = this.lambdaQuery()
                .between(Objects.nonNull(selectDTO.getRecordMonthStartTime()) && Objects.nonNull(selectDTO.getRecordMonthEndTime()),
                        MetricsSaleOrderSummaryMonthlyEntity::getRecordMonth, selectDTO.getRecordMonthStartTime(), selectDTO.getRecordMonthEndTime())
                .page(new Page<>(selectDTO.getCurrent(), selectDTO.getSize()));
        return page;
    }

    @Override
    public List<MetricsSaleOrderSummaryMonthlyExportDTO> convertToExportDTO(List<MetricsSaleOrderSummaryMonthlyEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return new ArrayList<>();
        }
        List<MetricsSaleOrderSummaryMonthlyExportDTO> exportList = records.stream().map(res -> MetricsSaleOrderSummaryMonthlyExportDTO.builder()
                .recordMonth(DateUtil.format(res.getRecordMonth(), DateUtil.MONTH_FORMAT))
                .allOrderCount(res.getAllOrderCount())
                .deliveredOrderCount(res.getDeliveredOrderCount())
                .deliveredTimelyOrderCount(res.getDeliveredTimelyOrderCount())
                .deliveredDelayOrderCount(res.getDeliveredDelayOrderCount())
                .noDeliveredDelayOrderCount(res.getNoDeliveredDelayOrderCount())
                .allOrderMaterialQuantity(res.getAllOrderMaterialQuantity())
                .deliveredOrderMaterialQuantity(res.getDeliveredOrderMaterialQuantity())
                .deliveredTimelyOrderMaterialQuantity(res.getDeliveredTimelyOrderMaterialQuantity())
                .noDeliveredOrderMaterialQuantity(res.getNoDeliveredOrderMaterialQuantity())
                .noDeliveredDelayOrderMaterialQuantity(res.getNoDeliveredDelayOrderMaterialQuantity())
                .deliveredOrderRate(res.getDeliveredOrderRate())
                .deliveredTimelyOrderRate(res.getDeliveredTimelyOrderRate())
                .finishOrderMaterialRate(res.getFinishOrderMaterialRate())
                .deliveredTimelyOrderMaterialRate(res.getDeliveredTimelyOrderMaterialRate())
                .deliveredTimelyRate(res.getDeliveredTimelyRate())
                .build())
                .collect(Collectors.toList());
        return exportList;
    }

}
