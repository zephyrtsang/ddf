package com.yelink.dfs.service.impl.target.metrics;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.defect.DefectTypeDictEnum;
import com.yelink.dfs.entity.defect.dto.TypeEnumDTO;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.target.metrics.MetricsQualityLineMaterialDefectDailyEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsQualityLineMaterialDefectDailyExportDTO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsQualityLineMaterialDefectDailySelectDTO;
import com.yelink.dfs.service.defect.BaseTypeService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.target.metrics.MetricsQualityLineMaterialDefectDailyService;
import com.yelink.dfscommon.constant.Constants;
import lombok.AllArgsConstructor;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author sunwu
 * @Date 2023/8/17 16:35
 */
@Service
@AllArgsConstructor
public class MetricsQualityLineMaterialDefectDailyExtendService {
    private final MetricsQualityLineMaterialDefectDailyService metricsQualityLineMaterialDefectDailyService;
    private final ProductionLineService productionLineService;
    private final MaterialService materialService;
    private final BaseTypeService baseTypeService;

    /**
     * 分页查询
     *
     * @param selectDTO
     * @return
     */
    public Page<MetricsQualityLineMaterialDefectDailyEntity> pageList(MetricsQualityLineMaterialDefectDailySelectDTO selectDTO) {
        List<Integer> lineIds = null;
        if (StringUtils.isNotBlank(selectDTO.getLineCodes())) {
            lineIds = productionLineService.lambdaQuery()
                    .select(ProductionLineEntity::getProductionLineId)
                    .in(ProductionLineEntity::getProductionLineCode, Arrays.stream(selectDTO.getLineCodes().split(Constants.SEP)).collect(Collectors.toList()))
                    .list().stream().map(ProductionLineEntity::getProductionLineId).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(lineIds)) {
                return new Page<>();
            }
        }
        Page<MetricsQualityLineMaterialDefectDailyEntity> page = metricsQualityLineMaterialDefectDailyService.lambdaQuery()
                .like(StringUtils.isNotBlank(selectDTO.getLineName()), MetricsQualityLineMaterialDefectDailyEntity::getLineName, selectDTO.getLineName())
                .like(StringUtils.isNotBlank(selectDTO.getDefectName()), MetricsQualityLineMaterialDefectDailyEntity::getDefectName, selectDTO.getDefectName())
                .in(CollectionUtils.isNotEmpty(lineIds), MetricsQualityLineMaterialDefectDailyEntity::getLineId, lineIds)
                .in(StringUtils.isNotBlank(selectDTO.getDefectTypeCodes()), MetricsQualityLineMaterialDefectDailyEntity::getDefectTypeCode, StringUtils.isNotBlank(selectDTO.getDefectTypeCodes()) ? Arrays.stream(selectDTO.getDefectTypeCodes().split(Constants.SEP)).collect(Collectors.toList()) : null)
                .between(Objects.nonNull(selectDTO.getRecordDateStartTime()) && Objects.nonNull(selectDTO.getRecordDateEndTime()),
                        MetricsQualityLineMaterialDefectDailyEntity::getRecordDate, selectDTO.getRecordDateStartTime(), selectDTO.getRecordDateEndTime())
                .page(new Page<>(selectDTO.getCurrent(), selectDTO.getSize()));
        return page;
    }

    /**
     * convertToExportDTO
     *
     * @param records
     * @return
     */
    public List<MetricsQualityLineMaterialDefectDailyExportDTO> convertToExportDTO(List<MetricsQualityLineMaterialDefectDailyEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return new ArrayList<>();
        }
        // 封装成DTO
        Set<Integer> lineIds = records.stream().map(MetricsQualityLineMaterialDefectDailyEntity::getLineId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Integer, String> lineIdCodeMap = CollectionUtils.isEmpty(lineIds) ? new HashMap<>(2) : productionLineService.listByIds(lineIds).stream().collect(Collectors.toMap(ProductionLineEntity::getProductionLineId, ProductionLineEntity::getProductionLineCode));

        Set<String> codes = records.stream().map(MetricsQualityLineMaterialDefectDailyEntity::getMaterialCode).collect(Collectors.toSet());
        Map<String, String> codeNameMap = materialService.lambdaQuery()
                .select(MaterialEntity::getCode, MaterialEntity::getName)
                .in(MaterialEntity::getCode, codes)
                .list().stream().collect(Collectors.toMap(MaterialEntity::getCode, MaterialEntity::getName));
        // 查询所有不良类型
        Map<String, String> defectTypeNameMap = baseTypeService.getTypeList(DefectTypeDictEnum.DEFECT_TYPE.getCode(), null)
                .stream().collect(Collectors.toMap(TypeEnumDTO::getCode, TypeEnumDTO::getName));

        List<MetricsQualityLineMaterialDefectDailyExportDTO> exportList = records.stream().map(res -> MetricsQualityLineMaterialDefectDailyExportDTO.builder()
                .lineId(res.getLineId())
                .lineCode(lineIdCodeMap.get(res.getLineId()))
                .lineName(res.getLineName())
                .materialCode(res.getMaterialCode())
                .materialName(codeNameMap.get(res.getMaterialCode()))
                .defectTypeCode(res.getDefectTypeCode())
                .defectTypeName(defectTypeNameMap.get(res.getDefectTypeCode()))
                .defectId(res.getDefectId())
                .defectName(res.getDefectName())
                .unqualifiedQuantity(res.getUnqualifiedQuantity())
                .recordDate(res.getRecordDate())
                .time(res.getTime())
                .build())
                .collect(Collectors.toList());
        return exportList;
    }
}
