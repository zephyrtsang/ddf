package com.yelink.dfs.service.statement.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.defect.dto.DefectRecordQueryDTO;
import com.yelink.dfs.entity.defect.dto.StatementRecordExcelDTO;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfscommon.constant.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;

/**
 * 销售订单导出
 *
 * @author sunwu
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class RecordWorkOrderUnqualifiedExportHandler implements ExportHandler<StatementRecordExcelDTO> {

    private final RecordWorkOrderUnqualifiedService recordWorkOrderUnqualifiedService;
    private final CommonService commonService;
    /**
     * 导出数据最大不能超过100万行
     */
    public static final Long EXPORT_MAX_ROWS = 1000000L;


    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;

        Integer templateId = (Integer) param.getParameters().get("templateId");
        String templateSheetName = (String) param.getParameters().get("defectStatement");
        String cleanSheetNames = (String) param.getParameters().get("cleanSheetNames");
        String templateFileUrl = (String) param.getParameters().get("templateFileUrl");
        if (StringUtils.isNotBlank(templateFileUrl)) {
            // 模板文件是一个url地址
            commonService.initExcelContext(templateFileUrl, templateSheetName, cleanSheetNames, context, StatementRecordExcelDTO.class, null);
        } else {
            commonService.initExcelContext(templateId,templateSheetName, cleanSheetNames, context, StatementRecordExcelDTO.class, null);
        }
    }

    @Override
    public ExportPage<StatementRecordExcelDTO> exportData(int startPage, int limit, DataExportParam param) {
        String filterFieldValue = (String)param.getParameters().get(this.getClass().getName());
        DefectRecordQueryDTO selectDTO = StringUtils.isEmpty(filterFieldValue) ? new DefectRecordQueryDTO() : JSON.parseObject(filterFieldValue, DefectRecordQueryDTO.class);
        // 前端传的是用逗号拼接的字符串,这里要转一下
        if (CollectionUtils.isNotEmpty(selectDTO.getDefectType())) {
            selectDTO.setDefectType(Arrays.asList(selectDTO.getDefectType().get(0).split(Constants.SEP)));
        }
        selectDTO.setCurrent(startPage);
        selectDTO.setSize(limit);
        Page<RecordWorkOrderUnqualifiedEntity> page = recordWorkOrderUnqualifiedService.statementRecordList(selectDTO);
        List<RecordWorkOrderUnqualifiedEntity> records = page.getRecords();
        List<StatementRecordExcelDTO> exportList = JSONArray.parseArray(JSONObject.toJSONString(records), StatementRecordExcelDTO.class);

        ExportPage<StatementRecordExcelDTO> result = new ExportPage<>();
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
    public void afterPerPage(List<StatementRecordExcelDTO> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}", ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}", context.getFailMessage());
    }
}
