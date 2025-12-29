package com.yelink.dfs.controller.statement;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.model.ExcelTask;
import com.asyncexcel.springboot.ExcelService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.ReportFormConstant;
import com.yelink.dfs.constant.common.ModelUploadFileEnum;
import com.yelink.dfs.entity.code.dto.CodeRecordSelectDTO;
import com.yelink.dfs.entity.common.ModelUploadFileEntity;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.DeviceResumeSelectDTO;
import com.yelink.dfs.entity.device.vo.DeviceResumeVO;
import com.yelink.dfs.entity.reporter.dto.ReporterRecordDTO;
import com.yelink.dfs.entity.reporter.dto.ReporterRecordExportReq;
import com.yelink.dfs.entity.statement.dto.CodeRecordExportDTO;
import com.yelink.dfs.entity.statement.dto.CommRemindMessageDTO;
import com.yelink.dfs.entity.statement.dto.DeviceRunRecordExportDTO;
import com.yelink.dfs.entity.statement.dto.InputOutputStatementExportDTO;
import com.yelink.dfs.entity.statement.dto.InputOutputStatementListDTO;
import com.yelink.dfs.entity.statement.dto.InputOutputStatementSelectDTO;
import com.yelink.dfs.entity.statement.dto.ProcedureStatementExportDTO;
import com.yelink.dfs.entity.statement.dto.ProcedureStatementSelectDTO;
import com.yelink.dfs.entity.statement.dto.ProductFlowCodeRecordDTO;
import com.yelink.dfs.entity.statement.dto.ProductionDailyDTO;
import com.yelink.dfs.entity.statement.dto.ReporterRecordExcelDTO;
import com.yelink.dfs.entity.statement.dto.WorkOrderOverviewDTO;
import com.yelink.dfs.entity.statement.dto.WorkOrderTodayPlanSelectDTO;
import com.yelink.dfs.entity.statement.vo.ProcedureStatementVO;
import com.yelink.dfs.entity.statement.vo.WorkOrderDayPlanVO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsWorkOrderSelectDTO;
import com.yelink.dfs.provider.FastDfsClientService;
import com.yelink.dfs.service.common.ModelUploadFileService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.impl.statement.InputOutputStatementExportHandler;
import com.yelink.dfs.service.impl.statement.ProcedureProgressStatementExportHandler;
import com.yelink.dfs.service.impl.statement.ProductFlowCodeRecordExportHandler;
import com.yelink.dfs.service.statement.InputOutputStatementService;
import com.yelink.dfs.service.statement.ProcedureStatementService;
import com.yelink.dfs.service.statement.StatementService;
import com.yelink.dfs.service.statement.impl.DeviceRunRecordExportHandler;
import com.yelink.dfs.service.statement.impl.ReporterRecordExportV2Handler;
import com.yelink.dfs.service.statement.impl.WorkOrderDetailExportHandler;
import com.yelink.dfs.service.target.record.RecordDeviceResumeDailyService;
import com.yelink.dfs.utils.MD5Util;
import com.yelink.dfscommon.common.excel.BusinessCodeEnum;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ExcelExportFormEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.dto.dfs.ReporterRecordVO;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.ExcelTemplateImportUtil;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author Shawn
 * @description: 报表
 * @time 2021/5/21 15:49
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/statement")
public class StatementController extends BaseController {
    private final StatementService statementService;
    private final DeviceService deviceService;
    private final FastDfsClientService fastDfsClientService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final DailyExportThreadManager dailyExportThreadManager;
    private final ModelUploadFileService modelUploadFileService;
    private final ExcelService excelService;
    private final RecordDeviceResumeDailyService recordDeviceResumeDailyService;

    private final KafkaTemplate<String, String> kafkaTemplate;
    private ProcedureStatementService procedureStatementService;
    private InputOutputStatementService inputOutputStatementService;


    /**
     * 生产作业-生产看板-生产日计划
     */
    @PostMapping("/work/order/day/plan")
    public ResponseData workOrderDayPlan(@RequestBody WorkOrderTodayPlanSelectDTO selectDTO) {
        Assert.notNull(selectDTO.getTimeRange(), "时间段不能为空");
        Assert.notNull(selectDTO.getCurrent(), RespCodeEnum.PARAM_CURRENT_EXCEPTION.getMsgDes());
        Assert.notNull(selectDTO.getSize(), RespCodeEnum.PARAM_SIZE_EXCEPTION.getMsgDes());

        Page<WorkOrderDayPlanVO> pageData = statementService.workOrderDayPlan(selectDTO);
        return success(pageData);
    }

