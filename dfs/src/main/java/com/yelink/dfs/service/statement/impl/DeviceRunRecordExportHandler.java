package com.yelink.dfs.service.statement.impl;

import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.device.dto.DeviceResumeSelectDTO;
import com.yelink.dfs.entity.device.vo.DeviceResumeVO;
import com.yelink.dfs.entity.statement.dto.DeviceRunRecordExportDTO;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.target.record.RecordDeviceResumeDailyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 销售订单导出
 *
 * @author sunwu
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class DeviceRunRecordExportHandler implements ExportHandler<DeviceRunRecordExportDTO> {

    private final RecordDeviceResumeDailyService recordDeviceResumeDailyService;
    private final CommonService commonService;

    /**
     * 导出数据最大不能超过100万行
     */
    public static final Long EXPORT_MAX_ROWS = 1000000L;


    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;

        Integer templateId = (Integer) param.getParameters().get("templateId");
        String templateSheetName = (String) param.getParameters().get("deviceRunRecord");
        String cleanSheetNames = (String) param.getParameters().get("cleanSheetNames");
        commonService.initExcelContext(templateId, templateSheetName, cleanSheetNames, context, DeviceRunRecordExportDTO.class, null);
    }

    @Override
    public ExportPage<DeviceRunRecordExportDTO> exportData(int startPage, int limit, DataExportParam param) {
        DeviceResumeSelectDTO selectDTO = (DeviceResumeSelectDTO) param.getParameters().get(DeviceResumeSelectDTO.class.getName());
        selectDTO.setCurrent(startPage);
        selectDTO.setSize(limit);
        Page<DeviceResumeVO> page = recordDeviceResumeDailyService.getPage(selectDTO);
        List<DeviceRunRecordExportDTO> exportList = page.getRecords().stream().map(DeviceRunRecordExportDTO::convertToExportDTO).collect(Collectors.toList());

        ExportPage<DeviceRunRecordExportDTO> result = new ExportPage<>();
        result.setTotal(Math.min(page.getTotal(), EXPORT_MAX_ROWS));
        result.setCurrent((long) startPage);
        result.setSize((long) limit);
        result.setRecords(exportList);
        return result;
    }


    @Override
    public void beforePerPage(ExportContext ctx, DataExportParam param) {
        log.info("开始查询第{}页", Math.ceil(ctx.getSuccessCount() + ctx.getFailCount()) / ctx.getLimit());
    }

    @Override
    public void afterPerPage(List<DeviceRunRecordExportDTO> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}", ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}", context.getFailMessage());
    }
}
