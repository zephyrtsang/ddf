package com.yelink.dfs.service.impl.feed;

import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.code.dto.FeedRecordImportDTO;
import com.yelink.dfs.entity.feed.FeedRecordEntity;
import com.yelink.dfs.open.v1.feed.dto.FeedRecordSelectDTO;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.feed.FeedRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @description:
 * @author: shuang
 * @time: 2023/7/3
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class FeedRecordExportHandler implements ExportHandler<FeedRecordImportDTO> {

    private final FeedRecordService feedRecordService;
    private final CommonService commonService;

    /**
     * 导出数据最大不能超过100万行
     */
    public static final Long EXPORT_MAX_ROWS = 1000000L;


    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        FeedRecordSelectDTO selectDTO = (FeedRecordSelectDTO) param.getParameters().get(FeedRecordSelectDTO.class.getName());
        String cleanSheetNames = (String) param.getParameters().get("cleanSheetNames");
        commonService.initExcelContext(selectDTO.getTemplateId(), selectDTO.getTemplateSheetName(), cleanSheetNames, context, FeedRecordSelectDTO.class, null);
    }

    @Override
    public ExportPage<FeedRecordImportDTO> exportData(int startPage, int limit, DataExportParam param) {
        FeedRecordSelectDTO selectDTO = (FeedRecordSelectDTO) param.getParameters().get(FeedRecordSelectDTO.class.getName());
        selectDTO.setCurrent(startPage);
        selectDTO.setSize(limit);
        Page<FeedRecordEntity> page = feedRecordService.listRecord(selectDTO);
        List<FeedRecordImportDTO> list = feedRecordService.convertToExportDTO(page.getRecords());
        ExportPage<FeedRecordImportDTO> result = new ExportPage<>();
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
    public void afterPerPage(List<FeedRecordImportDTO> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}", ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}", context.getFailMessage());
    }
}
