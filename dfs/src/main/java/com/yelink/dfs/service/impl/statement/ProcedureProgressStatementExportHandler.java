package com.yelink.dfs.service.impl.statement;

import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.statement.dto.ProcedureStatementExportDTO;
import com.yelink.dfs.entity.statement.dto.ProcedureStatementSelectDTO;
import com.yelink.dfs.entity.statement.vo.ProcedureStatementVO;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.statement.ProcedureStatementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author sunwu
 * @Date 2023/8/18 10:19
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class ProcedureProgressStatementExportHandler implements ExportHandler<ProcedureStatementExportDTO> {
    private final ProcedureStatementService procedureStatementService;
    private final CommonService commonService;

    /**
     * 导出数据最大不能超过100万行
     */
    public static final Long EXPORT_MAX_ROWS = 1000000L;


    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;

        Integer templateId = (Integer) param.getParameters().get("templateId");
        String templateSheetName = (String) param.getParameters().get("procedureProgress");
        String cleanSheetNames = (String) param.getParameters().get("cleanSheetNames");
        commonService.initExcelContext(templateId, templateSheetName, cleanSheetNames, context, ProcedureStatementExportDTO.class, null);
    }

    @Override
    public ExportPage<ProcedureStatementExportDTO> exportData(int startPage, int limit,DataExportParam param) {
        ProcedureStatementSelectDTO selectDTO = (ProcedureStatementSelectDTO) param.getParameters().get(ProcedureStatementSelectDTO.class.getName());
        selectDTO.setCurrent(startPage);
        selectDTO.setSize(limit);
        Page<ProcedureStatementVO> page = procedureStatementService.getList(selectDTO);
        List<ProcedureStatementExportDTO> exports = page.getRecords().stream().map(ProcedureStatementExportDTO::convertToExportDTO).collect(Collectors.toList());

        ExportPage<ProcedureStatementExportDTO> result = new ExportPage<>();
        result.setTotal(Math.min(page.getTotal(), EXPORT_MAX_ROWS));
        result.setCurrent((long) startPage);
        result.setSize((long) limit);
        result.setRecords(exports);
        return result;
    }


    @Override
    public void beforePerPage(ExportContext ctx, DataExportParam param) {
        log.info("开始查询第{}页",Math.ceil(ctx.getSuccessCount() + ctx.getFailCount())/ctx.getLimit());
    }

    @Override
    public void afterPerPage(List<ProcedureStatementExportDTO> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}",ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}",context.getFailMessage());
    }

}
