package com.yelink.dfs.service.impl.code;

import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.yelink.dfs.entity.reporter.dto.CodeReportExcelDTO;
import com.yelink.dfs.filter.search.impl.CodeReportRecordSearchHandler;
import com.yelink.dfs.open.v2.code.dto.CodeReportExportReq;
import com.yelink.dfs.open.v2.order.vo.CodeReportVO;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfscommon.constant.ExcelExportFormEnum;
import com.yelink.filter.domain.WebPageResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @description: 扫码报工记录列表数据导出
 * @author: dingy
 * @time: 2025/8/27
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class CodeReportExportHandler implements ExportHandler<CodeReportExcelDTO> {
    public static final ExcelExportFormEnum EXPORT_FORM = ExcelExportFormEnum.CODE_REPORT_LIST;

    private final CodeReportRecordSearchHandler codeReportRecordSearchHandler;
    private final CommonService commonService;

    /**
     * 导出数据最大不能超过100万行
     */
    public static final Long EXPORT_MAX_ROWS = 1000000L;


    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        CodeReportExportReq selectDTO = (CodeReportExportReq) param.getParameters().get(CodeReportExportReq.class.getName());
        String cleanSheetNames = (String) param.getParameters().get("cleanSheetNames");
        commonService.initExcelContext(selectDTO.getTemplateId(), selectDTO.getTemplateSheetName(), cleanSheetNames, context, CodeReportExcelDTO.class, EXPORT_FORM.getFullPathCode());
    }

    @Override
    public ExportPage<CodeReportExcelDTO> exportData(int startPage, int limit, DataExportParam param) {
        CodeReportExportReq queryDTO = (CodeReportExportReq) param.getParameters().get(CodeReportExportReq.class.getName());

        // 设置分页参数
        queryDTO.setCurrent(startPage);
        queryDTO.setSize(limit);
        WebPageResult<CodeReportVO> page = codeReportRecordSearchHandler.webSearchRead(queryDTO);
        List<CodeReportExcelDTO> list = codeReportRecordSearchHandler.convertToExportDTO(page.getRecords());
        ExportPage<CodeReportExcelDTO> result = new ExportPage<>();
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
    public void afterPerPage(List<CodeReportExcelDTO> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}", ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}", context.getFailMessage());
    }
}
