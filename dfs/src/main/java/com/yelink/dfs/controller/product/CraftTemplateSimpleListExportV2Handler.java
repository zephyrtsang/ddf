package com.yelink.dfs.controller.product;

import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.product.dto.SimpleCraftTemplateExportV2DTO;
import com.yelink.dfs.filter.search.impl.CraftTemplateSearchHandler;
import com.yelink.dfs.open.v2.craft.dto.CraftQueryExportDTO;
import com.yelink.dfs.open.v2.craft.vo.CraftDetailVO;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.domain.WebPageResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;


/**
 * 生产工单列表数据导出
 *
 * @author Chensn
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class CraftTemplateSimpleListExportV2Handler implements ExportHandler<SimpleCraftTemplateExportV2DTO> {

    private final CraftTemplateSearchHandler craftTemplateSearchHandler;
    private final CommonService commonService;

    /**
     * 导出数据最大不能超过100万行
     */
    public static final long EXPORT_MAX_ROWS = 1000000;

    private static final String SHEET_NAME = "数据源";

    @Override
    public void init(ExcelContext ctx, DataParam param) {
        CraftQueryExportDTO selectDTO = (CraftQueryExportDTO) param.getParameters().get(QueryDTO.class.getName());
        ExportContext context = (ExportContext) ctx;
        commonService.initExcelContext(selectDTO.getTemplateId(), SHEET_NAME, SHEET_NAME, context, SimpleCraftTemplateExportV2DTO.class, null);
    }


    @Override
    public void beforePerPage(ExportContext ctx, DataExportParam param) {
        log.info("开始查询第{}页", (long) Math.ceil(ctx.getSuccessCount() + ctx.getFailCount()) / ctx.getLimit());
    }

    @Override
    public void afterPerPage(List<SimpleCraftTemplateExportV2DTO> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}", ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成. {}", StringUtils.isNotBlank(context.getFailMessage())? context.getFailMessage() : "");
    }

    @Override
    public ExportPage<SimpleCraftTemplateExportV2DTO> exportData(int startPage, int limit, DataExportParam param) {
        CraftQueryExportDTO dto = (CraftQueryExportDTO) param.getParameters().get(QueryDTO.class.getName());
        dto.setCurrent(startPage);
        dto.setSize(limit);
        WebPageResult<CraftDetailVO> originPage = craftTemplateSearchHandler.webSearchRead(dto);


        List<SimpleCraftTemplateExportV2DTO> records = JacksonUtil.convertArray(originPage.getRecords(), SimpleCraftTemplateExportV2DTO.class);
        ExportPage<SimpleCraftTemplateExportV2DTO> result = new ExportPage<>();
        result.setTotal(Math.min(originPage.getTotal(), EXPORT_MAX_ROWS));
        result.setCurrent((long) startPage);
        result.setSize((long) limit);
        result.setRecords(records);
        return result;
    }

}
