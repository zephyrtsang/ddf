package com.yelink.dfs.service.impl.target.metrics;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.target.metrics.MetricsSaleOrderMaterialEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsSaleOrderMaterialExportDTO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsSaleOrderMaterialSelectDTO;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.target.metrics.MetricsSaleOrderMaterialService;
import lombok.AllArgsConstructor;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author sunwu
 * @Date 2023/8/17 16:46
 */
@Service
@AllArgsConstructor
public class MetricsSaleOrderMaterialExtendService {
    private final MetricsSaleOrderMaterialService metricsSaleOrderMaterialService;
    private final MaterialService materialService;

    /**
     * 分页查询
     *
     * @param selectDTO
     * @return
     */
    public Page<MetricsSaleOrderMaterialEntity> pageList(MetricsSaleOrderMaterialSelectDTO selectDTO) {
        List<String> materialCodes = null;
        if (StringUtils.isNotBlank(selectDTO.getMaterialName())) {
            materialCodes = materialService.lambdaQuery()
                    .select(MaterialEntity::getCode)
                    .like(MaterialEntity::getName, selectDTO.getMaterialName())
                    .list().stream().map(MaterialEntity::getCode).collect(Collectors.toList());
        }
        Page<MetricsSaleOrderMaterialEntity> page = metricsSaleOrderMaterialService.lambdaQuery()
                .like(StringUtils.isNotBlank(selectDTO.getMaterialCode()), MetricsSaleOrderMaterialEntity::getMaterialCode, selectDTO.getMaterialCode())
                .like(StringUtils.isNotBlank(selectDTO.getSaleOrderNumber()), MetricsSaleOrderMaterialEntity::getSaleOrderNumber, selectDTO.getSaleOrderNumber())
                .in(CollectionUtils.isNotEmpty(materialCodes), MetricsSaleOrderMaterialEntity::getMaterialCode, materialCodes)
                .page(new Page<>(selectDTO.getCurrent(), selectDTO.getSize()));
        return page;
    }

    /**
     * convertToExportDTO
     *
     * @param records
     * @return
     */
    public List<MetricsSaleOrderMaterialExportDTO> convertToExportDTO(List<MetricsSaleOrderMaterialEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return new ArrayList<>();
        }
        Set<String> codes = records.stream().map(MetricsSaleOrderMaterialEntity::getMaterialCode).collect(Collectors.toSet());
        Map<String, String> codeNameMap = materialService.getMaterialCodeNameMap(new ArrayList<>(codes));

        List<MetricsSaleOrderMaterialExportDTO> exportList = records.stream().map(res -> MetricsSaleOrderMaterialExportDTO.builder()
                .saleOrderNumber(res.getSaleOrderNumber())
                .saleOrderMaterialId(res.getSaleOrderMaterialId())
                .materialCode(res.getMaterialCode())
                .materialName(codeNameMap.get(res.getMaterialCode()))
                .salesQuantity(res.getSalesQuantity())
                .planQuantity(res.getPlanQuantity())
                .produceQuantity(res.getProduceQuantity())
                .unqualifiedQuantity(res.getUnqualifiedQuantity())
                .appliedShipmentQuantity(res.getAppliedShipmentQuantity())
                .appliedQuantity(res.getAppliedQuantity())
                .delayQuantity(res.getDelayQuantity())
                .outStockQuantity(res.getOutStockQuantity())
                .qualifiedRate(res.getQualifiedRate())
                .finishRate(res.getFinishRate())
                .unqualifiedRecordQuantity(res.getUnqualifiedRecordQuantity())
                .unqualifiedRecordItemQuantity(res.getUnqualifiedRecordItemQuantity())
                .build())
                .collect(Collectors.toList());
        return exportList;
    }
}
