package com.yelink.dfs.service.common.impl;

import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yelink.dfs.open.v1.common.dto.OperationLogExportDTO;
import com.yelink.dfs.open.v1.common.dto.OperationLogPageDTO;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.common.OperationLogService;
import com.yelink.dfscommon.entity.dfs.OperationLogEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;


/**
 * 操作日志数据导出
 *
 * @author Chensn
 * @Date 2023/7/5 11:18
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class OperationLogExportHandler implements ExportHandler<OperationLogExportDTO> {

    private final OperationLogService operationLogService;
    private final CommonService commonService;

    /**
     * 导出数据最大不能超过100万行
     */
    public static final long EXPORT_MAX_ROWS = 1000000;

    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        OperationLogPageDTO operationLogPageDTO = (OperationLogPageDTO) param.getParameters().get(OperationLogPageDTO.class.getName());
        commonService.initExcelContext(operationLogPageDTO.getTemplateId(), operationLogPageDTO.getTemplateSheetName(), operationLogPageDTO.getTemplateSheetName(), context, OperationLogExportDTO.class, null);
    }


    @Override
    public ExportPage<OperationLogExportDTO> exportData(int startPage, int limit, DataExportParam param) {
        OperationLogPageDTO operationLogPageDTO = (OperationLogPageDTO) param.getParameters().get(OperationLogPageDTO.class.getName());
        operationLogPageDTO.setCurrent(startPage);
        operationLogPageDTO.setSize(limit);
        IPage<OperationLogEntity> page = operationLogService.logList(operationLogPageDTO);
        List<OperationLogExportDTO> list = operationLogService.convertToOperationLogExportDTO(page.getRecords());
        ExportPage<OperationLogExportDTO> result = new ExportPage<>();
        result.setTotal(Math.min(page.getTotal(), EXPORT_MAX_ROWS));
        result.setCurrent((long) startPage);
        result.setSize((long) limit);
        result.setRecords(list);
        return result;
    }


    @Override
    public void beforePerPage(ExportContext ctx, DataExportParam param) {
        log.info("开始查询第{}页", (long) Math.ceil(ctx.getSuccessCount() + ctx.getFailCount()) / ctx.getLimit());
    }

    @Override
    public void afterPerPage(List<OperationLogExportDTO> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}", ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}", context.getFailMessage());
    }
}
