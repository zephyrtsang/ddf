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
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.statement.dto.ProductionLineExportDTO;
import com.yelink.dfs.entity.statement.dto.ProductionLineSelectDTO;
import com.yelink.dfs.open.v1.model.dto.ProductionLinePageDTO;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 生产报工记录导出
 *
 * @author sunwu
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class ProductionLineExportHandler implements ExportHandler<ProductionLineExportDTO> {

    private final ProductionLineService productionLineService;
    private final CommonService commonService;

    /**
     * 导出数据最大不能超过100万行
     */
    public static final Long EXPORT_MAX_ROWS = 1000000L;


    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;

        Integer templateId = (Integer) param.getParameters().get("templateId");
        String templateSheetName = (String) param.getParameters().get("productionLine");
        String cleanSheetNames = (String) param.getParameters().get("cleanSheetNames");
        String templateFileUrl = (String) param.getParameters().get("templateFileUrl");
        if (StringUtils.isNotBlank(templateFileUrl)) {
            // 模板文件是一个url地址
            commonService.initExcelContext(templateFileUrl, templateSheetName, cleanSheetNames, context, ProductionLineExportDTO.class, null);
        } else {
            commonService.initExcelContext(templateId,templateSheetName, cleanSheetNames, context, ProductionLineExportDTO.class, null);
        }
    }

    @Override
    public ExportPage<ProductionLineExportDTO> exportData(int startPage, int limit,DataExportParam param) {
        String filterFieldValue = (String)param.getParameters().get(this.getClass().getName());
        ProductionLineSelectDTO selectDTO = StringUtils.isEmpty(filterFieldValue) ? ProductionLineSelectDTO.builder().build() : JSON.parseObject(filterFieldValue, ProductionLineSelectDTO.class);
        selectDTO.setCurrent(startPage);
        selectDTO.setSize(limit);
        ProductionLinePageDTO build = ProductionLinePageDTO.builder()
                .name(selectDTO.getName())
                .modelName(selectDTO.getModelName())
                .current(selectDTO.getCurrent())
                .size(selectDTO.getSize())
                .build();
        Page<ProductionLineEntity> page = productionLineService.list(build);
        // 封装成DTO
        List<ProductionLineExportDTO> exportList = page.getRecords().stream().map(ProductionLineExportDTO::convertToExportDTO).collect(Collectors.toList());

        ExportPage<ProductionLineExportDTO> result = new ExportPage<>();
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
    public void afterPerPage(List<ProductionLineExportDTO> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}",ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}",context.getFailMessage());
    }
}