    /**
     * 生产报表-单品过站明细表
     */
    @PostMapping("/code/record/list")
    public ResponseData statementListCodeRecord(@RequestBody CodeRecordSelectDTO codeRecordSelectDTO) {
        Page<ProductFlowCodeRecordDTO> list = statementService.statementListCodeRecord(codeRecordSelectDTO);
        return success(list);
    }
    /**
     * 单品过站明细表导出：默认导出模板
     */
    @GetMapping("/code/record/default/export/template")
    public void codeRecordDefaultExportTemplate(HttpServletResponse response) throws IOException {
        CodeRecordSelectDTO selectDTO = new CodeRecordSelectDTO();
        selectDTO.setCurrentPage(1);
        selectDTO.setSize(10);
        Page<ProductFlowCodeRecordDTO> pageData = statementService.statementListCodeRecord(selectDTO);
        List<CodeRecordExportDTO> exportDTOs = pageData.getRecords().stream().map(CodeRecordExportDTO::convertToExportDTO).collect(Collectors.toList());
        EasyExcelUtil.export(response, "单品过站明细默认导出模板", "数据源", exportDTOs, CodeRecordExportDTO.class);
    }
    /**
     * 单品过站明细表导出：导出
     */
    @PostMapping("/code/record/syc/exports")
    public ResponseData statementListCodeRecord(@RequestBody CodeRecordSelectDTO selectDTO, @RequestParam(required = false) Integer templateId) {
        DataExportParam<CodeRecordSelectDTO> dataExportParam = new DataExportParam<>();
        dataExportParam.setExportFileName(BusinessCodeEnum.CODE_RECORD_DETAIL_REPORT.getCodeName());
        dataExportParam.setLimit(10000);
        dataExportParam.setBusinessCode(BusinessCodeEnum.CODE_RECORD_DETAIL_REPORT.name());
        dataExportParam.setCreateUserCode(getUsername());

        Map<String, Object> parameters = new HashMap<>();
        parameters.put(CodeRecordSelectDTO.class.getName(), selectDTO);
        parameters.put("templateId", templateId);
        parameters.put("templateSheetName", "数据源");
        parameters.put("cleanSheetNames", "数据源");
        dataExportParam.setParameters(parameters);
        Long taskId = excelService.doExport(dataExportParam, ProductFlowCodeRecordExportHandler.class);
        return ResponseData.success(taskId);
    }
    /**
     * 单品过站明细表导出:分页查询当前导出任务列表
     */
    @GetMapping("/code/record/export/task/page")
    public ResponseData codeRecordTaskPageRecord(@RequestParam(required = false, defaultValue = "20") Integer pageSize,
                                                 @RequestParam(required = false, defaultValue = "1") Integer currentPage) {
        ExcelTask excelTask = new ExcelTask();
        excelTask.setBusinessCode(BusinessCodeEnum.CODE_RECORD_DETAIL_REPORT.name());
        return success(excelService.listPage(excelTask, currentPage, pageSize));
    }
    /**
     * 查询导出进度:
     *  生产报表-单品过站明细表导出
     *  投入产出明细报表导出
     *  工序进度明细报表导出
     *  生产进度-生产工单总览导出
     *  生产记录-设备运行记录导出
     *  质量看板-不良项分布导出
     */
    @GetMapping("/export/task/{taskId}")
    public ResponseData exportExcel(@PathVariable Long taskId) {
        ExcelTask excelTask = new ExcelTask();
        excelTask.setId(taskId);
        IPage<ExcelTask> pageData = excelService.listPage(excelTask, 1, 1);
        List<ExcelTask> records = pageData.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            throw new ResponseException("没有查询到对应的导出任务详情");
        }
        return success(records.get(0));
    }

    /**
     * 生产进度-生产工单总览
     */
    @PostMapping("/work/order/list")
    public ResponseData statementListWorkOrder(@RequestBody MetricsWorkOrderSelectDTO selectDTO) {
        Assert.notNull(selectDTO.getCurrent(), RespCodeEnum.PARAM_CURRENT_EXCEPTION.getMsgDes());
        Assert.notNull(selectDTO.getSize(), RespCodeEnum.PARAM_SIZE_EXCEPTION.getMsgDes());
        Page<WorkOrderOverviewDTO> pageData = statementService.statementListWorkOrder(selectDTO);
        return success(pageData);
    }
    /**
     * 生产进度-生产工单总览导出：默认导出模板
     */
    @GetMapping("/work/order/list/default/export/template")
    public void workOrderDefaultExportTemplate(HttpServletResponse response) throws IOException {
        MetricsWorkOrderSelectDTO selectDTO = new MetricsWorkOrderSelectDTO();
        selectDTO.setCurrent(1);
        selectDTO.setSize(10);
        Page<WorkOrderOverviewDTO> pageData = statementService.statementListWorkOrder(selectDTO);
        EasyExcelUtil.export(response, "生产工单总览默认导出模板", "数据源", pageData.getRecords(), WorkOrderOverviewDTO.class);
    }
    /**
     * 生产进度-生产工单总览导出：导出
     */
    @PostMapping("/work/order/list/excel/export")
    public ResponseData export(@RequestParam(required = false) Integer templateId, @RequestBody MetricsWorkOrderSelectDTO selectDTO) {
        DataExportParam<MetricsWorkOrderSelectDTO> dataExportParam = new DataExportParam<>();
        dataExportParam.setExportFileName(BusinessCodeEnum.WORK_ORDER_OVERVIEW.getCodeName());
        dataExportParam.setLimit(10000);
        dataExportParam.setBusinessCode(BusinessCodeEnum.WORK_ORDER_OVERVIEW.name());
        dataExportParam.setCreateUserCode(getUsername());
        Map<String, Object> parameters = new HashMap<>();
        parameters.put(MetricsWorkOrderSelectDTO.class.getName(), selectDTO);
        parameters.put("cleanSheetNames", "数据源");
        parameters.put("templateId", templateId);
        parameters.put("workOrderDetail", "数据源");
        dataExportParam.setParameters(parameters);
        return ResponseData.success(excelService.doExport(dataExportParam, WorkOrderDetailExportHandler.class));
    }
    /**
     * 生产进度-生产工单总览导出:分页查询当前导出任务列表
     */
    @GetMapping("/work/order/list/task/page")
    public ResponseData taskPage(@RequestParam(required = false) Integer pageSize,
                                 @RequestParam(required = false) Integer currentPage) {
        ExcelTask excelTask = new ExcelTask();
        excelTask.setBusinessCode(BusinessCodeEnum.WORK_ORDER_OVERVIEW.name());
        return success(excelService.listPage(excelTask, currentPage, pageSize));
    }


    /**
     * 生产记录-设备运行记录
     */
    @PostMapping("/device/run/record")
    public ResponseData listDeviceRunRecord(@RequestBody DeviceResumeSelectDTO selectDTO) {
        Assert.notNull(selectDTO.getCurrent(), RespCodeEnum.PARAM_CURRENT_EXCEPTION.getMsgDes());
        Assert.notNull(selectDTO.getSize(), RespCodeEnum.PARAM_SIZE_EXCEPTION.getMsgDes());
        Page<DeviceResumeVO> pageData = recordDeviceResumeDailyService.getPage(selectDTO);
        return success(pageData);
    }
    /**
     * 生产记录-设备运行记录导出：默认导出模板
     */
    @GetMapping("/device/run/record/default/export/template")
    public void deviceRunRecordDefaultExportTemplate(HttpServletResponse response) throws IOException {
        DeviceResumeSelectDTO selectDTO = new DeviceResumeSelectDTO();
        selectDTO.setCurrent(1);
        selectDTO.setSize(10);
        Page<DeviceResumeVO> pageData = recordDeviceResumeDailyService.getPage(selectDTO);
        List<DeviceRunRecordExportDTO> exportList = pageData.getRecords().stream().map(DeviceRunRecordExportDTO::convertToExportDTO).collect(Collectors.toList());
        EasyExcelUtil.export(response, "设备运行记录默认导出模板", "数据源", exportList, DeviceRunRecordExportDTO.class);
    }
    /**
     * 生产记录-设备运行记录导出：导出
     */
    @PostMapping("/device/run/record/excel/export")
    public ResponseData deviceRunRecordExport(@RequestParam(required = false) Integer templateId, @RequestBody DeviceResumeSelectDTO selectDTO) {
        DataExportParam<DeviceResumeSelectDTO> dataExportParam = new DataExportParam<>();
        dataExportParam.setExportFileName(BusinessCodeEnum.DEVICE_RUN_RECORD.getCodeName());
        dataExportParam.setLimit(10000);
        dataExportParam.setBusinessCode(BusinessCodeEnum.DEVICE_RUN_RECORD.name());
        dataExportParam.setCreateUserCode(getUsername());
        Map<String, Object> parameters = new HashMap<>();
        parameters.put(DeviceResumeSelectDTO.class.getName(), selectDTO);
        parameters.put("cleanSheetNames", "数据源");
        parameters.put("templateId", templateId);
        parameters.put("deviceRunRecord", "数据源");
        dataExportParam.setParameters(parameters);
        return ResponseData.success(excelService.doExport(dataExportParam, DeviceRunRecordExportHandler.class));
    }
    /**
     * 生产记录-设备运行记录导出:分页查询当前导出任务列表
     */
    @GetMapping("/device/run/record/task/page")
    public ResponseData deviceRunRecordTaskPage(@RequestParam(required = false, defaultValue = "20") Integer pageSize,
                                                @RequestParam(required = false, defaultValue = "1") Integer currentPage) {
        ExcelTask excelTask = new ExcelTask();
        excelTask.setBusinessCode(BusinessCodeEnum.DEVICE_RUN_RECORD.name());
        return success(excelService.listPage(excelTask, currentPage, pageSize));
    }


    /**
     * 生产报表-生产报工明细表
     */
    @PostMapping("/reporter/get/list")
    public ResponseData statementListReporter(@RequestBody ReporterRecordDTO dto) {
        Page<ReporterRecordVO> page = statementService.statementListReporterRecord(dto);
        return success(page);
    }
    /**
     * 生产报工明细表导出：默认模板导出
     */
    @GetMapping("/reporter/record/default/export/template")
    public void reporterRecordDefaultExportTemplate(HttpServletResponse response) throws IOException {
        ReporterRecordDTO build = ReporterRecordDTO.builder().current(1).size(10).build();
        Page<ReporterRecordVO> page = statementService.statementListReporterRecord(build);
        List<ReporterRecordExcelDTO> exportDTOs = new ArrayList<>();
        for (ReporterRecordVO recordVO : page.getRecords()) {
            MaterialEntity materialEntity = BeanUtil.copyProperties(recordVO.getMaterialFields(), MaterialEntity.class);
            exportDTOs.add(ReporterRecordExcelDTO.convertToReporterRecordExportDTO(recordVO, materialEntity));
        }
//        EasyExcelUtil.export(response, "生产报工明细默认导出模板", "数据源", exportDTOs, ReporterRecordExcelDTO.class);
        EasyExcelUtil.export(response, "生产报工明细默认导出模板", "数据源", exportDTOs, ReporterRecordExcelDTO.class, ExcelExportFormEnum.WORK_ORDER_REPORT_LIST.getFullPathCode());
    }
    /**
     * 生产报工明细表导出：默认模板导出
     */
    @GetMapping("/reporter/record/download/list/export/template")
    public void reporterRecordDownloadListExportTemplate(HttpServletResponse response, Integer id) throws IOException {
        ReporterRecordDTO build = ReporterRecordDTO.builder().current(1).size(10).build();
        Page<ReporterRecordVO> page = statementService.statementListReporterRecord(build);
        List<ReporterRecordExcelDTO> exportDTOs = new ArrayList<>();
        for (ReporterRecordVO recordVO : page.getRecords()) {
            MaterialEntity materialEntity = BeanUtil.copyProperties(recordVO.getMaterialFields(), MaterialEntity.class);
            exportDTOs.add(ReporterRecordExcelDTO.convertToReporterRecordExportDTO(recordVO, materialEntity));
        }
        //获取模板文件
        ModelUploadFileEntity uploadFile = modelUploadFileService.getById(id);
        byte[] bytes = fastDfsClientService.getFileStream(uploadFile.getFileAddress());
        //下载模板
        EasyExcelUtil.writeToExcelTemplate(response, exportDTOs, "数据源", uploadFile.getFileName(), bytes, ReporterRecordExcelDTO.class, ExcelExportFormEnum.WORK_ORDER_REPORT_LIST.getFullPathCode());    }
    /**
     * 生产报工明细表导出：导出
     */
    @PostMapping("/reporter/record/excel/exports")
    public ResponseData export(@RequestParam(required = false) Integer templateId, @RequestBody ReporterRecordDTO dto) {
        if(templateId != null) {
            dto.setTemplateId(templateId);
        }
        Long aLong = statementService.exportTask(dto, getUsername());
        return ResponseData.success(aLong);
    }

    /**
     * 生产报工明细表导出：导出v2
     */
    @PostMapping("/reporter/record/excel/exports/v2")
    public ResponseData export(@RequestBody ReporterRecordExportReq dto) {
        DataExportParam<ReporterRecordDTO> dataExportParam = new DataExportParam<>();
        dataExportParam.setExportFileName(BusinessCodeEnum.REPORTER_RECORD.getCodeName());
        dataExportParam.setLimit(10000);
        dataExportParam.setBusinessCode(BusinessCodeEnum.REPORTER_RECORD.name());
        dataExportParam.setCreateUserCode(getUsername());
        Map<String, Object> parameters = new HashMap<>();
        parameters.put(ReporterRecordExportReq.class.getName(), dto);
        parameters.put("cleanSheetNames", "数据源");
        dataExportParam.setParameters(parameters);
        Long result = excelService.doExport(dataExportParam, ReporterRecordExportV2Handler.class);
        return ResponseData.success(result);
    }
    /**
     * 生产报工明细表导出:分页查询当前导出任务列表
     */
    @GetMapping("/report/record/export/task/page")
    public ResponseData taskPageRecord(@RequestParam(value = "pageSize", required = false, defaultValue = "20") Integer size,
                                 @RequestParam(value = "currentPage", required = false, defaultValue = "1") Integer current) {
        ExcelTask excelTask = new ExcelTask();
        excelTask.setBusinessCode(BusinessCodeEnum.REPORTER_RECORD.name());
        return success(excelService.listPage(excelTask, current, size));
    }

    /**
     * 工序进度明细
     */
    @PostMapping("/procedure/progress/get/list")
    public ResponseData getProcedureProgressList(@RequestBody ProcedureStatementSelectDTO selectDTO) {
        Assert.notNull(selectDTO.getCurrent(), RespCodeEnum.PARAM_CURRENT_EXCEPTION.getMsgDes());
        Assert.notNull(selectDTO.getSize(), RespCodeEnum.PARAM_SIZE_EXCEPTION.getMsgDes());
        Page<ProcedureStatementVO> data = procedureStatementService.getList(selectDTO);
        return ResponseData.success(data);
    }
    /**
     * 工序进度明细报表导出-下载默认导出模板
     */
    @GetMapping("/procedure/progress/default/export/template")
    public void procedureProgressDefaultExportTemplate(HttpServletResponse response) throws IOException {
        ProcedureStatementSelectDTO selectDTO = ProcedureStatementSelectDTO.builder().current(1).size(10).build();
        Page<ProcedureStatementVO> page = procedureStatementService.getList(selectDTO);
        List<ProcedureStatementExportDTO> list = page.getRecords().stream().map(ProcedureStatementExportDTO::convertToExportDTO).collect(Collectors.toList());
        EasyExcelUtil.export(response, "工序进度明细默认导出模板", "数据源", list, ProcedureStatementExportDTO.class);
    }
    /**
     * 工序进度明细报表导出 - 自定义模板上传
     */
    @PostMapping("/procedure/progress/upload/export/template")
    public ResponseData procedureProgressExportTemplate(MultipartFile file) throws IOException {
        EasyExcelUtil.isValidExcelFile(file);
        MultipartFile modifiedFile = new MockMultipartFile(
                file.getName(),
                file.getOriginalFilename(),
                file.getContentType(),
                EasyExcelUtil.clearAndConvertToBytes(file, "数据源"));
        modelUploadFileService.uploadReferencedFile(modifiedFile, ModelUploadFileEnum.PRODUCT_ORDER_PROCEDURE_PROGRESS.getCode(), getUsername());
        return ResponseData.success();
    }
    /**
     * 工序进度明细报表导出 - 自定义模板下载
     * 分页查询并填写数据源sheet的内容
     */
    @GetMapping("/procedure/progress/download/export/template")
    public void procedureProgressDownloadExportTemplate(HttpServletResponse response, Integer id) throws IOException {
        //获取最新的十条数据源
        ProcedureStatementSelectDTO selectDTO = ProcedureStatementSelectDTO.builder().current(1).size(10).build();
        Page<ProcedureStatementVO> page = procedureStatementService.getList(selectDTO);
        List<ProcedureStatementExportDTO> list = page.getRecords().stream().map(ProcedureStatementExportDTO::convertToExportDTO).collect(Collectors.toList());
        //获取模板文件
        ModelUploadFileEntity uploadFile = modelUploadFileService.getById(id);
        byte[] bytes = fastDfsClientService.getFileStream(uploadFile.getFileAddress());
        //下载模板
        EasyExcelUtil.writeToExcelTemplate(response, list, "数据源", uploadFile.getFileName(), bytes, ProcedureStatementExportDTO.class);
    }
    /**
     * 工序进度明细报表导出-异步
     */
    @PostMapping("/procedure/progress/syc/exports")
    public ResponseData procedureProgressSycExport(@RequestParam(required = false) Integer templateId,
                                                   @RequestBody ProcedureStatementSelectDTO selectDTO) {
        DataExportParam<ProcedureStatementSelectDTO> dataExportParam = new DataExportParam<>();
        dataExportParam.setExportFileName(BusinessCodeEnum.PRODUCT_ORDER_PROCEDURE_PROGRESS.getCodeName());
        dataExportParam.setLimit(10000);
        dataExportParam.setBusinessCode(BusinessCodeEnum.PRODUCT_ORDER_PROCEDURE_PROGRESS.name());
        dataExportParam.setCreateUserCode(getUsername());

        Map<String, Object> parameters = new HashMap<>();
        parameters.put(ProcedureStatementSelectDTO.class.getName(), selectDTO);
        parameters.put("templateId", templateId);
        parameters.put("procedureProgress", "数据源");
        parameters.put("cleanSheetNames", "数据源");
        dataExportParam.setParameters(parameters);
        Long taskId = excelService.doExport(dataExportParam, ProcedureProgressStatementExportHandler.class);
        return ResponseData.success(taskId);
    }
    /**
     * 工序进度明细报表导出-查看日志,分页查询当前导出任务列表
     */
    @GetMapping("/procedure/progress/export/task/page")
    public ResponseData procedureProgressTaskPage(@RequestParam(value = "pageSize", required = false, defaultValue = "1") Integer size,
                                                  @RequestParam(value = "currentPage", required = false, defaultValue = "20") Integer current) {
        ExcelTask excelTask = new ExcelTask();
        excelTask.setBusinessCode(BusinessCodeEnum.PRODUCT_ORDER_PROCEDURE_PROGRESS.name());
        return success(excelService.listPage(excelTask, current, size));
    }


    /**
     * 投入产出明细报表
     */
    @PostMapping("/input/output/get/list")
    public ResponseData getInputOutputStatementList(@RequestBody InputOutputStatementSelectDTO selectDTO) {
        Page<InputOutputStatementListDTO> page = inputOutputStatementService.getList(selectDTO);
        return ResponseData.success(page);
    }
    /**
     * 投入产出明细报表导出-下载默认导出模板
     */
    @GetMapping("/input/output/default/export/template")
    public void downloadInputOutputDefaultExportTemplate(HttpServletResponse response) throws IOException {
        InputOutputStatementSelectDTO selectDTO = InputOutputStatementSelectDTO.builder().current(1).size(10).build();
        Page<InputOutputStatementListDTO> page = inputOutputStatementService.getList(selectDTO);
        List<InputOutputStatementExportDTO> list = page.getRecords().stream().map(InputOutputStatementExportDTO::convertToExportDTO).collect(Collectors.toList());
        EasyExcelUtil.export(response, "投入产出明细默认导出模板", "数据源", list, InputOutputStatementExportDTO.class);
    }
    /**
     * 投入产出明细报表导出 - 自定义模板上传
     */
    @PostMapping("/input/output/upload/export/template")
    public ResponseData reportInputOutputExportTemplate(MultipartFile file) throws IOException {
        EasyExcelUtil.isValidExcelFile(file);
        MultipartFile modifiedFile = new MockMultipartFile(
                file.getName(),
                file.getOriginalFilename(),
                file.getContentType(),
                EasyExcelUtil.clearAndConvertToBytes(file, "数据源"));
        modelUploadFileService.uploadReferencedFile(modifiedFile, ModelUploadFileEnum.WORK_ORDER_INPUT_OUTPUT_DETAIL.getCode(), getUsername());
        return ResponseData.success();
    }
    /**
     * 投入产出明细报表导出 - 自定义模板下载
     * 分页查询并填写数据源sheet的内容
     */
    @GetMapping("/input/output/download/export/template")
    public void inputOutputDownloadExportTemplate(HttpServletResponse response, Integer id) throws IOException {
        //获取最新的十条数据源
        InputOutputStatementSelectDTO selectDTO = InputOutputStatementSelectDTO.builder().current(1).size(10).build();
        Page<InputOutputStatementListDTO> page = inputOutputStatementService.getList(selectDTO);
        List<InputOutputStatementExportDTO> list = page.getRecords().stream().map(InputOutputStatementExportDTO::convertToExportDTO).collect(Collectors.toList());
        //获取模板文件
        ModelUploadFileEntity uploadFile = modelUploadFileService.getById(id);
        byte[] bytes = fastDfsClientService.getFileStream(uploadFile.getFileAddress());
        //下载模板
        EasyExcelUtil.writeToExcelTemplate(response, list, "数据源", uploadFile.getFileName(), bytes, InputOutputStatementExportDTO.class);
    }
    /**
     * 投入产出明细报表导出-异步
     */
    @PostMapping("/input/output/syc/exports")
    public ResponseData inputOutputExport(@RequestParam(required = false) Integer templateId,
                                          @RequestBody InputOutputStatementSelectDTO selectDTO) {
        DataExportParam<InputOutputStatementSelectDTO> dataExportParam = new DataExportParam<>();
        dataExportParam.setExportFileName(BusinessCodeEnum.WORK_ORDER_INPUT_OUTPUT_DETAIL.getCodeName());
        dataExportParam.setLimit(10000);
        dataExportParam.setBusinessCode(BusinessCodeEnum.WORK_ORDER_INPUT_OUTPUT_DETAIL.name());
        dataExportParam.setCreateUserCode(getUsername());

        Map<String, Object> parameters = new HashMap<>();
        parameters.put(InputOutputStatementSelectDTO.class.getName(), selectDTO);
        parameters.put("templateId", templateId);
        parameters.put("inputOutputStatement", "数据源");
        parameters.put("cleanSheetNames", "数据源");
        dataExportParam.setParameters(parameters);
        Long taskId = excelService.doExport(dataExportParam, InputOutputStatementExportHandler.class);
        return ResponseData.success(taskId);
    }
    /**
     * 投入产出明细报表导出-查看日志,分页查询当前导出任务列表
     */
    @GetMapping("/input/output/export/task/page")
    public ResponseData inputOutputTaskPage(@RequestParam(value = "pageSize", required = false, defaultValue = "1") Integer size,
                                            @RequestParam(value = "currentPage", required = false, defaultValue = "20") Integer current) {
        ExcelTask excelTask = new ExcelTask();
        excelTask.setBusinessCode(BusinessCodeEnum.WORK_ORDER_INPUT_OUTPUT_DETAIL.name());
        return success(excelService.listPage(excelTask, current, size));
    }

    /**
     * ###########################至美生产日报#################
     *
     * @return
     */
    @GetMapping("/device/list")
    public ResponseData getDeviceList() {
        List<DeviceEntity> list = deviceService.list();
        return success(list);
    }

    // ================生产日报、产线统计指标============

    /**
     * 保存配置
     * @deprecated 2.18.1 以后废弃该功能
     */
    @Deprecated
    @PostMapping("/daily/config")
    public ResponseData saveConfig(@RequestBody String config) {
        return ResponseData.success(statementService.saveConfig(config));
    }

    /**
     * 获取配置
     * * @deprecated 2.18.1 以后废弃该功能
     */
    @Deprecated
    @GetMapping("/daily/config")
    public ResponseData getConfig() {
        ResponseData success = ResponseData.success();
        success.setData(statementService.getConfig());
        return success;
    }

    /**
     * 导出表单信息列表
     * @deprecated 功能生产日报导出可选择表单数据列表获取 2.18.1 以后废弃该功能
     */
    @Deprecated
    @GetMapping("/daily/list/form")
    public ResponseData listExportForm() {
        return ResponseData.success(statementService.listExportForm());
    }

    /**
     * 下载模板
     *
     * @param type 生产日报：1,产线统计指标：2
     * @deprecated 2.18.1 以后废弃该功能
     */
    @Deprecated
    @GetMapping("/daily/export/template")
    public void exportDailyTemplate(@RequestParam(value = "isDefault", defaultValue = "true") Boolean isDefault,
                                    @RequestParam(value = "type", defaultValue = "1") Integer type,
                                    HttpServletResponse response) throws IOException {
        statementService.exportTemplate(isDefault, type, response);
    }

    /**
     * 用户自己上传生产日报模板
     *
     * @param type 生产日报：1,产线统计指标：2
     *  @deprecated 2.18.1 以后废弃该功能
     */
    @Deprecated
    @PostMapping("/daily/upload/template")
    public ResponseData uploadDailyTemplate(@RequestParam(value = "type", defaultValue = "1") Integer type,
                                            MultipartFile file) {
        statementService.uploadTemplate(type, file);
        return ResponseData.success(true);
    }

    /**
     * 导出日报,选择性包含11个表单
     * @deprecated 2.18.1 以后废弃该功能
     */
    @Deprecated
    @PostMapping("/daily/export")
    public ResponseData dailyExport(@RequestBody ProductionDailyDTO productionDailyDTO) {
        // 从fast dfs获取用户自己上传的日报模板
        String fileUrl = fastDfsClientService.getUrlByFileCode(ReportFormConstant.PRODUCTION_DAILY_TEMPLATE);
        if (StringUtils.isBlank(fileUrl)) {
            log.error("用户未上传生产日志模板,请先上传");
            throw new ResponseException("用户未上传生产日志模板,请先上传");
        }
        // 清除没有被删除的临时存储的文件
        dailyExportThreadManager.deleteDumpDailyTemplate();

        // 转储日报模板到服务器,用于异步查询数据插入
        String temFilePath = dailyExportThreadManager.dumpDailyTemplate(fileUrl);
        // 异步查询数据插入Excel操作
        dailyExportThreadManager.exportDaily(productionDailyDTO, temFilePath);

        // 初始化进度设置 开始设置进度为 0
        ImportProgressDTO exportProgress = ImportProgressDTO.builder()
                .progress(0.0)
                .executionStatus(false)
                .build();
        redisTemplate.opsForValue().set(RedisKeyPrefix.PRODUCTION_DAILY_PROGRESS + ":" + temFilePath, exportProgress, 1, TimeUnit.HOURS);
        ResponseData responseData = ResponseData.success();
        responseData.setData(temFilePath);
        return responseData;
    }


    /**
     *
     * @param temFilePath
     * @param response
     * @throws IOException
     * @deprecated 2.18.1 以后废弃该功能
     */
    @Deprecated
    @GetMapping("/get/daily/export")
    public void getDailyExport(@RequestParam("code") String temFilePath, HttpServletResponse response) throws IOException {
        // 获取异步查询后保存到fast dfs的那个临时Excel文件
        String fileUrl = fastDfsClientService.getUrlByFileCode(temFilePath);
        try {
            if (StringUtils.isEmpty(fileUrl)) {
                log.error("导出文件不存在");
                throw new ResponseException("导出文件不存在");
            }
            byte[] fileByteBuffer = fastDfsClientService.getFileStream(fileUrl);
            // 最后返回
            ExcelTemplateImportUtil.responseToClient(response, fileByteBuffer, "日报表" + Constant.XLSX);
        } finally {
            // 最后需要将临时文件删除
            fastDfsClientService.deleteFile(fileUrl);
        }
    }

    /**
     * 导出日报-终止导出
     * @deprecated 2.18.1 以后废弃该功能
     */
    @Deprecated
    @GetMapping("/daily/stopExport")
    public ResponseData stopDailyExport(@RequestParam("code") String temFilePath) {
        CommRemindMessageDTO remindMassageDTO = CommRemindMessageDTO.builder()
                .type(CommRemindMessageDTO.RemindMessageType.STOP_DAILY_EXPORT)
                .message(MD5Util.getMD5(temFilePath))
                .build();
        // 终止日报导出
        // 双机环境
        kafkaTemplate.send(Constants.FORWARD_REMIND_MESSAGE_TOPIC, JSON.toJSONString(remindMassageDTO));
        return ResponseData.success(true);
    }

    /**
     * 导出日报-获取导出进度
     * @deprecated 2.18.1 以后废弃该功能
     */
    @Deprecated
    @GetMapping("/daily/get/exportProgress")
    public ResponseData getExportProgress(@RequestParam("code") String temFilePath) {
        ImportProgressDTO currentProgress = dailyExportThreadManager.getCurrentProgress(temFilePath);
        if (currentProgress != null && currentProgress.getExecutionStatus()) {
            // 防止上一次的导出的进度遗留, 如果导出已完成,删除进度
            redisTemplate.delete(RedisKeyPrefix.PRODUCTION_DAILY_PROGRESS + ":" + temFilePath);
        }
        return ResponseData.success(currentProgress);
    }

    /**
     * 产线统计指标导出
     * @deprecated 2.18.1 以后废弃该功能
     */
    @Deprecated
    @GetMapping("/line/export")
    public void exportRecordList(@RequestParam(value = "yearAndMonth", required = false) String yearAndMonth,
                                 HttpServletResponse response) {
        if (StringUtils.isBlank(yearAndMonth)) {
            yearAndMonth = DateUtil.format(new Date(), DateUtil.MONTH_FORMAT);
        }
        // 从fast dfs获取用户自己上传的产线统计指标
        String fileUrl = fastDfsClientService.getUrlByFileCode(ReportFormConstant.PRODUCTION_STATISTICS_INDICATOR_TEMPLATE);
        if (StringUtils.isBlank(fileUrl)) {
            log.error("用户未上传生产统计指标模板,请先上传");
            throw new ResponseException("用户未上传生产统计指标模板,请先上传");
        }
        dailyExportThreadManager.exportLine(yearAndMonth, fileUrl, response);
        dailyExportThreadManager.lineExportJoin();
    }

    /**
     * 产线统计指标-终止导出
     * @deprecated 2.18.1 以后废弃该功能
     */
    @Deprecated
    @GetMapping("/line/stopExport")
    public ResponseData stopLineExport() {
        CommRemindMessageDTO remindMassageDTO = CommRemindMessageDTO.builder()
                .type(CommRemindMessageDTO.RemindMessageType.STOP_LINE_EXPORT)
                .build();
        // 终止导出
        kafkaTemplate.send(Constants.FORWARD_REMIND_MESSAGE_TOPIC, JSON.toJSONString(remindMassageDTO));
        return ResponseData.success(true);
    }
}

