package com.yelink.dfs.filter.search.processor.impl.record;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.filter.search.processor.impl.order.ProductBasicUnitCommonProcessor;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.orm.search.processor.SpecialFieldProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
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
public class CodeReportProductBasicUnitProcessor extends ProductBasicUnitCommonProcessor implements SpecialFieldProcessor {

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
                        || QueryConstants.ModelNames.CODE_REPORT.equals(modelName)
                );
    }

    @Override
    public ProcessResult process(QueryDTO.QueryCriteriaDTO criteria, List<QueryDTO.QueryCriteriaDTO> allFilters) {
        return process(criteria, allFilters, "lineId");
    }

    @Override
    public List<String> queryRelationNumbers(String workCenterType, List<Integer> unitIds) {
        if (WorkCenterTypeEnum.LINE.getCode().equals(workCenterType)) {
            return unitIds.stream().map(String::valueOf).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }
}
