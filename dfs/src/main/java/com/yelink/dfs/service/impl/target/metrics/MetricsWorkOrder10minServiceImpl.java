package com.yelink.dfs.service.impl.target.metrics;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.order.WorkOrder10minSumEntity;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrder10minEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsWorkOrder10minDeltaDTO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsWorkOrder10minExportDTO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsWorkOrder10minSelectDTO;
import com.yelink.dfs.mapper.target.metrics.MetricsWorkOrder10minMapper;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrder10minService;
import lombok.AllArgsConstructor;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author shiqidi
 */
@Service
@AllArgsConstructor
public class MetricsWorkOrder10minServiceImpl extends ServiceImpl<MetricsWorkOrder10minMapper, MetricsWorkOrder10minEntity> implements MetricsWorkOrder10minService {


    @Override
    public Page<MetricsWorkOrder10minEntity> pageList(MetricsWorkOrder10minSelectDTO selectDTO) {
        return this.lambdaQuery()
                .like(StringUtils.isNotBlank(selectDTO.getWorkOrderNumber()), MetricsWorkOrder10minEntity::getWorkOrderNumber, selectDTO.getWorkOrderNumber())
                .between(Objects.nonNull(selectDTO.getRecordTimeStartTime()) && Objects.nonNull(selectDTO.getRecordTimeEndTime()),
                        MetricsWorkOrder10minEntity::getRecordTime, selectDTO.getRecordTimeStartTime(), selectDTO.getRecordTimeEndTime())
                .page(new Page<>(selectDTO.getCurrent(), selectDTO.getSize()));
    }

    @Override
    public List<MetricsWorkOrder10minExportDTO> convertToExportDTO(List<MetricsWorkOrder10minEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return new ArrayList<>();
        }
        List<MetricsWorkOrder10minExportDTO> exportList = records.stream().map(res -> MetricsWorkOrder10minExportDTO.builder()
                .workOrderNumber(res.getWorkOrderNumber())
                .produceQuantity(res.getProduceQuantity())
                .unqualifiedQuantity(res.getUnqualifiedQuantity())
                .inputQuantity(res.getInputQuantity())
//                .unqualifiedRecordQuantity(res.getUnqualifiedRecordQuantity())
                .unqualifiedRecordItemQuantity(res.getUnqualifiedRecordItemQuantity())
                .directAccessQuantity(res.getDirectAccessQuantity())
                .recordTime(res.getRecordTime())
                .build())
                .collect(Collectors.toList());
        return exportList;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void updateDelta(MetricsWorkOrder10minDeltaDTO dto) {
        baseMapper.updateDelta(dto);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsWorkOrder10minEntity> results, Date recordeTime) {
        // 处理已有数据
        List<MetricsWorkOrder10minEntity> exitRecord = list(Wrappers.lambdaQuery(MetricsWorkOrder10minEntity.class)
                .in(MetricsWorkOrder10minEntity::getWorkOrderNumber, results.stream().map(MetricsWorkOrder10minEntity::getWorkOrderNumber).collect(Collectors.toList()))
                .eq(MetricsWorkOrder10minEntity::getRecordTime, recordeTime)
        );
        Map<String, Integer> numberIdMap = exitRecord.stream().collect(Collectors.toMap(
                e -> e.getWorkOrderNumber() + "_" + e.getRecordTime().toString(),
                MetricsWorkOrder10minEntity::getId,
                (v1, v2) -> v2)
        );
        for(MetricsWorkOrder10minEntity e: results) {
            String flag = e.getWorkOrderNumber() + "_" + e.getRecordTime().toString();
            if(numberIdMap.containsKey(flag)) {
                e.setId(numberIdMap.get(flag));
            }
        }
        saveOrUpdateBatch(results);
    }
}
