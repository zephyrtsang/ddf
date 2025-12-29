package com.yelink.dfs.service.statement.impl;

import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.yelink.dfs.entity.reporter.dto.ReporterRecordExportReq;
import com.yelink.dfs.entity.statement.dto.ReporterRecordExcelDTO;
import com.yelink.dfs.filter.search.impl.ReportRecordSearchHandler;
import com.yelink.dfscommon.vo.dfs.MaterialFieldVO;
import com.yelink.dfs.open.v2.order.vo.ReportLineVO;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfscommon.constant.ExcelExportFormEnum;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.filter.domain.WebPageResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 生产报工记录导出
 *
 * @author sunwu
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class ReporterRecordExportV2Handler implements ExportHandler<ReporterRecordExcelDTO> {

    private final CommonService commonService;
    private final ReportRecordSearchHandler reportRecordSearchHandler;

    /**
     * 导出数据最大不能超过100万行
     */
    public static final Long EXPORT_MAX_ROWS = 1000000L;


    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        ReporterRecordExportReq selectDTO = (ReporterRecordExportReq) param.getParameters().get(ReporterRecordExportReq.class.getName());
        String cleanSheetNames = (String) param.getParameters().get("cleanSheetNames");
        commonService.initExcelContext(selectDTO.getTemplateId(), selectDTO.getTemplateSheetName(), cleanSheetNames, context, ReporterRecordExcelDTO.class, ExcelExportFormEnum.WORK_ORDER_REPORT_LIST.getFullPathCode());
    }

    @Override
    public ExportPage<ReporterRecordExcelDTO> exportData(int startPage, int limit,DataExportParam param) {
        ReporterRecordExportReq queryDTO = (ReporterRecordExportReq) param.getParameters().get(ReporterRecordExportReq.class.getName());

        // 设置分页参数
        queryDTO.setCurrent(startPage);
        queryDTO.setSize(limit);
        WebPageResult<ReportLineVO> page = reportRecordSearchHandler.webSearchRead(queryDTO);

        List<ReporterRecordExcelDTO> list = convertToExportDTO(page.getRecords());

        ExportPage<ReporterRecordExcelDTO> result = new ExportPage<>();
        result.setTotal(Math.min(page.getTotal(), EXPORT_MAX_ROWS));
        result.setCurrent((long) startPage);
        result.setSize((long) limit);
        result.setRecords(list);
        return result;
    }

    private List<ReporterRecordExcelDTO> convertToExportDTO(List<ReportLineVO> records) {
        List<ReporterRecordExcelDTO> list = new ArrayList<>();
        if (CollectionUtils.isEmpty(records)) {
            return list;
        }
        // 补充和修正字段映射
        for (ReportLineVO record : records) {
            ReporterRecordExcelDTO excelVO = JacksonUtil.convertObject(record, ReporterRecordExcelDTO.class);
            list.add(excelVO);
            excelVO.setType(record.getTypeName());
            excelVO.setOperator(record.getOperatorName());
            ReportLineVO.WorkOrderVO workOrderEntity = record.getWorkOrderEntity();
            // 从workOrderEntity中获取数据并赋值给excelVO
            if (workOrderEntity == null) {
                continue;
            }
            excelVO.setWorkOrderNumber(workOrderEntity.getWorkOrderNumber());
            excelVO.setState(workOrderEntity.getStateName());
            excelVO.setMaterialCode(workOrderEntity.getMaterialCode());
            excelVO.setPlanQuantity(workOrderEntity.getPlanQuantity());
            excelVO.setStartDate(workOrderEntity.getStartDate());
            excelVO.setEndDate(workOrderEntity.getEndDate());
            excelVO.setActualStartDate(workOrderEntity.getActualStartDate());
            excelVO.setActualEndDate(workOrderEntity.getActualEndDate());
            excelVO.setInputTotal(workOrderEntity.getInputTotal());
            excelVO.setFinishCount(workOrderEntity.getFinishCount());
            excelVO.setUnqualified(workOrderEntity.getUnqualified());
            excelVO.setPlannedWorkingHours(workOrderEntity.getPlannedWorkingHours());
            excelVO.setActualWorkingHours(workOrderEntity.getActualWorkingHours());
            excelVO.setCirculationDuration(workOrderEntity.getCirculationDuration());
            excelVO.setOrderNumber(workOrderEntity.getProductOrderNumber());
            excelVO.setSaleOrderNumber(workOrderEntity.getSaleOrderNumber());
            //excelVO.setProcedureIds(workOrderEntity.getProcedureIds());
            excelVO.setProcedureName(workOrderEntity.getProcedureName());
            excelVO.setProcedureAlias(workOrderEntity.getProcedureAlias());
            excelVO.setProjectDefineName(workOrderEntity.getProjectDefineName());
            excelVO.setWorkCenterName(workOrderEntity.getWorkCenterName());
            excelVO.setWorkCenterTypeName(workOrderEntity.getWorkCenterTypeName());
            //excelVO.setCounterReported(workOrderEntity.getAutoCount());
            excelVO.setCoefficient(workOrderEntity.getCoefficient());

            // 从workOrderEntity.materialFields字段中取值
            if (workOrderEntity.getMaterialFields() != null) {
                MaterialFieldVO materialFields = workOrderEntity.getMaterialFields();
                excelVO.setMaterialName(materialFields.getName());
                excelVO.setUnit(materialFields.getComp());
                excelVO.setDrawingNumber(materialFields.getDrawingNumber());
                excelVO.setStandard(materialFields.getStandard());
                excelVO.setRawMaterial(materialFields.getRawMaterial());
                excelVO.setCustomFieldOne(materialFields.getCustomFieldOne());
                excelVO.setCustomFieldTwo(materialFields.getCustomFieldTwo());
                excelVO.setCustomFieldThree(materialFields.getCustomFieldThree());
                excelVO.setCustomFieldFour(materialFields.getCustomFieldFour());
                excelVO.setCustomFieldFive(materialFields.getCustomFieldFive());
                excelVO.setCustomFieldSix(materialFields.getCustomFieldSix());
                excelVO.setCustomFieldSeven(materialFields.getCustomFieldSeven());
                excelVO.setCustomFieldEight(materialFields.getCustomFieldEight());
                excelVO.setCustomFieldNine(materialFields.getCustomFieldNine());
                excelVO.setCustomFieldTen(materialFields.getCustomFieldTen());
                excelVO.setCustomFieldEleven(materialFields.getCustomFieldEleven());
            }

        }
        return list;
    }


    @Override
    public void beforePerPage(ExportContext ctx, DataExportParam param) {
        log.info("开始查询第{}页",Math.ceil(ctx.getSuccessCount() + ctx.getFailCount())/ctx.getLimit());
    }

    @Override
    public void afterPerPage(List<ReporterRecordExcelDTO> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}",ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}",context.getFailMessage());
    }
}
