package com.yelink.dfs.filter.search.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.entity.defect.dto.DefectRecordDetailExcelDTO;
import com.yelink.dfs.entity.defect.dto.DefectRecordSumExcelDTO;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfscommon.vo.dfs.RecordWorkOrderUnqualifiedSimpleVO;
import com.yelink.dfscommon.vo.dfs.RecordWorkOrderUnqualifiedSumV2VO;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.domain.WebPageResult;
import com.yelink.filter.orm.search.AbstractModelWebSearchHandler;
import com.yelink.filter.service.CommonQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 工序检验记录
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class RecordWorkOrderUnqualifiedSearchHandler extends AbstractModelWebSearchHandler<RecordWorkOrderUnqualifiedEntity, RecordWorkOrderUnqualifiedSimpleVO> {

    private final RecordWorkOrderUnqualifiedService recordWorkOrderUnqualifiedService;
    private final CommonQueryService commonQueryService;
    private final RecordWorkOrderUnqualifiedSumSearchHandler recordWorkOrderUnqualifiedSumSearchHandler;

    @Override
    public String getModelName() {
        return QueryConstants.ModelNames.DEFECT_RECORD_DETAIL;
    }

    @Override
    public WebPageResult<RecordWorkOrderUnqualifiedSimpleVO> doWebSearchRead(QueryDTO<?> queryDTO) {
        List<String> queryAddition = queryDTO.getQueryAddition();
        queryAddition = CollectionUtils.isEmpty(queryAddition) ? new ArrayList<>() : queryAddition;
        Page<RecordWorkOrderUnqualifiedEntity> page = commonQueryService.queryByConditions(getModelName(), queryDTO,
                RecordWorkOrderUnqualifiedEntity.class);
        recordWorkOrderUnqualifiedService.setAdditionInfo(page.getRecords(), queryAddition);
        return JacksonUtil.convertMyPage(page, RecordWorkOrderUnqualifiedSimpleVO.class);
    }

    public List<DefectRecordDetailExcelDTO> convertToExportDTO(List<RecordWorkOrderUnqualifiedSimpleVO> records) {
        List<DefectRecordDetailExcelDTO> exportDTOS = new ArrayList<>();
        if (CollectionUtils.isEmpty(records)) {
            return exportDTOS;
        }

        for (RecordWorkOrderUnqualifiedSimpleVO record : records) {
            DefectRecordDetailExcelDTO excelDTO = JacksonUtil.convertObject(record, DefectRecordDetailExcelDTO.class);
            exportDTOS.add(excelDTO);
            RecordWorkOrderUnqualifiedSumV2VO sumEntity = record.getSumEntity();
            if (sumEntity == null) {
                continue;
            }
            DefectRecordSumExcelDTO sumExcelDTO = recordWorkOrderUnqualifiedSumSearchHandler.convertToExportDTO(sumEntity);
            BeanUtils.copyProperties(sumExcelDTO, excelDTO);
        }
        return exportDTOS;
    }

}
