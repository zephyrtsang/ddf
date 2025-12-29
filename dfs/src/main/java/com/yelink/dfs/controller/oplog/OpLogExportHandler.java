package com.yelink.dfs.controller.oplog;

import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.oplog.OpLogExportDTO;
import com.yelink.dfs.entity.oplog.OpLogQueryDTO;
import com.yelink.dfs.entity.oplog.OpLogEntity;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.oplog.OpLogQueryRouter;
import com.yelink.dfs.service.oplog.OpLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 操作日志导出处理器
 *
 * @author yelink
 * @version 2.0.0
 */
@Slf4j
@Component
@ExcelHandle
@RequiredArgsConstructor
public class OpLogExportHandler implements ExportHandler<OpLogExportDTO> {

    private final OpLogQueryRouter opLogQueryRouter;
    private final OpLogService opLogService;
    private final CommonService commonService;

    /**
     * 最大导出行数（100万）
     */
    private static final long EXPORT_MAX_ROWS = 1000000L;


    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        OpLogQueryDTO queryDTO = (OpLogQueryDTO) param.getParameters().get(OpLogQueryDTO.class.getName());
        commonService.initExcelContext(queryDTO.getTemplateId(), queryDTO.getTemplateSheetName(), queryDTO.getTemplateSheetName(), context, OpLogExportDTO.class, null);
    }


    @Override
    public ExportPage<OpLogExportDTO> exportData(int startPage, int limit, DataExportParam param) {
        // 获取查询条件
        OpLogQueryDTO queryDTO = (OpLogQueryDTO) param.getParameters().get(OpLogQueryDTO.class.getName());
        queryDTO.setCurrent(startPage);
        queryDTO.setSize(limit);
        // 查询数据
        Page<OpLogEntity> page = opLogQueryRouter.query(queryDTO);
        // 转换为导出DTO
        List<OpLogExportDTO> exportList = opLogService.convertToExportDTO(page.getRecords());
        // 构建导出分页结果
        ExportPage<OpLogExportDTO> result = new ExportPage<>();
        result.setTotal(Math.min(page.getTotal(), EXPORT_MAX_ROWS));
        result.setCurrent((long) startPage);
        result.setSize((long) limit);
        result.setRecords(exportList);
        return result;
    }

    @Override
    public void beforePerPage(ExportContext ctx, DataExportParam param) {
        log.info("开始查询第{}页", (long) Math.ceil(ctx.getSuccessCount() + ctx.getFailCount()) / ctx.getLimit());
    }

    @Override
    public void afterPerPage(List<OpLogExportDTO> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}", ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}", context.getFailMessage());
    }
}

