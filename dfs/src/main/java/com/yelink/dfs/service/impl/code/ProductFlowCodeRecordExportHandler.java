package com.yelink.dfs.service.impl.code;

import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordEntity;
import com.yelink.dfs.entity.code.dto.CodeRecordSelectDTO;
import com.yelink.dfs.entity.code.dto.ProductFlowCodeRecordImportDTO;
import com.yelink.dfs.service.code.ProductFlowCodeRecordService;
import com.yelink.dfs.service.common.CommonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @description:  流水码记录导出:导出数据最大不能超过100万行
 * @author: shuang
 * @time: 2023/7/3
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class ProductFlowCodeRecordExportHandler implements ExportHandler<ProductFlowCodeRecordImportDTO> {


    private final ProductFlowCodeRecordService productFlowCodeRecordService;
    private final CommonService commonService;

    /**
     * 导出数据最大不能超过100万行
     */
    public static final Long EXPORT_MAX_ROWS = 1000000L;


    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        CodeRecordSelectDTO selectDTO = (CodeRecordSelectDTO) param.getParameters().get(CodeRecordSelectDTO.class.getName());
        String cleanSheetNames = (String) param.getParameters().get("cleanSheetNames");
        commonService.initExcelContext(selectDTO.getTemplateId(), selectDTO.getTemplateSheetName(),cleanSheetNames, context, ProductFlowCodeRecordImportDTO.class, null);
    }

    @Override
    public ExportPage<ProductFlowCodeRecordImportDTO> exportData(int startPage, int limit,DataExportParam param) {
        CodeRecordSelectDTO codeRecordSelectDTO = (CodeRecordSelectDTO) param.getParameters().get(CodeRecordSelectDTO.class.getName());
        IPage<ProductFlowCodeRecordEntity> page = productFlowCodeRecordService.pageList(codeRecordSelectDTO.getCurrentMinId(),limit, codeRecordSelectDTO);
        List<ProductFlowCodeRecordImportDTO> list = productFlowCodeRecordService.convertToExportDTO(page.getRecords());
        ExportPage<ProductFlowCodeRecordImportDTO> result = new ExportPage<>();
        result.setTotal(Math.min(page.getTotal(), EXPORT_MAX_ROWS));
        result.setCurrent((long) startPage);
        result.setSize((long) limit);
        result.setRecords(list);
        return result;
    }


    @Override
    public void beforePerPage(ExportContext ctx, DataExportParam param) {
        log.info("开始查询第{}页",Math.ceil(ctx.getSuccessCount() + ctx.getFailCount())/ctx.getLimit());
    }

    @Override
    public void afterPerPage(List<ProductFlowCodeRecordImportDTO> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}",ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}",context.getFailMessage());
    }
}
