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
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrder10minEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsWorkOrder10minExportDTO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsWorkOrder10minSelectDTO;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrder10minService;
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
public class MetricsWorkOrder10minExportHandler implements ExportHandler<MetricsWorkOrder10minExportDTO> {

    private final MetricsWorkOrder10minService metricsWorkOrder10minService;
    private final CommonService commonService;

    /**
     * 导出数据最大不能超过100万行
     */
    public static final Long EXPORT_MAX_ROWS = 1000000L;


    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;

        Integer templateId = (Integer) param.getParameters().get("templateId");
        String templateSheetName = (String) param.getParameters().get("workOrderEveryTenMin");
        String cleanSheetNames = (String) param.getParameters().get("cleanSheetNames");
        String templateFileUrl = (String) param.getParameters().get("templateFileUrl");
        if (StringUtils.isNotBlank(templateFileUrl)) {
            // 模板文件是一个url地址
            commonService.initExcelContext(templateFileUrl, templateSheetName, cleanSheetNames, context, MetricsWorkOrder10minExportDTO.class, null);
        } else {
            commonService.initExcelContext(templateId,templateSheetName, cleanSheetNames, context, MetricsWorkOrder10minExportDTO.class, null);
        }
    }

    @Override
    public ExportPage<MetricsWorkOrder10minExportDTO> exportData(int startPage, int limit,DataExportParam param) {
        String filterFieldValue = (String)param.getParameters().get(this.getClass().getName());
        MetricsWorkOrder10minSelectDTO selectDTO = StringUtils.isEmpty(filterFieldValue) ? MetricsWorkOrder10minSelectDTO.builder().build() : JSON.parseObject(filterFieldValue, MetricsWorkOrder10minSelectDTO.class);
        selectDTO.setCurrent(startPage);
        selectDTO.setSize(limit);

        Page<MetricsWorkOrder10minEntity> page = metricsWorkOrder10minService.pageList(selectDTO);
        // 封装成DTO
        List<MetricsWorkOrder10minExportDTO> exportList = metricsWorkOrder10minService.convertToExportDTO(page.getRecords());

        ExportPage<MetricsWorkOrder10minExportDTO> result = new ExportPage<>();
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
    public void afterPerPage(List<MetricsWorkOrder10minExportDTO> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}",ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}",context.getFailMessage());
    }
}
