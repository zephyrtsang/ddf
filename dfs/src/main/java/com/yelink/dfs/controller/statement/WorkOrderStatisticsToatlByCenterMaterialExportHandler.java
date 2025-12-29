package com.yelink.dfs.controller.statement;

import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.statement.dto.WorkOrderTotalStatisticsSelectDTO;
import com.yelink.dfs.entity.statement.vo.WorkOrderTotalStatisticsByCenterMaterialVO;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.statement.StatementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @description: 销售汇总数据-产品-导出
 * @author: shuang
 * @time: 2023/9/21
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class WorkOrderStatisticsToatlByCenterMaterialExportHandler implements ExportHandler<WorkOrderTotalStatisticsByCenterMaterialVO> {


    private final CommonService commonService;
    private final StatementService statementService;
    /**
     * 导出数据最大不能超过100万行
     */
    public static final long EXPORT_MAX_ROWS = 1000000;


    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        WorkOrderTotalStatisticsSelectDTO saleOrderSelectDTO = (WorkOrderTotalStatisticsSelectDTO) param.getParameters().get(WorkOrderTotalStatisticsSelectDTO.class.getName());
        String cleanSheetNames = (String) param.getParameters().get("cleanSheetNames");
        commonService.initExcelContext(saleOrderSelectDTO.getTemplateId(), saleOrderSelectDTO.getTemplateSheetName(),cleanSheetNames, context, WorkOrderTotalStatisticsByCenterMaterialVO.class, null);
    }

    @Override
    public ExportPage<WorkOrderTotalStatisticsByCenterMaterialVO> exportData(int startPage, int limit, DataExportParam param) {
        WorkOrderTotalStatisticsSelectDTO workOrderTotalStatisticsSelectDTO = (WorkOrderTotalStatisticsSelectDTO) param.getParameters().get(WorkOrderTotalStatisticsSelectDTO.class.getName());
        workOrderTotalStatisticsSelectDTO.setCurrent(startPage);
        workOrderTotalStatisticsSelectDTO.setSize(limit);
        Page<WorkOrderTotalStatisticsByCenterMaterialVO> page = statementService.listGroupCenterMaterial(workOrderTotalStatisticsSelectDTO);
        ExportPage<WorkOrderTotalStatisticsByCenterMaterialVO> result = new ExportPage<>();
        result.setTotal(Math.min(page.getTotal(), EXPORT_MAX_ROWS));
        result.setCurrent((long) startPage);
        result.setSize((long) limit);
        result.setRecords(page.getRecords());
        return result;
    }


    @Override
    public void beforePerPage(ExportContext ctx, DataExportParam param) {
        log.info("开始查询第{}页", (long) Math.ceil(ctx.getSuccessCount() + ctx.getFailCount()) / ctx.getLimit());
    }

    @Override
    public void afterPerPage(List<WorkOrderTotalStatisticsByCenterMaterialVO> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}", ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}", context.getFailMessage());
    }
}



