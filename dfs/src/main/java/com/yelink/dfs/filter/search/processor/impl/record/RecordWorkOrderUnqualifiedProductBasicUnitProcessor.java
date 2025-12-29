package com.yelink.dfs.filter.search.processor.impl.record;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedSumEntity;
import com.yelink.dfs.filter.search.processor.impl.order.ProductBasicUnitCommonProcessor;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedSumService;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.orm.search.processor.SpecialFieldProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 生产基本单元字段处理器
 * 处理用户传值格式："workCenterType" + "_" + "productionBasicUnitId"
 * 即工作中心类型 + 生产基本单元id
 *
 * @author cwp
 * @date 2025/8/20
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class RecordWorkOrderUnqualifiedProductBasicUnitProcessor extends ProductBasicUnitCommonProcessor implements SpecialFieldProcessor {

    private final RecordWorkOrderUnqualifiedSumService recordWorkOrderUnqualifiedSumService;

    private static final String FIELD_NAME = "productionBasicUnitName";

    @Override
    public boolean supports(String fieldName) {
        return FIELD_NAME.equals(fieldName);
    }

    @Override
    public boolean supports(String modelName, String fieldName) {
        // 支持工单模型的生产基本单元字段
        return fieldName.contains(FIELD_NAME) &&
                (modelName == null
                        || QueryConstants.ModelNames.DEFECT_RECORD_SUM.equals(modelName)
                        || QueryConstants.ModelNames.DEFECT_RECORD_DETAIL.equals(modelName)
                );
    }

    @Override
    public ProcessResult process(QueryDTO.QueryCriteriaDTO criteria, List<QueryDTO.QueryCriteriaDTO> allFilters) {
        return process(criteria, allFilters, "serialNumber");
    }

    @Override
    public List<String> queryRelationNumbers(String workCenterType, List<Integer> unitIds) {
        return recordWorkOrderUnqualifiedSumService.lambdaQuery()
                .eq(RecordWorkOrderUnqualifiedSumEntity::getWorkCenterType, workCenterType)
                .in(RecordWorkOrderUnqualifiedSumEntity::getProductionBasicUnitId, unitIds)
                .list()
                .stream()
                .map(RecordWorkOrderUnqualifiedSumEntity::getSerialNumber)
                .distinct()
                .collect(Collectors.toList());
    }
}
