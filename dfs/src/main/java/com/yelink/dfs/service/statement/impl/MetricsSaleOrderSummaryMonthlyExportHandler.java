package com.yelink.dfs.service.statement.impl;

import com.alibaba.fastjson.JSON;
import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.target.metrics.MetricsSaleOrderSummaryMonthlyEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsSaleOrderSummaryMonthlyExportDTO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsSaleOrderSummaryMonthlySelectDTO;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.target.metrics.MetricsSaleOrderSummaryMonthlyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * 记录导出
 *
 * @author sunwu
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class MetricsSaleOrderSummaryMonthlyExportHandler implements ExportHandler<MetricsSaleOrderSummaryMonthlyExportDTO> {

    private final MetricsSaleOrderSummaryMonthlyService metricsSaleOrderSummaryMonthlyService;
    private final CommonService commonService;

    /**
     * 导出数据最大不能超过100万行
     */
    public static final Long EXPORT_MAX_ROWS = 1000000L;


    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;

        Integer templateId = (Integer) param.getParameters().get("templateId");
        String templateSheetName = (String) param.getParameters().get("saleOrderMonth");
        String cleanSheetNames = (String) param.getParameters().get("cleanSheetNames");
        String templateFileUrl = (String) param.getParameters().get("templateFileUrl");
        if (StringUtils.isNotBlank(templateFileUrl)) {
            // 模板文件是一个url地址
            commonService.initExcelContext(templateFileUrl, templateSheetName, cleanSheetNames, context, MetricsSaleOrderSummaryMonthlyExportDTO.class, null);
        } else {
            commonService.initExcelContext(templateId,templateSheetName, cleanSheetNames, context, MetricsSaleOrderSummaryMonthlyExportDTO.class, null);
        }
    }

    @Override
    public ExportPage<MetricsSaleOrderSummaryMonthlyExportDTO> exportData(int startPage, int limit,DataExportParam param) {
        String filterFieldValue = (String)param.getParameters().get(this.getClass().getName());
        MetricsSaleOrderSummaryMonthlySelectDTO selectDTO = StringUtils.isEmpty(filterFieldValue) ? MetricsSaleOrderSummaryMonthlySelectDTO.builder().build() : JSON.parseObject(filterFieldValue, MetricsSaleOrderSummaryMonthlySelectDTO.class);
        selectDTO.setCurrent(startPage);
        selectDTO.setSize(limit);
        Page<MetricsSaleOrderSummaryMonthlyEntity> page = metricsSaleOrderSummaryMonthlyService.pageList(selectDTO);
        // 封装成DTO
        List<MetricsSaleOrderSummaryMonthlyExportDTO> exportList = metricsSaleOrderSummaryMonthlyService.convertToExportDTO(page.getRecords());

        ExportPage<MetricsSaleOrderSummaryMonthlyExportDTO> result = new ExportPage<>();
        result.setTotal(Math.min(page.getTotal(), EXPORT_MAX_ROWS));
        result.setCurrent((long) startPage);
        result.setSize((long) limit);
        result.setRecords(exportList);
        return result;
    }


    @Override
    public void beforePerPage(ExportContext ctx, DataExportParam param) {
        log.info("开始查询第{}页",Math.ceil(ctx.getSuccessCount() + ctx.getFailCount())/ctx.getLimit());
    }

    @Override
    public void afterPerPage(List<MetricsSaleOrderSummaryMonthlyExportDTO> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}",ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}",context.getFailMessage());
    }
}
