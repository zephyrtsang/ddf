package com.yelink.dfs.service.impl.product.export;

import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.product.CraftEntity;
import com.yelink.dfs.filter.search.impl.CraftSearchHandler;
import com.yelink.dfs.filter.search.impl.CraftTemplateSearchHandler;
import com.yelink.dfs.open.v2.craft.dto.CraftQueryExportDTO;
import com.yelink.dfs.service.impl.product.dto.CraftProcedureExportDTO;
import com.yelink.dfs.service.product.CraftService;
import com.yelink.filter.domain.QueryDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.List;

/**
 * @author idea
 */
@Slf4j
@ExcelHandle
public class CraftProcedureExportHandler  implements ExportHandler<CraftProcedureExportDTO> {
    @Resource
    private CraftService craftService;
    @Resource
    private CraftSearchHandler craftSearchHandler;
    @Resource
    private CraftTemplateSearchHandler craftTemplateSearchHandler;

    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        //此处的sheetNo会被覆盖，为了兼容一个文件多sheet导出
        WriteSheet sheet = EasyExcelFactory.writerSheet(0, "工艺工序").head(CraftProcedureExportDTO.class).build();
        context.setWriteSheet(sheet);
    }

    @Override
    public void beforePerPage(ExportContext ctx, DataExportParam param) {
        log.info("【工艺工序】开始查询第{}页", (long) Math.ceil(ctx.getSuccessCount() + ctx.getFailCount()) / ctx.getLimit());
    }

    @Override
    public void afterPerPage(List<CraftProcedureExportDTO> list, ExportContext ctx, DataExportParam param) {
        log.info("【工艺工序】已完成数量：{}", ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("【工艺工序】导出完成. {}", StringUtils.isNotBlank(context.getFailMessage())? context.getFailMessage() : "");
    }

    @Override
    public ExportPage<CraftProcedureExportDTO> exportData(int startPage, int limit, DataExportParam param) {
        CraftQueryExportDTO dto = (CraftQueryExportDTO) param.getParameters().get(QueryDTO.class.getName());
        dto.setCurrent(startPage);
        dto.setSize(limit);
        Page<CraftEntity> originPage = dto.getIsTemplate()? craftTemplateSearchHandler.getOriginPage(dto) : craftSearchHandler.getOriginPage(dto);
        List<CraftProcedureExportDTO> exports = craftService.getCraftProcedureExport(originPage.getRecords());
        // 传递
        HashMap<String, Object> parameters = new HashMap<>();
        parameters.put("craftProcedures", exports);
        param.setParameters(parameters);
        //
        ExportPage<CraftProcedureExportDTO> result = new ExportPage<>();
        result.setTotal((long) exports.size());
        result.setCurrent((long) startPage);
        result.setSize((long) limit);
        result.setRecords(exports);
        return result;
    }
}
