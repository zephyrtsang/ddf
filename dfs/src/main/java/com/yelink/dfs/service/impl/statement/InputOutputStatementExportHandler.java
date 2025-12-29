package com.yelink.dfs.service.impl.statement;

import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.statement.dto.InputOutputStatementExportDTO;
import com.yelink.dfs.entity.statement.dto.InputOutputStatementListDTO;
import com.yelink.dfs.entity.statement.dto.InputOutputStatementSelectDTO;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.statement.InputOutputStatementService;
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
public class InputOutputStatementExportHandler implements ExportHandler<InputOutputStatementExportDTO> {
    private final InputOutputStatementService inputOutputStatementService;
    private final CommonService commonService;

    /**
     * 导出数据最大不能超过100万行
     */
    public static final Long EXPORT_MAX_ROWS = 1000000L;


    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;

        Integer templateId = (Integer) param.getParameters().get("templateId");
        String templateSheetName = (String) param.getParameters().get("inputOutputStatement");
        String cleanSheetNames = (String) param.getParameters().get("cleanSheetNames");
        commonService.initExcelContext(templateId, templateSheetName, cleanSheetNames, context, InputOutputStatementExportDTO.class, null);
    }

    @Override
    public ExportPage<InputOutputStatementExportDTO> exportData(int startPage, int limit,DataExportParam param) {
        InputOutputStatementSelectDTO selectDTO = (InputOutputStatementSelectDTO) param.getParameters().get(InputOutputStatementSelectDTO.class.getName());
        selectDTO.setCurrent(startPage);
        selectDTO.setSize(limit);
        Page<InputOutputStatementListDTO> page = inputOutputStatementService.getList(selectDTO);
        List<InputOutputStatementExportDTO> exports = page.getRecords().stream().map(InputOutputStatementExportDTO::convertToExportDTO).collect(Collectors.toList());

        ExportPage<InputOutputStatementExportDTO> result = new ExportPage<>();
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
    public void afterPerPage(List<InputOutputStatementExportDTO> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}",ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}",context.getFailMessage());
    }

}
