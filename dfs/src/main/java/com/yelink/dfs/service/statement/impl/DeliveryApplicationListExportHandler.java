package com.yelink.dfs.service.statement.impl;

import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.order.dto.DeliveryApplicationExportDTO;
import com.yelink.dfs.entity.stock.DeliveryApplicationEntity;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.stock.DeliveryApplicationExtendService;
import com.yelink.dfscommon.common.unit.UnitUtil;
import com.yelink.dfscommon.constant.ExcelExportFormEnum;
import com.yelink.dfscommon.dto.dfs.DeliveryApplicationSelectDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;


/**
 * 销售出货列表数据导出
 *
 * @author lx
 * @Date 2025/9/16
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class DeliveryApplicationListExportHandler implements ExportHandler<DeliveryApplicationExportDTO> {

    private final CommonService commonService;
    private final DeliveryApplicationExtendService deliveryApplicationExtendService;

    /**
     * 导出数据最大不能超过100万行
     */
    public static final long EXPORT_MAX_ROWS = 1000000;

    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        DeliveryApplicationSelectDTO deliveryApplicationSelectDTO = (DeliveryApplicationSelectDTO) param.getParameters().get(DeliveryApplicationSelectDTO.class.getName());
        String cleanSheetNames = (String) param.getParameters().get("cleanSheetNames");
        commonService.initExcelContext(deliveryApplicationSelectDTO.getTemplateId(), deliveryApplicationSelectDTO.getTemplateSheetName(), cleanSheetNames, context, DeliveryApplicationExportDTO.class, ExcelExportFormEnum.DELIVERY_APPLICATION_LIST.getFullPathCode());
    }


    @Override
    public ExportPage<DeliveryApplicationExportDTO> exportData(int startPage, int limit, DataExportParam param) {
        DeliveryApplicationSelectDTO deliveryApplicationSelectDTO = (DeliveryApplicationSelectDTO) param.getParameters().get(DeliveryApplicationSelectDTO.class.getName());
        deliveryApplicationSelectDTO.setCurrent(startPage);
        deliveryApplicationSelectDTO.setSize(limit);
        Page<DeliveryApplicationEntity> page = deliveryApplicationExtendService.getList(deliveryApplicationSelectDTO);
        // 封装成DTO
        List<DeliveryApplicationExportDTO> deliveryApplicationExportDTOS = DeliveryApplicationExportDTO.convertData(page.getRecords());
        UnitUtil.formatObj(deliveryApplicationExportDTOS);
        ExportPage<DeliveryApplicationExportDTO> result = new ExportPage<>();
        result.setTotal(Math.min(page.getTotal(), EXPORT_MAX_ROWS));
        result.setCurrent((long) startPage);
        result.setSize((long) limit);
        result.setRecords(deliveryApplicationExportDTOS);
        return result;
    }


    @Override
    public void beforePerPage(ExportContext ctx, DataExportParam param) {
        log.info("开始查询第{}页", (long) Math.ceil(ctx.getSuccessCount() + ctx.getFailCount()) / ctx.getLimit());
    }

    @Override
    public void afterPerPage(List<DeliveryApplicationExportDTO> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}", ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}", context.getFailMessage());
    }
}
