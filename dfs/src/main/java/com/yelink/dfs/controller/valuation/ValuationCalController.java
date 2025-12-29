package com.yelink.dfs.controller.valuation;

import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.model.ExcelTask;
import com.asyncexcel.springboot.ExcelService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.common.ModelUploadFileEnum;
import com.yelink.dfs.constant.valuation.ValuationCalStateEnum;
import com.yelink.dfs.entity.common.ModelUploadFileEntity;
import com.yelink.dfs.entity.valuation.dto.ValuationCalAuditDTO;
import com.yelink.dfs.entity.valuation.dto.ValuationCalManualDTO;
import com.yelink.dfs.entity.valuation.dto.ValuationCalReportSelectDTO;
import com.yelink.dfs.entity.valuation.dto.ValuationCalSelectDTO;
import com.yelink.dfs.entity.valuation.dto.ValuationManualReportAddDTO;
import com.yelink.dfs.entity.valuation.dto.ValuationManualReportEditDTO;
import com.yelink.dfs.entity.valuation.vo.ValuationCalVO;
import com.yelink.dfs.entity.valuation.vo.ValuationReportUserVO;
import com.yelink.dfs.entity.valuation.vo.ValuationReportWorkCenterVO;
import com.yelink.dfs.provider.FastDfsClientService;
import com.yelink.dfs.service.common.ModelUploadFileService;
import com.yelink.dfs.service.impl.valuation.ValuationCalExportHandler;
import com.yelink.dfs.service.impl.valuation.ValuationCalReportUserExportHandler;
import com.yelink.dfs.service.impl.valuation.ValuationCalReportWorkCenterExportHandler;
import com.yelink.dfs.service.valuation.ValuationCalService;
import com.yelink.dfs.service.valuation.ValuationConfigService;
import com.yelink.dfscommon.common.excel.BusinessCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.CommonType;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.oplog.annotation.OpLog;
import com.yelink.oplog.constant.OperationType;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author idea
 */
@Slf4j
@RestController
@RequestMapping("/valuation/cal")
public class ValuationCalController extends BaseController {

    @Resource
    private ValuationCalService valuationCalService;
    @Resource
    private ModelUploadFileService modelUploadFileService;
    @Resource
    private FastDfsClientService fastDfsClientService;
    @Resource
    private ExcelService excelService;

    @GetMapping("/state/list")
    public ResponseData stateList() {
        return ResponseData.success(CommonType.covertToList(ValuationCalStateEnum.class));
    }

    /**
     * 手动计算
     */
    @PostMapping("/manual-cal")
    public ResponseData manualCal(@RequestBody @Validated ValuationCalManualDTO dto){
        List<Date> recordDates = new ArrayList<>();
        Date startTime = dto.getStartTime();
        Date endTime = dto.getEndTime();
        while (startTime.before(endTime) || startTime.equals(endTime)) {
            Date tmp = DateUtil.addDate(startTime, 1);
            recordDates.add(startTime);
            startTime = tmp;
        }
        valuationCalService.calTask(recordDates);
        return ResponseData.success();
    }

    /**
     * 审核工资
     */
    @PostMapping("/audit")
    public ResponseData audit(@RequestBody @Validated List<ValuationCalAuditDTO> dtoList){
        // 在主线程中获取请求上下文（用于异步方法中记录操作日志）
        com.yelink.oplog.context.RequestContextHelper.RequestContext context =
                com.yelink.oplog.context.RequestContextHelper.getCurrentContext();
        valuationCalService.audit(dtoList, context);
        return ResponseData.success();
    }

