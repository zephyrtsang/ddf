package com.yelink.dfs.service.impl.statement;

import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.statement.dto.StatementProductionDTO;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.statement.StatementService;
import com.yelink.dfscommon.entity.ams.dto.SaleOrderSelectDTO;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.text.SimpleDateFormat;
import java.util.List;


/**
 * 生产日看板数据导出
 *
 * @author Chensn
 * @Date 2023/7/5 11:18
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class ProductionDailyExportHandler implements ExportHandler<StatementProductionDTO.StatementProductionVO> {

    private final StatementService statementService;
    private final CommonService commonService;
    /**
     * 导出数据最大不能超过100万行
     */
    public static final long EXPORT_MAX_ROWS = 1000000;


    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        StatementProductionDTO.SelectDTO selectDTO = (StatementProductionDTO.SelectDTO) param.getParameters().get(SaleOrderSelectDTO.class.getName());
        commonService.initExcelContext(selectDTO.getTemplateId(), selectDTO.getTemplateSheetName(), selectDTO.getTemplateSheetName(), context, StatementProductionDTO.StatementProductionVO.class, null);
    }


    @Override
    public ExportPage<StatementProductionDTO.StatementProductionVO> exportData(int startPage, int limit, DataExportParam param) {
        StatementProductionDTO.SelectDTO selectDTO = (StatementProductionDTO.SelectDTO) param.getParameters().get(SaleOrderSelectDTO.class.getName());
        selectDTO.setCurrent(startPage);
        selectDTO.setSize(limit);
        Page<StatementProductionDTO.StatementProductionVO> pageData = statementService.listDailyProductionStatement(selectDTO);
        // 处理需要导出的日期字段
        SimpleDateFormat formatter = new SimpleDateFormat(DateUtil.DATE_FORMAT);
        for (StatementProductionDTO.StatementProductionVO vo : pageData.getRecords()) {
            vo.setProductionTime(formatter.format(vo.getDateTime()));
        }
        // 封装成DTO
        ExportPage<StatementProductionDTO.StatementProductionVO> result = new ExportPage<>();
        result.setTotal(Math.min(pageData.getTotal(), EXPORT_MAX_ROWS));
        result.setCurrent((long) startPage);
        result.setSize((long) limit);
        result.setRecords(pageData.getRecords());
        return result;
    }


    @Override
    public void beforePerPage(ExportContext ctx, DataExportParam param) {
        log.info("开始查询第{}页", (long) Math.ceil(ctx.getSuccessCount() + ctx.getFailCount()) / ctx.getLimit());
    }

    @Override
    public void afterPerPage(List<StatementProductionDTO.StatementProductionVO> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}", ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}", context.getFailMessage());
    }
}
