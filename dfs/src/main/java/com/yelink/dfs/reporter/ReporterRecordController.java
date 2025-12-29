package com.yelink.dfs.reporter;

import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.model.ExcelTask;
import com.asyncexcel.springboot.ExcelService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.Constant;
import com.yelink.oplog.constant.OperationType;
import com.yelink.dfs.entity.common.ModelUploadFileEntity;
import com.yelink.dfs.entity.reporter.dto.CodeReportExcelDTO;
import com.yelink.dfs.entity.reporter.dto.ReporterRecordDTO;
import com.yelink.dfs.entity.reporter.dto.ReporterRecordExportReq;
import com.yelink.dfs.entity.reporter.dto.ReporterRecordPrintSelectDTO;
import com.yelink.dfs.entity.reporter.excel.ReporterRecordExcelVO;
import com.yelink.dfs.filter.search.impl.CodeReportRecordSearchHandler;
import com.yelink.dfs.open.v2.code.dto.CodeReportExportReq;
import com.yelink.dfs.open.v2.order.vo.CodeReportVO;
import com.yelink.dfs.provider.FastDfsClientService;
import com.yelink.dfs.service.common.ModelUploadFileService;
import com.yelink.dfs.service.impl.code.CodeReportExportHandler;
import com.yelink.dfs.service.target.record.ReportLineService;
import com.yelink.dfs.utils.ExcelTemplateExportUtils;
// import com.yelink.dfscommon.annotation.OperLog;
import com.yelink.oplog.annotation.OpLog;
import com.yelink.dfscommon.common.excel.BusinessCodeEnum;
import com.yelink.dfscommon.common.unit.UnitUtil;
import com.yelink.dfscommon.common.unit.config.UnitFormatMethod;
import com.yelink.dfscommon.constant.ExcelExportFormEnum;
import com.yelink.dfscommon.dto.dfs.ReporterRecordVO;
import com.yelink.dfscommon.entity.dfs.barcode.PrintDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.domain.WebPageResult;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 报工记录
 *
 * @author liangyurong
 * @date 2022-08-22
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/reporter")
public class ReporterRecordController extends BaseController {

    private ReportLineService reportLineService;
    private ModelUploadFileService modelUploadFileService;
    private FastDfsClientService fastDfsClientService;
    private ExcelService excelService;
    private CodeReportRecordSearchHandler codeReportRecordSearchHandler;

    /**
     * 生产工单的报工记录查询
     *
     * @param dto 报工记录-请求DTO
     * @return
     */
    @PostMapping("/get/list")
    @UnitFormatMethod(value = UnitFormatMethod.MethodType.RESPONSE)
    public ResponseData getList(@RequestBody ReporterRecordDTO dto) {
        Page<ReporterRecordVO> result = reportLineService.getReporterRecord(dto);
        return success(result);
    }

    /**
     * 获取生产工单的产线数量报工表的所有上报方式
     *
     * @return
     */
    @GetMapping("/all/type")
    public ResponseData getAllType() {
        return success(reportLineService.getAllReportType());
    }

    /**
     * 生产工单的报工记录导出
     *
     * @param dto      导出条件
     * @param response
     */
    @PostMapping("/export")
    public void getDailyExport(@RequestBody ReporterRecordDTO dto, HttpServletResponse response) {
        if (dto != null) {
            dto.setCurrent(null);
            dto.setSize(null);
        }
        Page<ReporterRecordVO> result = reportLineService.getReporterRecord(dto);
        List<ReporterRecordVO> data = result.getRecords();
        UnitUtil.formatObj(data);
        reportLineService.exportData(data, response);
    }

    /**
     * 生产工单--报工记录默认导出模板
     */
    @GetMapping("/default/export/template")
    public void downloadSaleOrderDefaultExportTemplate(HttpServletResponse response) {
        String fileName = "生产工单报工记录默认导出模板" + Constant.XLSX;
        ExcelTemplateExportUtils.downloadDefaultExportTemplate(response, fileName, ReporterRecordExcelVO.class);
    }

