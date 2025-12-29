package com.yelink.dfs.controller.product;

import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.yelink.dfs.entity.product.dto.ProcedureInspectRecordExportDTO;
import com.yelink.dfs.entity.product.dto.ProcedureInspectRecordExportReq;
import com.yelink.dfs.filter.search.impl.ProcedureInspectRecordSearchHandler;
import com.yelink.dfs.open.v2.procedure.vo.ProcedureInspectRecordVO;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.filter.domain.WebPageResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * 工序检验记录列表数据导出
 *
 * @author Chensn
 * @Date 2023/7/5 11:18
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class ProcedureInspectRecordListExportHandler implements ExportHandler<ProcedureInspectRecordExportDTO> {

    private final CommonService commonService;
    private final ProcedureInspectRecordSearchHandler procedureInspectRecordSearchHandler;

    /**
     * 导出数据最大不能超过100万行
     */
    public static final long EXPORT_MAX_ROWS = 1000000;

    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        ProcedureInspectRecordExportReq selectDTO = (ProcedureInspectRecordExportReq) param.getParameters().get(ProcedureInspectRecordExportReq.class.getName());
        String cleanSheetNames = (String) param.getParameters().get("cleanSheetNames");
        commonService.initExcelContext(selectDTO.getTemplateId(), selectDTO.getTemplateSheetName(), cleanSheetNames, context, ProcedureInspectRecordExportDTO.class, null);
    }


    @Override
    public ExportPage<ProcedureInspectRecordExportDTO> exportData(int startPage, int limit, DataExportParam param) {
        ProcedureInspectRecordExportReq queryDTO = (ProcedureInspectRecordExportReq) param.getParameters().get(ProcedureInspectRecordExportReq.class.getName());

        // 设置分页参数
        queryDTO.setCurrent(startPage);
        queryDTO.setSize(limit);
        WebPageResult<ProcedureInspectRecordVO> page = procedureInspectRecordSearchHandler.webSearchRead(queryDTO);

        List<ProcedureInspectRecordExportDTO> list = convertToExportDTO(page.getRecords());
        ExportPage<ProcedureInspectRecordExportDTO> result = new ExportPage<>();
        result.setTotal(Math.min(page.getTotal(), EXPORT_MAX_ROWS));
        result.setCurrent((long) startPage);
        result.setSize((long) limit);
        result.setRecords(list);
        return result;
    }

    private List<ProcedureInspectRecordExportDTO> convertToExportDTO(List<ProcedureInspectRecordVO> records) {
        if (CollectionUtils.isEmpty(records)) {
            return new ArrayList<>();
        }
        List<ProcedureInspectRecordExportDTO> exportDTOS = records.stream().map(o ->
                ProcedureInspectRecordExportDTO.builder()
                        .recordCode(o.getRecordCode())
                        .flowCode(o.getFlowCode())
                        .workOrderNumber(o.getWorkOrderNumber())
                        .workCenterName(Objects.isNull(o.getWorkOrderEntity()) ? null : o.getWorkOrderEntity().getWorkCenterName())
                        .productionBasicUnitName(o.getProductionBasicUnitName())
                        .relevanceResourceName(Objects.isNull(o.getWorkOrderEntity()) ? null : o.getWorkOrderEntity().getRelevanceResourceName())
                        .procedureName(o.getProcedureName())
                        .inspectionName(Objects.isNull(o.getInspectionEntity()) ? null : o.getInspectionEntity().getInspectionName())
                        .inspectionStandard(Objects.isNull(o.getInspectionEntity()) ? null : o.getInspectionEntity().getInspectionStandard())
                        .comparatorName(Objects.isNull(o.getInspectionEntity()) ? null : o.getInspectionEntity().getComparatorName())
                        .standardValue(Objects.isNull(o.getInspectionEntity()) ? null : o.getInspectionEntity().getStandardValue())
                        .upperLimit(Objects.isNull(o.getInspectionEntity()) ? null : o.getInspectionEntity().getUpperLimit())
                        .downLimit(Objects.isNull(o.getInspectionEntity()) ? null : o.getInspectionEntity().getDownLimit())
                        .groupCode(Objects.isNull(o.getInspectionEntity()) ? null : o.getInspectionEntity().getGroupCode())
                        .groupName(Objects.isNull(o.getInspectionEntity()) ? null : o.getInspectionEntity().getGroupName())
                        .inspectValue(o.getInspectValue())
                        .sampleNumber(o.getSampleNumber())
                        .materialCode(o.getMaterialCode())
                        .materialName(Objects.isNull(o.getMaterialFields()) ? null : o.getMaterialFields().getName())
                        .materialStandard(o.getMaterialFields().getStandard())
                        .productOrderNumber(Objects.isNull(o.getWorkOrderEntity()) ? null : o.getWorkOrderEntity().getProductOrderNumber())
                        .saleOrderNumber(Objects.isNull(o.getWorkOrderEntity()) ? null : o.getWorkOrderEntity().getSaleOrderNumber())
                        .customerCode(Objects.isNull(o.getWorkOrderEntity()) ? null : o.getWorkOrderEntity().getCustomerCode())
                        .customerName(Objects.isNull(o.getWorkOrderEntity()) ? null : o.getWorkOrderEntity().getCustomerName())
                        .reporterName(o.getReporterName())
                        .reportTime(DateUtil.format(o.getReportTime(), DateUtil.DATETIME_FORMAT))
                        .build()
        ).collect(Collectors.toList());
        return exportDTOS;
    }


    @Override
    public void beforePerPage(ExportContext ctx, DataExportParam param) {
        log.info("开始查询第{}页", (long) Math.ceil(ctx.getSuccessCount() + ctx.getFailCount()) / ctx.getLimit());
    }

    @Override
    public void afterPerPage(List<ProcedureInspectRecordExportDTO> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}", ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}", context.getFailMessage());
    }
}
