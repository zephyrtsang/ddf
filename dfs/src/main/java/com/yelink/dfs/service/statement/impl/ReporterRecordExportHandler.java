package com.yelink.dfs.service.statement.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.reporter.dto.ReporterRecordDTO;
import com.yelink.dfscommon.dto.dfs.ReporterRecordVO;
import com.yelink.dfs.entity.statement.dto.ReporterRecordExcelDTO;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.statement.StatementService;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 生产报工记录导出
 *
 * @author sunwu
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class ReporterRecordExportHandler implements ExportHandler<ReporterRecordExcelDTO> {

    private final StatementService statementService;
    private final CommonService commonService;

    /**
     * 导出数据最大不能超过100万行
     */
    public static final Long EXPORT_MAX_ROWS = 1000000L;


    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;

        Integer templateId = (Integer) param.getParameters().get("templateId");
        String templateSheetName = (String) param.getParameters().get("reporterRecord");
        String cleanSheetNames = (String) param.getParameters().get("cleanSheetNames");
        String templateFileUrl = (String) param.getParameters().get("templateFileUrl");
        if (StringUtils.isNotBlank(templateFileUrl)) {
            // 模板文件是一个url地址
            commonService.initExcelContext(templateFileUrl, templateSheetName, cleanSheetNames, context, ReporterRecordExcelDTO.class, null);
        } else {
            commonService.initExcelContext(templateId,templateSheetName, cleanSheetNames, context, ReporterRecordExcelDTO.class, null);
        }
    }

    @Override
    public ExportPage<ReporterRecordExcelDTO> exportData(int startPage, int limit,DataExportParam param) {
        // 需要兼容列表导出、报表管理的导出
        ReporterRecordDTO selectDTO = (ReporterRecordDTO) param.getParameters().get(ReporterRecordDTO.class.getName());
        if (Objects.isNull(selectDTO)) {
            String filterFieldValue = (String)param.getParameters().get(this.getClass().getName());
            selectDTO = StringUtils.isEmpty(filterFieldValue) ? ReporterRecordDTO.builder().build() : JSON.parseObject(filterFieldValue, ReporterRecordDTO.class);
        }
        selectDTO.setCurrent(startPage);
        selectDTO.setSize(limit);
        Page<ReporterRecordVO> page = statementService.statementListReporterRecord(selectDTO);
        List<ReporterRecordExcelDTO> exportList = new ArrayList<>();
        for (ReporterRecordVO recordVO : page.getRecords()) {
            MaterialEntity materialEntity = Objects.isNull(recordVO.getMaterialFields()) ? new MaterialEntity() : BeanUtil.copyProperties(recordVO.getMaterialFields(), MaterialEntity.class);
            exportList.add(ReporterRecordExcelDTO.convertToReporterRecordExportDTO(recordVO, materialEntity));
        }

        ExportPage<ReporterRecordExcelDTO> result = new ExportPage<>();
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
    public void afterPerPage(List<ReporterRecordExcelDTO> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}",ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}",context.getFailMessage());
    }
}