    /**
     * 工资计算分页
     * 工资明细
     */
    @GetMapping("/page")
    public ResponseData page(ValuationCalSelectDTO dto){

        Page<ValuationCalVO> page = valuationCalService.getPage(dto);
        return ResponseData.success(page);
    }
    /**
     * 工资明细导出 - 下载默认模板
     */
    @GetMapping("/default/export/template")
    public void defaultExportTemplate(HttpServletResponse response) throws IOException {
        ValuationCalSelectDTO selectDTO = new ValuationCalSelectDTO();
        selectDTO.setCurrent(1);
        selectDTO.setSize(10);
        Page<ValuationCalVO> page = valuationCalService.getPage(selectDTO);
        EasyExcelUtil.export(response, "工资明细默认导出模板", "数据源", page.getRecords(), ValuationCalVO.class);
    }
    /**
     * 工资明细导出 - 自定义模板上传
     */
    @PostMapping("/upload/export/template")
    public ResponseData uploadListExportTemplate(MultipartFile file) throws IOException {
        EasyExcelUtil.isValidExcelFile(file);
        MultipartFile modifiedFile = new MockMultipartFile(
                file.getName(),
                file.getOriginalFilename(),
                file.getContentType(),
                EasyExcelUtil.clearAndConvertToBytes(file, "数据源"));
        modelUploadFileService.uploadReferencedFile(modifiedFile, ModelUploadFileEnum.SALARY_DETAIL_REPORT.getCode(), getUsername());
        return ResponseData.success();
    }
    /**
     * 工资明细导出 - 自定义模板下载
     */
    @GetMapping("/download/export/template")
    public void downloadExportTemplate(HttpServletResponse response, Integer id) throws IOException {
        //获取最新的十条数据源
        ValuationCalSelectDTO selectDTO = new ValuationCalSelectDTO();
        selectDTO.setCurrent(1);
        selectDTO.setSize(10);
        Page<ValuationCalVO> page = valuationCalService.getPage(selectDTO);
        //获取模板文件
        ModelUploadFileEntity uploadFile = modelUploadFileService.getById(id);
        byte[] bytes = fastDfsClientService.getFileStream(uploadFile.getFileAddress());
        //下载模板
        EasyExcelUtil.writeToExcelTemplate(response, page.getRecords(), "数据源", uploadFile.getFileName(), bytes, ValuationCalVO.class);
    }
    /**
     * 工资明细导出:异步
     */
    @GetMapping("/syc/exports")
    public ResponseData export(ValuationCalSelectDTO dto) {
        DataExportParam<ValuationCalSelectDTO> dataExportParam = new DataExportParam<>();
        dataExportParam.setExportFileName(BusinessCodeEnum.SALARY_DETAIL_REPORT.getCodeName());
        dataExportParam.setLimit(10000);
        dataExportParam.setBusinessCode(BusinessCodeEnum.SALARY_DETAIL_REPORT.name());
        dataExportParam.setCreateUserCode(getUsername());

        Map<String, Object> parameters = new HashMap<>();
        parameters.put(ValuationCalSelectDTO.class.getName(), dto);
        parameters.put("templateId", dto.getTemplateId());
        parameters.put("templateSheetName", "数据源");
        parameters.put("cleanSheetNames", "数据源");
        dataExportParam.setParameters(parameters);
        Long taskId = excelService.doExport(dataExportParam, ValuationCalExportHandler.class);
        return ResponseData.success(taskId);
    }
    /**
     * 查询导出进度:
     *  工资明细导出、
     *  统计统计报表：人员维度导出、
     *  统计统计报表：工作中心维度导出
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
     * 工资汇总-人员维度
     */
    @GetMapping("/report/user/page")
    public ResponseData reportUserPage(ValuationCalReportSelectDTO dto){
        Page<ValuationReportUserVO> page = valuationCalService.reportUserPage(dto);
        return ResponseData.success(page);
    }
    /**
     * 工资汇总-人员维度导出 - 下载默认模板
     */
    @GetMapping("/report/user/default/export/template")
    public void reportUserDefaultExportTemplate(HttpServletResponse response) throws IOException {
        ValuationCalReportSelectDTO selectDTO = new ValuationCalReportSelectDTO();
        selectDTO.setCurrent(1);
        selectDTO.setSize(10);
        Page<ValuationReportUserVO> page = valuationCalService.reportUserPage(selectDTO);
        EasyExcelUtil.export(response, "工资汇总(按人员)默认导出模板", "数据源", page.getRecords(), ValuationReportUserVO.class);
    }
    /**
     * 工资汇总-人员维度导出 - 自定义模板上传
     */
    @PostMapping("/report/user/upload/export/template")
    public ResponseData reportUserUploadExportTemplate(MultipartFile file) throws IOException {
        EasyExcelUtil.isValidExcelFile(file);
        MultipartFile modifiedFile = new MockMultipartFile(
                file.getName(),
                file.getOriginalFilename(),
                file.getContentType(),
                EasyExcelUtil.clearAndConvertToBytes(file, "数据源"));
        modelUploadFileService.uploadReferencedFile(modifiedFile, ModelUploadFileEnum.SALARY_SUM_USER_REPORT.getCode(), getUsername());
        return ResponseData.success();
    }
    /**
     * 工资汇总-人员维度导出 - 自定义模板下载
     * 分页查询并填写数据源sheet的内容
     */
    @GetMapping("/report/user/download/export/template")
    public void reportUserDownloadExportTemplate(HttpServletResponse response, Integer id) throws IOException {
        //获取最新的十条数据源
        ValuationCalReportSelectDTO selectDTO = new ValuationCalReportSelectDTO();
        selectDTO.setCurrent(1);
        selectDTO.setSize(10);
        Page<ValuationReportUserVO> page = valuationCalService.reportUserPage(selectDTO);
        //获取模板文件
        ModelUploadFileEntity uploadFile = modelUploadFileService.getById(id);
        byte[] bytes = fastDfsClientService.getFileStream(uploadFile.getFileAddress());
        //下载模板
        EasyExcelUtil.writeToExcelTemplate(response, page.getRecords(), "数据源", uploadFile.getFileName(), bytes, ValuationReportUserVO.class);
    }
    /**
     * 工资汇总-人员维度导出:异步
     */
    @GetMapping("/report/user/syc/exports")
    public ResponseData reportUserExport(ValuationCalReportSelectDTO dto) {
        DataExportParam<ValuationCalReportSelectDTO> dataExportParam = new DataExportParam<>();
        dataExportParam.setExportFileName(BusinessCodeEnum.SALARY_SUM_USER_REPORT.getCodeName());
        dataExportParam.setLimit(10000);
        dataExportParam.setBusinessCode(BusinessCodeEnum.SALARY_SUM_USER_REPORT.name());
        dataExportParam.setCreateUserCode(getUsername());

        Map<String, Object> parameters = new HashMap<>();
        parameters.put(ValuationCalReportSelectDTO.class.getName(), dto);
        parameters.put("templateId", dto.getTemplateId());
        parameters.put("templateSheetName", "数据源");
        parameters.put("cleanSheetNames", "数据源");
        dataExportParam.setParameters(parameters);
        Long taskId = excelService.doExport(dataExportParam, ValuationCalReportUserExportHandler.class);
        return ResponseData.success(taskId);
    }


