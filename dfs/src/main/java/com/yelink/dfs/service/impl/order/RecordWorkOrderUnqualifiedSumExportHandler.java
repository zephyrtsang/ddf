package com.yelink.dfs.service.impl.order;

import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.yelink.dfs.entity.defect.dto.DefectRecordSumExcelDTO;
import com.yelink.dfs.filter.search.impl.RecordWorkOrderUnqualifiedSumSearchHandler;
import com.yelink.dfs.open.v2.defect.dto.RecordWorkOrderUnqualifiedExportReq;
import com.yelink.dfscommon.vo.dfs.RecordWorkOrderUnqualifiedSumV2VO;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfscommon.constant.ExcelExportFormEnum;
import com.yelink.filter.domain.WebPageResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @description: 质检记录列表数据导出
 * @author: dingy
 * @time: 2025/8/27
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class RecordWorkOrderUnqualifiedSumExportHandler implements ExportHandler<DefectRecordSumExcelDTO> {
    public static final ExcelExportFormEnum EXPORT_FORM = ExcelExportFormEnum.DEFECT_RECORD_SUM;

    private final RecordWorkOrderUnqualifiedSumSearchHandler recordWorkOrderUnqualifiedSumSearchHandler;
    private final CommonService commonService;

    /**
     * 导出数据最大不能超过100万行
     */
    public static final Long EXPORT_MAX_ROWS = 1000000L;


    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        RecordWorkOrderUnqualifiedExportReq selectDTO = (RecordWorkOrderUnqualifiedExportReq) param.getParameters().get(RecordWorkOrderUnqualifiedExportReq.class.getName());
        String cleanSheetNames = (String) param.getParameters().get("cleanSheetNames");
        commonService.initExcelContext(selectDTO.getTemplateId(), selectDTO.getTemplateSheetName(), cleanSheetNames, context, DefectRecordSumExcelDTO.class, EXPORT_FORM.getFullPathCode());
    }

    @Override
    public ExportPage<DefectRecordSumExcelDTO> exportData(int startPage, int limit, DataExportParam param) {
        RecordWorkOrderUnqualifiedExportReq queryDTO = (RecordWorkOrderUnqualifiedExportReq) param.getParameters().get(RecordWorkOrderUnqualifiedExportReq.class.getName());

        // 设置分页参数
        queryDTO.setCurrent(startPage);
        queryDTO.setSize(limit);
        WebPageResult<RecordWorkOrderUnqualifiedSumV2VO> page = recordWorkOrderUnqualifiedSumSearchHandler.webSearchRead(queryDTO);
        List<DefectRecordSumExcelDTO> list = recordWorkOrderUnqualifiedSumSearchHandler.convertToExportDTO(page.getRecords());
        ExportPage<DefectRecordSumExcelDTO> result = new ExportPage<>();
        result.setTotal(Math.min(page.getTotal(), EXPORT_MAX_ROWS));
        result.setCurrent((long) startPage);
        result.setSize((long) limit);
        result.setRecords(list);
        return result;
    }

    @Override
    public void beforePerPage(ExportContext ctx, DataExportParam param) {
        log.info("开始查询第{}页", Math.ceil(ctx.getSuccessCount() + ctx.getFailCount()) / ctx.getLimit());
    }

    @Override
    public void afterPerPage(List<DefectRecordSumExcelDTO> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}", ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}", context.getFailMessage());
    }
}
