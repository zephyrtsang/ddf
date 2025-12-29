package com.yelink.dfs.service.impl.code;

import com.alibaba.fastjson.JSON;
import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordEntity;
import com.yelink.dfs.entity.code.dto.CodeRecordSelectDTO;
import com.yelink.dfs.entity.code.dto.ProductFlowCodeRecordExportDTO;
import com.yelink.dfs.service.code.ProductFlowCodeRecordService;
import com.yelink.dfs.service.common.CommonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 过站记录导出
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class FlowCodeRecordExportHandler implements ExportHandler<ProductFlowCodeRecordExportDTO> {

    private final ProductFlowCodeRecordService productFlowCodeRecordService;
    private final CommonService commonService;

    /**
     * 导出数据最大不能超过100万行
     */
    public static final Long EXPORT_MAX_ROWS = 1000000L;


    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        String cleanSheetNames = (String) param.getParameters().get("cleanSheetNames");
        Integer templateId = (Integer) param.getParameters().get("templateId");
        String templateSheetName = (String) param.getParameters().get("flowCodeRecord");
        String templateFileUrl = (String) param.getParameters().get("templateFileUrl");
        if (StringUtils.isNotBlank(templateFileUrl)) {
            // 模板文件是一个url地址
            commonService.initExcelContext(templateFileUrl, templateSheetName, cleanSheetNames, context, ProductFlowCodeRecordExportDTO.class, null);
        } else {
            commonService.initExcelContext(templateId,templateSheetName, cleanSheetNames, context, ProductFlowCodeRecordExportDTO.class, null);
        }
    }

    @Override
    public ExportPage<ProductFlowCodeRecordExportDTO> exportData(int startPage, int limit,DataExportParam param) {
        // 需要兼容列表导出、报表管理的导出
        CodeRecordSelectDTO selectDTO = (CodeRecordSelectDTO) param.getParameters().get(CodeRecordSelectDTO.class.getName());
        if (Objects.isNull(selectDTO)) {
            String filterFieldValue = (String)param.getParameters().get(this.getClass().getName());
            selectDTO = StringUtils.isEmpty(filterFieldValue) ? new CodeRecordSelectDTO() : JSON.parseObject(filterFieldValue, CodeRecordSelectDTO.class);
        }
        selectDTO.setCurrent(startPage);
        selectDTO.setSize(limit);

        Page<ProductFlowCodeRecordEntity> page = productFlowCodeRecordService.list(selectDTO);
        List<ProductFlowCodeRecordExportDTO> list = page.getRecords().stream().map(ProductFlowCodeRecordExportDTO::convertTo).collect(Collectors.toList());

        ExportPage<ProductFlowCodeRecordExportDTO> result = new ExportPage<>();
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
    public void afterPerPage(List<ProductFlowCodeRecordExportDTO> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}",ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}",context.getFailMessage());
    }
}