    /**
     * 工资汇总-工作中心维度
     */
    @GetMapping("/report/work-center/page")
    public ResponseData reportWorkCenterPage(ValuationCalReportSelectDTO dto){
        Page<ValuationReportWorkCenterVO> page = valuationCalService.reportWorkCenterPage(dto);
        return ResponseData.success(page);
    }
    /**
     * 工资汇总-工作中心维度导出 - 下载默认模板
     */
    @GetMapping("/report/work-center/default/export/template")
    public void reportWorkCenterDefaultExportTemplate(HttpServletResponse response) throws IOException {
        ValuationCalReportSelectDTO selectDTO = new ValuationCalReportSelectDTO();
        selectDTO.setCurrent(1);
        selectDTO.setSize(10);
        Page<ValuationReportWorkCenterVO> page = valuationCalService.reportWorkCenterPage(selectDTO);
        EasyExcelUtil.export(response, "工资汇总(按工作中心)默认导出模板", "数据源", page.getRecords(), ValuationReportWorkCenterVO.class);
    }
    /**
     * 工资汇总-工作中心维度导出 - 自定义模板上传
     */
    @PostMapping("/report/work-center/upload/export/template")
    public ResponseData reportWorkCenterUploadExportTemplate(MultipartFile file) throws IOException {
        EasyExcelUtil.isValidExcelFile(file);
        MultipartFile modifiedFile = new MockMultipartFile(
                file.getName(),
                file.getOriginalFilename(),
                file.getContentType(),
                EasyExcelUtil.clearAndConvertToBytes(file, "数据源"));
        modelUploadFileService.uploadReferencedFile(modifiedFile, ModelUploadFileEnum.SALARY_SUM_WORK_CENTER_REPORT.getCode(), getUsername());
        return ResponseData.success();
    }
    /**
     * 工资汇总-工作中心维度导出- 自定义模板下载
     * 分页查询并填写数据源sheet的内容
     */
    @GetMapping("/report/work-center/download/export/template")
    public void reportWorkCenterDownloadExportTemplate(HttpServletResponse response, Integer id) throws IOException {
        //获取最新的十条数据源
        ValuationCalReportSelectDTO selectDTO = new ValuationCalReportSelectDTO();
        selectDTO.setCurrent(1);
        selectDTO.setSize(10);
        Page<ValuationReportWorkCenterVO> page = valuationCalService.reportWorkCenterPage(selectDTO);
        //获取模板文件
        ModelUploadFileEntity uploadFile = modelUploadFileService.getById(id);
        byte[] bytes = fastDfsClientService.getFileStream(uploadFile.getFileAddress());
        //下载模板
        EasyExcelUtil.writeToExcelTemplate(response, page.getRecords(), "数据源", uploadFile.getFileName(), bytes, ValuationReportWorkCenterVO.class);
    }
    /**
     * 工资汇总-工作中心维度导出:异步
     */
    @GetMapping("/report/work-center/syc/exports")
    public ResponseData reportWorkCenterExport(ValuationCalReportSelectDTO dto) {
        DataExportParam<ValuationCalReportSelectDTO> dataExportParam = new DataExportParam<>();
        dataExportParam.setExportFileName(BusinessCodeEnum.SALARY_SUM_WORK_CENTER_REPORT.getCodeName());
        dataExportParam.setLimit(10000);
        dataExportParam.setBusinessCode(BusinessCodeEnum.SALARY_SUM_WORK_CENTER_REPORT.name());
        dataExportParam.setCreateUserCode(getUsername());

        Map<String, Object> parameters = new HashMap<>();
        parameters.put(ValuationCalReportSelectDTO.class.getName(), dto);
        parameters.put("templateId", dto.getTemplateId());
        parameters.put("templateSheetName", "数据源");
        parameters.put("cleanSheetNames", "数据源");
        dataExportParam.setParameters(parameters);
        Long taskId = excelService.doExport(dataExportParam, ValuationCalReportWorkCenterExportHandler.class);
        return ResponseData.success(taskId);
    }

    @PostMapping("/manualReportAdd")
    public ResponseData manualReportAdd(@RequestBody @Validated ValuationManualReportAddDTO dto) {
        valuationCalService.manualReportAdd(dto);
        return ResponseData.success();
    }

    @PostMapping("/manualReportEdit")
    public ResponseData manualReportEdit(@RequestBody @Validated ValuationManualReportEditDTO dto) {
        valuationCalService.manualReportEdit(dto);
        return ResponseData.success();
    }

}
