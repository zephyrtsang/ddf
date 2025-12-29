package com.yelink.dfs.service.impl.target.metrics;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsProductOrderSummaryMonthlyEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsProductOrderSummaryMonthlyExportDTO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsProductOrderSummaryMonthlySelectDTO;
import com.yelink.dfs.mapper.target.metrics.MetricsProductOrderSummaryMonthlyMapper;
import com.yelink.dfs.service.target.metrics.MetricsProductOrderSummaryMonthlyService;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author shiqidi
 */
@Service
@AllArgsConstructor
public class MetricsProductOrderSummaryMonthlyServiceImpl extends ServiceImpl<MetricsProductOrderSummaryMonthlyMapper, MetricsProductOrderSummaryMonthlyEntity> implements MetricsProductOrderSummaryMonthlyService {

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateByMonth(MetricsProductOrderSummaryMonthlyEntity result) {
        MetricsProductOrderSummaryMonthlyEntity oldRecord = this.lambdaQuery()
                .eq(MetricsProductOrderSummaryMonthlyEntity::getRecordMonth, result.getRecordMonth())
                .one();
        if(oldRecord != null) {
            result.setId(oldRecord.getId());
        }
        saveOrUpdate(result);
    }

    @Override
    public Page<MetricsProductOrderSummaryMonthlyEntity> pageList(MetricsProductOrderSummaryMonthlySelectDTO selectDTO) {
        Page<MetricsProductOrderSummaryMonthlyEntity> page = this.lambdaQuery()
                .between(Objects.nonNull(selectDTO.getRecordMonthStartTime()) && Objects.nonNull(selectDTO.getRecordMonthEndTime()),
                        MetricsProductOrderSummaryMonthlyEntity::getRecordMonth, selectDTO.getRecordMonthStartTime(), selectDTO.getRecordMonthEndTime())
                .page(new Page<>(selectDTO.getCurrent(), selectDTO.getSize()));
        return page;
    }

    @Override
    public List<MetricsProductOrderSummaryMonthlyExportDTO> convertToExportDTO(List<MetricsProductOrderSummaryMonthlyEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return new ArrayList<>();
        }
        List<MetricsProductOrderSummaryMonthlyExportDTO> exportList = records.stream().map(res -> MetricsProductOrderSummaryMonthlyExportDTO.builder()
                .recordMonth(DateUtil.format(res.getRecordMonth(), DateUtil.MONTH_FORMAT))
                .newCount(res.getNewCount())
                .finishCount(res.getFinishCount())
                .finishDelayCount(res.getFinishDelayCount())
                .noFinishDelayCount(res.getNoFinishDelayCount())
                .build())
                .collect(Collectors.toList());
        return exportList;
    }

}
