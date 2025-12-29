package com.yelink.dfs.service.impl.device;

import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.DeviceSelectDTO;
import com.yelink.dfs.entity.device.vo.DeviceExcelVO;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.device.DeviceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.stream.Collectors;


/**
 * 设备数据导出
 *
 * @author Chensn
 * @Date 2023/7/5 11:18
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class DeviceExportHandler implements ExportHandler<DeviceExcelVO> {

    private final DeviceService deviceService;
    private final CommonService commonService;

    /**
     * 导出数据最大不能超过100万行
     */
    public static final long EXPORT_MAX_ROWS = 1000000;

    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        DeviceSelectDTO dto = (DeviceSelectDTO) param.getParameters().get(DeviceSelectDTO.class.getName());
        commonService.initExcelContext(dto.getTemplateId(), dto.getTemplateSheetName(), dto.getTemplateSheetName(), context, DeviceExcelVO.class, null);
    }


    @Override
    public ExportPage<DeviceExcelVO> exportData(int startPage, int limit, DataExportParam param) {
        DeviceSelectDTO deviceSelectDTO = (DeviceSelectDTO) param.getParameters().get(DeviceSelectDTO.class.getName());
        deviceSelectDTO.setCurrentPage(startPage);
        deviceSelectDTO.setPageSize(limit);
        IPage<DeviceEntity> page = deviceService.listByPage(deviceSelectDTO);
        List<DeviceExcelVO> list = page.getRecords().stream().map(DeviceExcelVO::convertToExportDTO).collect(Collectors.toList());
        ExportPage<DeviceExcelVO> result = new ExportPage<>();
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
    public void afterPerPage(List<DeviceExcelVO> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}", ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}", context.getFailMessage());
    }
}
