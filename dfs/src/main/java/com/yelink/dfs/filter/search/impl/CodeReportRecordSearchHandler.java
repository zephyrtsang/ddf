package com.yelink.dfs.filter.search.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.entity.code.CodeReportEntity;
import com.yelink.dfs.entity.reporter.dto.CodeReportExcelDTO;
import com.yelink.dfs.open.v2.order.vo.CodeReportVO;
import com.yelink.dfs.service.code.CodeReportService;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.vo.dfs.MaterialFieldVO;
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
 * 报工记录
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class CodeReportRecordSearchHandler extends AbstractModelWebSearchHandler<CodeReportEntity, CodeReportVO> {

    private final CodeReportService codeReportService;
    private final CommonQueryService commonQueryService;

    @Override
    public String getModelName() {
        return QueryConstants.ModelNames.CODE_REPORT;
    }

    @Override
    public WebPageResult<CodeReportVO> doWebSearchRead(QueryDTO<?> queryDTO) {
        List<String> queryAddition = queryDTO.getQueryAddition();
        queryAddition = CollectionUtils.isEmpty(queryAddition) ? new ArrayList<>() : queryAddition;
        Page<CodeReportEntity> page = commonQueryService.queryByConditions(getModelName(), queryDTO,
                CodeReportEntity.class);
        List<CodeReportEntity> records = page.getRecords();
        codeReportService.setAdditionInfo(records, queryAddition);
        return JacksonUtil.convertMyPage(page, CodeReportVO.class);
    }

    public List<CodeReportExcelDTO> convertToExportDTO(List<CodeReportVO> records) {
        List<CodeReportExcelDTO> exportDTOS = new ArrayList<>();
        if (CollectionUtils.isEmpty(records)) {
            return exportDTOS;
        }

        for (CodeReportVO vo : records) {
            CodeReportExcelDTO excelDTO = JacksonUtil.convertObject(vo, CodeReportExcelDTO.class);
            exportDTOS.add(excelDTO);
            excelDTO.setIsReport(vo.getIsReport() ? "是" : "否");
            excelDTO.setIsUnqualified(vo.getIsUnqualified() ? "是" : "否");
            excelDTO.setIsInput(vo.getIsInput() ? "是" : "否");
            CodeReportVO.WorkOrderVO workOrderEntity = vo.getWorkOrderEntity();
            if (workOrderEntity != null) {
                excelDTO.setWorkOrderNumber(workOrderEntity.getWorkOrderNumber());
                excelDTO.setWorkCenterName(workOrderEntity.getWorkCenterName());
                excelDTO.setWorkCenterTypeName(workOrderEntity.getWorkCenterTypeName());
                excelDTO.setStateName(workOrderEntity.getStateName());
                excelDTO.setPlanQuantity(workOrderEntity.getPlanQuantity());
                excelDTO.setFinishCount(workOrderEntity.getFinishCount());
                excelDTO.setUnqualified(workOrderEntity.getUnqualified());
                excelDTO.setInputTotal(workOrderEntity.getInputTotal());
                excelDTO.setCoefficient(workOrderEntity.getCoefficient());
                excelDTO.setProductOrderNumber(workOrderEntity.getProductOrderNumber());
                excelDTO.setSaleOrderNumber(workOrderEntity.getSaleOrderNumber());
                excelDTO.setMaterialCode(workOrderEntity.getMaterialCode());
                MaterialFieldVO materialFields = workOrderEntity.getMaterialFields();
                if (materialFields != null) {
                    excelDTO.setMaterialName(materialFields.getName());
                }
            }
        }
        return exportDTOS;
    }

}
