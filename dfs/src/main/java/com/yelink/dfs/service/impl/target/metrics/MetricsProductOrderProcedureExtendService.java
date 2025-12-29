package com.yelink.dfs.service.impl.target.metrics;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.product.ProcedureEntity;
import com.yelink.dfs.entity.target.metrics.MetricsProductOrderProcedureEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsProductOrderProcedureExportDTO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsProductOrderProcedureSelectDTO;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.product.ProcedureService;
import com.yelink.dfs.service.target.metrics.MetricsProductOrderProcedureService;
import lombok.AllArgsConstructor;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author sunwu
 * @Date 2023/8/17 16:31
 */
@Service
@AllArgsConstructor
public class MetricsProductOrderProcedureExtendService {
    private final MetricsProductOrderProcedureService metricsProductOrderProcedureService;
    private final ProcedureService procedureService;
    private final ProductionLineService productionLineService;
    private final MaterialService materialService;

    /**
     * 分页查询
     *
     * @param selectDTO
     * @return
     */
    public Page<MetricsProductOrderProcedureEntity> pageList(MetricsProductOrderProcedureSelectDTO selectDTO) {
        List<Integer> procedureIds = null;
        if (StringUtils.isNotBlank(selectDTO.getProcedureCode())) {
            procedureIds = procedureService.lambdaQuery()
                    .like(ProcedureEntity::getProcedureCode, selectDTO.getProcedureCode())
                    .list().stream().map(ProcedureEntity::getProcedureId).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(procedureIds)) {
                return new Page<>();
            }
        }
        Page<MetricsProductOrderProcedureEntity> pageData = metricsProductOrderProcedureService.lambdaQuery()
                .like(StringUtils.isNotBlank(selectDTO.getProductOrderNumber()), MetricsProductOrderProcedureEntity::getProductOrderNumber, selectDTO.getProductOrderNumber())
                .like(StringUtils.isNotBlank(selectDTO.getProcedureName()), MetricsProductOrderProcedureEntity::getProcedureName, selectDTO.getProcedureName())
                .in(CollectionUtils.isNotEmpty(procedureIds), MetricsProductOrderProcedureEntity::getProcedureId, procedureIds)
                .between(Objects.nonNull(selectDTO.getStartTime()) && Objects.nonNull(selectDTO.getEndTime()),
                        MetricsProductOrderProcedureEntity::getTime, selectDTO.getStartTime(), selectDTO.getEndTime())
                .page(new Page<>(selectDTO.getCurrent(), selectDTO.getSize()));
        return pageData;
    }


    /**
     * convertToExportDTO
     *
     * @param records
     * @return
     */
    public List<MetricsProductOrderProcedureExportDTO> convertToExportDTO(List<MetricsProductOrderProcedureEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return new ArrayList<>();
        }
        // 封装成DTO
        Set<Integer> lineIds = records.stream().map(MetricsProductOrderProcedureEntity::getLineId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Integer, String> lineIdCodeMap = CollectionUtils.isEmpty(lineIds) ? new HashMap<>(2) : productionLineService.listByIds(lineIds).stream().collect(Collectors.toMap(ProductionLineEntity::getProductionLineId, ProductionLineEntity::getProductionLineCode));

        Set<Integer> procedureIds = records.stream().map(MetricsProductOrderProcedureEntity::getProcedureId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Integer, String> procedureIdCodeMap = CollectionUtils.isEmpty(procedureIds) ? new HashMap<>(2) : procedureService.listByIds(procedureIds).stream().collect(Collectors.toMap(ProcedureEntity::getProcedureId, ProcedureEntity::getProcedureCode));

        Set<String> codes = records.stream().map(MetricsProductOrderProcedureEntity::getMaterialCode).collect(Collectors.toSet());
        Map<String, String> codeNameMap = materialService.getMaterialCodeNameMap(new ArrayList<>(codes));

        List<MetricsProductOrderProcedureExportDTO> exportList = records.stream().map(res -> MetricsProductOrderProcedureExportDTO.builder()
                .productOrderNumber(res.getProductOrderNumber())
                .saleOrderNumber(res.getSaleOrderNumber())
                .lineId(res.getLineId())
                .lineCode(lineIdCodeMap.get(res.getLineId()))
                .lineName(res.getLineName())
                .procedureId(res.getProcedureId())
                .procedureCode(procedureIdCodeMap.get(res.getProcedureId()))
                .procedureName(res.getProcedureName())
                .materialCode(res.getMaterialCode())
                .materialName(codeNameMap.get(res.getMaterialCode()))
                .planQuantity(res.getPlanQuantity())
                .produceQuantity(res.getProduceQuantity())
                .unqualifiedQuantity(res.getUnqualifiedQuantity())
                .directAccessQuantity(res.getDirectAccessQuantity())
                .time(res.getTime())
                .build())
                .collect(Collectors.toList());
        return exportList;
    }

}
