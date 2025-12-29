package com.yelink.dfs.service.impl.target.metrics;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.metrics.MetricsProcedureHourlyEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsProcedureHourlyExportDTO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsProcedureHourlySelectDTO;
import com.yelink.dfs.mapper.target.metrics.MetricsProcedureHourlyMapper;
import com.yelink.dfs.service.target.metrics.MetricsProcedureHourlyService;
import lombok.AllArgsConstructor;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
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
public class MetricsProcedureHourlyServiceImpl extends ServiceImpl<MetricsProcedureHourlyMapper, MetricsProcedureHourlyEntity> implements MetricsProcedureHourlyService {


    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOrUpdateBatchByUnique(List<MetricsProcedureHourlyEntity> results, Date recordTime) {
        Map<Integer, MetricsProcedureHourlyEntity> resultMap = results.stream().collect(Collectors.toMap(MetricsProcedureHourlyEntity::getProcedureId, Function.identity()));
        List<MetricsProcedureHourlyEntity> oldResults = lambdaQuery()
                .in(MetricsProcedureHourlyEntity::getProcedureId, resultMap.keySet())
                .eq(MetricsProcedureHourlyEntity::getRecordTime, recordTime)
                .list();
        if(CollUtil.isNotEmpty(oldResults)) {
            for(MetricsProcedureHourlyEntity oldResult: oldResults) {
                MetricsProcedureHourlyEntity newResult = resultMap.get(oldResult.getProcedureId());
                if(newResult != null) {
                    newResult.setId(oldResult.getId());
                }
            }
        }
        saveOrUpdateBatch(results);
    }


    /**
     * 分页查询
     */
    @Override
    public Page<MetricsProcedureHourlyEntity> pageList(MetricsProcedureHourlySelectDTO selectDTO) {
        Page<MetricsProcedureHourlyEntity> page = this.lambdaQuery()
                .like(StringUtils.isNotBlank(selectDTO.getProcedureName()), MetricsProcedureHourlyEntity::getProcedureName, selectDTO.getProcedureName())
                .between(Objects.nonNull(selectDTO.getRecordTimeStartTime()) && Objects.nonNull(selectDTO.getRecordTimeEndTime()),
                        MetricsProcedureHourlyEntity::getRecordTime, selectDTO.getRecordTimeStartTime(), selectDTO.getRecordTimeEndTime())
                .page(new Page<>(selectDTO.getCurrent(), selectDTO.getSize()));
        return page;
    }

    /**
     * convertToExportDTO
     */
    @Override
    public List<MetricsProcedureHourlyExportDTO> convertToExportDTO(List<MetricsProcedureHourlyEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return new ArrayList<>();
        }
        List<MetricsProcedureHourlyExportDTO> exportList = records.stream().map(res -> MetricsProcedureHourlyExportDTO.builder()
                .procedureName(res.getProcedureName())
                .recordTime(res.getRecordTime())
                .inputQuantity(res.getInputQuantity())
                .produceQuantity(res.getProduceQuantity())
                .unqualifiedQuantity(res.getUnqualifiedQuantity())
                .qualifiedRate(res.getQualifiedRate())
                .build())
                .collect(Collectors.toList());
        return exportList;
    }
}
