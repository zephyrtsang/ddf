package com.yelink.dfs.service.impl.target.metrics;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.defect.DateRangeConstant;
import com.yelink.dfs.entity.statement.dto.WorkOrderTotalStatisticsSelectDTO;
import com.yelink.dfs.entity.statement.vo.WorkOrderTotalStatisticsByCenterMaterialVO;
import com.yelink.dfs.entity.statement.vo.WorkOrderTotalStatisticsByMaterialVO;
import com.yelink.dfs.entity.statement.vo.WorkOrderTotalStatisticsByUnitMaterialVO;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderDailyEntity;
import com.yelink.dfs.mapper.target.metrics.MetricsWorkOrderDailyMapper;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrderDailyService;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author shiqidi
 */
@Service
@AllArgsConstructor
public class MetricsWorkOrderDailyServiceImpl extends ServiceImpl<MetricsWorkOrderDailyMapper, MetricsWorkOrderDailyEntity> implements MetricsWorkOrderDailyService {

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsWorkOrderDailyEntity> results, Date recordDate) {
        // 处理已有数据
        List<MetricsWorkOrderDailyEntity> exitRecord = list(Wrappers.lambdaQuery(MetricsWorkOrderDailyEntity.class)
                .in(MetricsWorkOrderDailyEntity::getWorkOrderNumber, results.stream().map(MetricsWorkOrderDailyEntity::getWorkOrderNumber).collect(Collectors.toList()))
                .eq(MetricsWorkOrderDailyEntity::getRecordDate, recordDate)
        );
        Map<String, Integer> numberIdMap = exitRecord.stream().collect(Collectors.toMap(
                e -> e.getWorkOrderNumber() + "_" + e.getRecordDate().toString(),
                MetricsWorkOrderDailyEntity::getId,
                (v1, v2) -> v2)
        );
        for(MetricsWorkOrderDailyEntity e: results) {
            String flag = e.getWorkOrderNumber() + "_" + e.getRecordDate().toString();
            if(numberIdMap.containsKey(flag)) {
                e.setId(numberIdMap.get(flag));
            }
        }
        saveOrUpdateBatch(results);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void removeTransactional(String workOrderNumber) {
        this.lambdaUpdate().eq(MetricsWorkOrderDailyEntity::getWorkOrderNumber, workOrderNumber).remove();
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void batchSaveTransactional(List<MetricsWorkOrderDailyEntity> metricsWorkOrderDailyEntities) {
        this.saveBatch(metricsWorkOrderDailyEntities);
    }



    @Override
    public Page<WorkOrderTotalStatisticsByUnitMaterialVO> listGroupUnitMaterial(WorkOrderTotalStatisticsSelectDTO params) {
        Page<WorkOrderTotalStatisticsByUnitMaterialVO> page = new Page<>();
        page.setCurrent(params.getCurrent());
        page.setSize(params.getSize());
        convertDateStartAndEnd(params);
        Page<WorkOrderTotalStatisticsByUnitMaterialVO> result = this.baseMapper.listGroupUnitMaterial(page, params);
        return result;
    }

    @Override
    public Page<WorkOrderTotalStatisticsByMaterialVO> listGroupMaterial(WorkOrderTotalStatisticsSelectDTO params) {
        Page<WorkOrderTotalStatisticsByMaterialVO> page = new Page<>();
        page.setCurrent(params.getCurrent());
        page.setSize(params.getSize());
        convertDateStartAndEnd(params);
        Page<WorkOrderTotalStatisticsByMaterialVO> result = this.baseMapper.listGroupMaterial(page, params);
        return result;
    }

    @Override
    public Page<WorkOrderTotalStatisticsByCenterMaterialVO> listGroupCenterMaterial(WorkOrderTotalStatisticsSelectDTO params) {
        Page<WorkOrderTotalStatisticsByCenterMaterialVO> page = new Page<>();
        page.setCurrent(params.getCurrent());
        page.setSize(params.getSize());
        convertDateStartAndEnd(params);
        Page<WorkOrderTotalStatisticsByCenterMaterialVO> result = this.baseMapper.listGroupCenterMaterial(page, params);
        return result;
    }

    private void convertDateStartAndEnd(WorkOrderTotalStatisticsSelectDTO selectDTO) {
        String dateRange = selectDTO.getDateRange();
        if (StringUtils.isNotBlank(dateRange)) {
            String start = null, end = null;
            if (DateRangeConstant.TODAY.equals(dateRange)) {
                start = LocalDateTime.of(LocalDate.now(), LocalTime.MIN).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
                end = LocalDateTime.of(LocalDate.now(), LocalTime.MAX).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
            }
            if (DateRangeConstant.YESTERDAY.equals(dateRange)) {
                start = LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.MIN).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
                end = LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.MAX).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
            }
            if (DateRangeConstant.LAST_SEVEN_DAYS.equals(dateRange)) {
                start = LocalDateTime.of(LocalDate.now().minusDays(7), LocalTime.MIN).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
                end = LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.MAX).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
            }
            if (DateRangeConstant.LAST_THIRTY_DAYS.equals(dateRange)) {
                start = LocalDateTime.of(LocalDate.now().minusDays(30), LocalTime.MIN).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
                end = LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.MAX).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
            }
            selectDTO.setRecordDateStart(start);
            selectDTO.setRecordDateEnd(end);
        }
    }
}
