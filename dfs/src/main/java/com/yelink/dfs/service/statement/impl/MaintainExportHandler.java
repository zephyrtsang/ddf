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
import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
import com.yelink.dfs.entity.maintain.dto.MaintainRecordExcelDTO;
import com.yelink.dfs.entity.maintain.dto.MaintainRecordQueryDTO;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.maintain.MaintainRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 客户导出
 *
 * @author sunwu
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class MaintainExportHandler implements ExportHandler<MaintainRecordExcelDTO> {

    private final MaintainRecordService maintainRecordService;
    private final CommonService commonService;

    /**
     * 导出数据最大不能超过100万行
     */
    public static final Long EXPORT_MAX_ROWS = 1000000L;


    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        Integer templateId = (Integer) param.getParameters().get("templateId");
        String templateSheetName = (String) param.getParameters().get("maintain");
        String cleanSheetNames = (String) param.getParameters().get("cleanSheetNames");
        String templateFileUrl = (String) param.getParameters().get("templateFileUrl");
        if (StringUtils.isNotBlank(templateFileUrl)) {
            // 模板文件是一个url地址
            commonService.initExcelContext(templateFileUrl, templateSheetName, cleanSheetNames, context, MaintainRecordExcelDTO.class, null);
        } else {
            commonService.initExcelContext(templateId,templateSheetName, cleanSheetNames, context, MaintainRecordExcelDTO.class, null);
        }
    }

    @Override
    public ExportPage<MaintainRecordExcelDTO> exportData(int startPage, int limit,DataExportParam param) {
        String filterFieldValue = (String)param.getParameters().get(this.getClass().getName());
        MaintainRecordQueryDTO selectDTO = StringUtils.isEmpty(filterFieldValue) ? MaintainRecordQueryDTO.builder().build() : JSON.parseObject(filterFieldValue, MaintainRecordQueryDTO.class);
        selectDTO.setCurrent(startPage);
        selectDTO.setSize(limit);
        Page<MaintainRecordEntity> page = maintainRecordService.getList(selectDTO);
        List<MaintainRecordExcelDTO> exportList = page.getRecords().stream().map(MaintainRecordExcelDTO::convertToDTO).collect(Collectors.toList());

        ExportPage<MaintainRecordExcelDTO> result = new ExportPage<>();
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
    public void afterPerPage(List<MaintainRecordExcelDTO> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}",ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}",context.getFailMessage());
    }
}