    /**
     * 生产工单--报工记录导出
     * 新版导出查看com.yelink.dfs.controller.statement.StatementController#export
     */
    @Deprecated
    @PostMapping("/excel/exports")
    public void export(@RequestBody ReporterRecordExportReq dto, HttpServletResponse response) {
        Integer templateId = dto.getTemplateId();
        List<ReporterRecordExcelVO> data = reportLineService.getReporterRecordV2(dto);
        // 封装成DTO
        UnitUtil.formatObj(data);
        if (Objects.isNull(templateId)) {
            // 按默认模板下载
            ExcelTemplateExportUtils.downloadDefaultExportData(response, "生产工单报工记录" + Constant.XLSX, ReporterRecordExcelVO.class, data);
        } else {
            // 按模板下载
            ModelUploadFileEntity uploadFile = modelUploadFileService.getById(templateId);
            byte[] bytes = fastDfsClientService.getFileStream(uploadFile.getFileAddress());
            ExcelTemplateExportUtils.downloadExportData(response, new ByteArrayInputStream(bytes), uploadFile.getFileName(), ReporterRecordExcelVO.class, data);
        }
    }

    /**
     * 报工标签打印
     *
     * @param selectDTO 查询条件
     * @return
     */
    // @OperLog(module = "报工标签", type = OperationType.PRINT, desc = "打印了生产工单号为#{printCodes}的报工标签")
    @OpLog(module = "报工标签", opType = OperationType.PRINT, objectType = "报工标签", detail = "打印了生产工单号为#{printCodes}的报工标签")
    @PostMapping("/print")
    public ResponseData print(@RequestBody ReporterRecordPrintSelectDTO selectDTO) {
        log.info("{}调用了打印接口：{}", getUsername(), JacksonUtil.toJSONString(selectDTO));
        PrintDTO print = reportLineService.print(selectDTO);
        return success(print);
    }

    /**
     * 下载默认模板
     * 查询最新的10条质检记录，导出数据源excel
     */
    @GetMapping("/code/record/default/export/template")
    public void downloadDefectRecordDefaultExportTemplate(HttpServletResponse response) throws IOException {
        QueryDTO selectDTO = new QueryDTO();
        selectDTO.setCurrent(1);
        selectDTO.setSize(10);
        selectDTO.setQueryAddition(List.of("workOrderEntity", "materialFields"));
        WebPageResult<CodeReportVO> page = codeReportRecordSearchHandler.doWebSearchRead(selectDTO);
        List<CodeReportExcelDTO> list = codeReportRecordSearchHandler.convertToExportDTO(page.getRecords());
        EasyExcelUtil.export(response, "扫码报工记录默认导出模板", "数据源", list, CodeReportExcelDTO.class, ExcelExportFormEnum.CODE_REPORT_LIST.getFullPathCode());
    }

    /**
     * 异步导出
     *
     * @param dto
     * @return
     */
    @PostMapping("/code/record/syc/export")
    public ResponseData exportExcel(@RequestBody CodeReportExportReq dto) {
        DataExportParam<CodeReportExportReq> dataExportParam = new DataExportParam<>();
        dataExportParam.setExportFileName(BusinessCodeEnum.CODE_REPORT_LIST.getCodeName());
        dataExportParam.setBusinessCode(BusinessCodeEnum.CODE_REPORT_LIST.name());
        dataExportParam.setLimit(10000);
        dataExportParam.setCreateUserCode(getUsername());
        dto.setTemplateSheetName("数据源");
        Map<String, Object> parameters = new HashMap<>(8);
        parameters.put(CodeReportExportReq.class.getName(), dto);
        parameters.put("cleanSheetNames", "数据源");
        dataExportParam.setParameters(parameters);
        Long result = excelService.doExport(dataExportParam, CodeReportExportHandler.class);
        return success(result);
    }

    /**
     * 分页查询当前导出任务列表
     *
     * @param pageSize
     * @param currentPage
     * @return
     */
    @GetMapping("/code/record/export/task/page")
    public ResponseData exportExcel(@RequestParam(required = false, defaultValue = "20") Integer pageSize,
                                    @RequestParam(required = false, defaultValue = "1") Integer currentPage) {
        ExcelTask excelTask = new ExcelTask();
        excelTask.setBusinessCode(BusinessCodeEnum.CODE_REPORT_LIST.name());
        return success(excelService.listPage(excelTask, currentPage, pageSize));
    }

    /**
     * 查询导出进度
     *
     * @return
     */
    @GetMapping("/code/record/export/task/{taskId}")
    public ResponseData exportExcel(@PathVariable Long taskId) {
        ExcelTask excelTask = new ExcelTask();
        excelTask.setId(taskId);
        IPage<ExcelTask> excelTaskIPage = excelService.listPage(excelTask, 1, 1);
        List<ExcelTask> records = excelTaskIPage.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            log.info("任务id错误");
            return fail();
        }
        return success(records.get(0));
    }

}

