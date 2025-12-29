package com.yelink.dfs.filter.search.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.entity.defect.dto.DefectRecordSumExcelDTO;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedSumEntity;
import com.yelink.dfscommon.vo.dfs.RecordWorkOrderUnqualifiedSumV2VO;
import com.yelink.dfscommon.vo.dfs.MaterialFieldVO;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedSumService;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.domain.WebPageResult;
import com.yelink.filter.orm.search.AbstractModelWebSearchHandler;
import com.yelink.filter.service.CommonQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 工序检验记录
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class RecordWorkOrderUnqualifiedSumSearchHandler extends AbstractModelWebSearchHandler<RecordWorkOrderUnqualifiedSumEntity, RecordWorkOrderUnqualifiedSumV2VO> {

    private final RecordWorkOrderUnqualifiedSumService recordWorkOrderUnqualifiedSumService;
    private final CommonQueryService commonQueryService;

    @Override
    public String getModelName() {
        return QueryConstants.ModelNames.DEFECT_RECORD_SUM;
    }

    @Override
    public WebPageResult<RecordWorkOrderUnqualifiedSumV2VO> doWebSearchRead(QueryDTO<?> queryDTO) {
        List<String> queryAddition = queryDTO.getQueryAddition();
        queryAddition = CollectionUtils.isEmpty(queryAddition) ? new ArrayList<>() : queryAddition;
        Page<RecordWorkOrderUnqualifiedSumEntity> page = commonQueryService.queryByConditions(getModelName(), queryDTO,
                RecordWorkOrderUnqualifiedSumEntity.class);
        recordWorkOrderUnqualifiedSumService.setAdditionInfo(page.getRecords(), queryAddition);
        return JacksonUtil.convertMyPage(page, RecordWorkOrderUnqualifiedSumV2VO.class);
    }

    public List<DefectRecordSumExcelDTO> convertToExportDTO(List<RecordWorkOrderUnqualifiedSumV2VO> records) {
        List<DefectRecordSumExcelDTO> exportDTOS = new ArrayList<>();
        if (CollectionUtils.isEmpty(records)) {
            return exportDTOS;
        }

        for (RecordWorkOrderUnqualifiedSumV2VO record : records) {
            exportDTOS.add(convertToExportDTO(record));
        }
        return exportDTOS;
    }

    public DefectRecordSumExcelDTO convertToExportDTO(RecordWorkOrderUnqualifiedSumV2VO record) {
        DefectRecordSumExcelDTO excelDTO = JacksonUtil.convertObject(record, DefectRecordSumExcelDTO.class);
        RecordWorkOrderUnqualifiedSumV2VO.WorkOrderVO workOrderEntity = record.getWorkOrderEntity();
        // 从workOrderEntity中获取数据并赋值给excelDTO
        if (workOrderEntity != null) {
            excelDTO.setProductOrderNumber(workOrderEntity.getProductOrderNumber());
            excelDTO.setSaleOrderNumber(workOrderEntity.getSaleOrderNumber());
            excelDTO.setRelevanceResourceName(workOrderEntity.getRelevanceResourceName());
        }
        // 从materialFields字段取值
        MaterialFieldVO materialFields = record.getMaterialFields();
        if (materialFields != null) {
            excelDTO.setMaterialName(materialFields.getName());
            excelDTO.setMaterialStandard(materialFields.getStandard());
            excelDTO.setFactoryModel(materialFields.getFactoryModel());
        }
        return excelDTO;
    }

}
