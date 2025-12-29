package com.yelink.dfs.controller.oplog;

import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.yelink.dfs.entity.oplog.OpLogEntity;
import com.yelink.dfs.entity.oplog.OpLogExportDTO;
import com.yelink.dfs.entity.oplog.OpLogExportReq;
import com.yelink.dfs.filter.search.impl.OpLogSearchHandler;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.oplog.OpLogService;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.domain.WebPageResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 操作日志导出处理器V2
 * <p>
 * 使用统一搜索框框架进行数据查询
 *
 * @author cwp
 */
@Slf4j
@Component
@ExcelHandle
@RequiredArgsConstructor
public class OpLogExportV2Handler implements ExportHandler<OpLogExportDTO> {

    private final OpLogSearchHandler opLogSearchHandler;
    private final OpLogService opLogService;
    private final CommonService commonService;

    /**
     * 最大导出行数（100万）
     */
    private static final long EXPORT_MAX_ROWS = 1000000L;

    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        OpLogExportReq exportReq = (OpLogExportReq) param.getParameters().get(QueryDTO.class.getName());
        commonService.initExcelContext(
                exportReq.getTemplateId(),
                exportReq.getTemplateSheetName(),
                exportReq.getTemplateSheetName(),
                context,
                OpLogExportDTO.class,
                null
        );
    }

    @Override
    public ExportPage<OpLogExportDTO> exportData(int startPage, int limit, DataExportParam param) {
        QueryDTO<?> queryDTO = (QueryDTO<?>) param.getParameters().get(QueryDTO.class.getName());

        // 设置分页参数
        queryDTO.setCurrent(startPage);
        queryDTO.setSize(limit);

        // 通过 opLogSearchHandler 获取数据
        WebPageResult<OpLogEntity> webPageResult = opLogSearchHandler.webSearchRead(queryDTO);

        // 转换为导出DTO
        List<OpLogExportDTO> list = opLogService.convertToExportDTO(webPageResult.getRecords());

        ExportPage<OpLogExportDTO> result = new ExportPage<>();
        result.setTotal(Math.min(webPageResult.getTotal(), EXPORT_MAX_ROWS));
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
    public void afterPerPage(List<OpLogExportDTO> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}", ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}", context.getFailMessage());
    }
}

