package com.yelink.dfs.controller.statement;

import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.model.ExcelTask;
import com.asyncexcel.springboot.ExcelService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.common.ModelUploadFileEnum;
import com.yelink.dfs.entity.common.ModelUploadFileEntity;
import com.yelink.dfs.entity.statement.dto.ProductionDailyDTO;
import com.yelink.dfs.entity.statement.dto.SaleOrderTotalStatisticsSelectDTO;
import com.yelink.dfs.entity.statement.dto.StatementProductionDTO;
import com.yelink.dfs.entity.statement.dto.WorkOrderTotalStatisticsSelectDTO;
import com.yelink.dfs.entity.statement.vo.SaleOrderTotalStatisticsByCustomerVO;
import com.yelink.dfs.entity.statement.vo.SaleOrderTotalStatisticsByMaterialVO;
import com.yelink.dfs.entity.statement.vo.SaleOrderTotalStatisticsBySalesmanCustomerVO;
import com.yelink.dfs.entity.statement.vo.WorkOrderTotalStatisticsByCenterMaterialVO;
import com.yelink.dfs.entity.statement.vo.WorkOrderTotalStatisticsByMaterialVO;
import com.yelink.dfs.entity.statement.vo.WorkOrderTotalStatisticsByUnitMaterialVO;
import com.yelink.dfs.provider.FastDfsClientService;
import com.yelink.dfs.service.common.ModelUploadFileService;
import com.yelink.dfs.service.impl.statement.ProductionMonthExportHandler;
import com.yelink.dfs.service.impl.statement.ProductionWeekExportHandler;
import com.yelink.dfs.service.statement.StatementService;
import com.yelink.dfs.service.statement.impl.WorkOrderEfficiencyExportHandler;
import com.yelink.dfscommon.common.excel.BusinessCodeEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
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
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 报表中心相关的接口
 *
 * @author sunwu
 * @Date 2023/3/8 15:23
 */
@Slf4j
@RestController
@RequestMapping("/statement/center")
public class StatementCenterController extends BaseController {
    @Resource
    private StatementService statementService;
    @Resource
    private ModelUploadFileService modelUploadFileService;
    @Resource
    private FastDfsClientService fastDfsClientService;
    @Resource
    private ExcelService excelService;

    /**
     * 报表中心-生产报表-生产日报 - 分页版
     */
    @PostMapping("/production/daily/page")
    public ResponseData productionStatementDailyPage(@RequestBody StatementProductionDTO.SelectDTO selectDTO) {
        Assert.notNull(selectDTO.getCurrent(), RespCodeEnum.PARAM_CURRENT_EXCEPTION.getMsgDes());
        Assert.notNull(selectDTO.getSize(), RespCodeEnum.PARAM_SIZE_EXCEPTION.getMsgDes());
        Page<StatementProductionDTO.StatementProductionVO> pageData = statementService.listDailyProductionStatement(selectDTO);
        return ResponseData.success(pageData);
    }

    /**
     * 生产日报默认导出模板
     *
     * @param response
     * @throws IOException
     */
    @GetMapping("/default/daily/export/template")
    public void downloadDailyDefaultExportTemplate(HttpServletResponse response) throws IOException {
        StatementProductionDTO.SelectDTO selectDTO = new StatementProductionDTO.SelectDTO();
        selectDTO.setCurrent(1);
        selectDTO.setSize(10);
        Page<StatementProductionDTO.StatementProductionVO> pageData = statementService.listDailyProductionStatement(selectDTO);
        // 处理需要导出的日期字段
        SimpleDateFormat formatter = new SimpleDateFormat(DateUtil.DATE_FORMAT);
        for (StatementProductionDTO.StatementProductionVO vo : pageData.getRecords()) {
            vo.setProductionTime(formatter.format(vo.getDateTime()));
        }
        EasyExcelUtil.export(response, "生产日报默认导出模板", "数据源", pageData.getRecords(), StatementProductionDTO.StatementProductionVO.class);
    }

    /**
     * 生产日报列表导出 - 自定义模板上传
     * 接收文件并清空名称为数据源sheet的内容
     *
     * @param file
     * @return
     */
    @PostMapping("/upload/list/export/template")
    public ResponseData uploadListExportTemplate(MultipartFile file) throws IOException {
        statementService.uploadListExportTemplate( ModelUploadFileEnum.DAILY_PRODUCTION_REPORT,file, getUsername());
        return ResponseData.success();
    }


    /**
     * daoc    生产日看板导出
     * @param selectDTO
     */
    @PostMapping("/production/daily/export")
    public ResponseData productionStatementDailyExport(@RequestBody StatementProductionDTO.SelectDTO selectDTO){
        Long aLong = statementService.exportDailyTask(selectDTO, getUsername());
        return ResponseData.success(aLong);
    }

    /**
     * 生产日报_导出、生产周报导出、生产月报导出: 查询 导出进度
     *
     * @return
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
     * 生产日报_导出: 分页查询当前导出任务列表
     *
     * @param size
     * @param current
     * @return
     */
    @GetMapping("/export/task/page")
    public ResponseData taskPage(@RequestParam(value = "pageSize", required = false, defaultValue = "20") Integer size,
                                 @RequestParam(value = "currentPage", required = false, defaultValue = "1") Integer current) {
        IPage<ExcelTask> iPage = statementService.taskPage(BusinessCodeEnum.DAILY_PRODUCTION_REPORT,current, size);
        return ResponseData.success(iPage);
    }

    /**
     * 报表中心-生产报表-生产周报 - 分页版
     */
    @PostMapping("/production/week/page")
    public ResponseData productionStatementWeekPage(@RequestBody StatementProductionDTO.SelectDTO selectDTO) {
        Assert.notNull(selectDTO.getCurrent(), RespCodeEnum.PARAM_CURRENT_EXCEPTION.getMsgDes());
        Assert.notNull(selectDTO.getSize(), RespCodeEnum.PARAM_SIZE_EXCEPTION.getMsgDes());
        // 处理时间
        if (Objects.nonNull(selectDTO.getTimeRange()) && selectDTO.getTimeRange().getStartTime() != null && selectDTO.getTimeRange().getEndTime() != null) {
            selectDTO.getTimeRange().setStartTime(DateUtil.getMondayOfWeek(selectDTO.getTimeRange().getStartTime()));
            selectDTO.getTimeRange().setEndTime(DateUtil.getSundayOfWeek(selectDTO.getTimeRange().getEndTime()));
        }
        Page<StatementProductionDTO.StatementProductionVO> pageData = statementService.listWeekProductionStatement(selectDTO);
        return ResponseData.success(pageData);
    }
    /**
     * 生产周报导出-下载默认导出模板
     */
    @GetMapping("/production/week/default/export/template")
    public void productionWeekDownloadDefaultExportTemplate(HttpServletResponse response) throws IOException {
        StatementProductionDTO.SelectDTO selectDTO = new StatementProductionDTO.SelectDTO();
        selectDTO.setCurrent(1);
        selectDTO.setSize(10);
        Page<StatementProductionDTO.StatementProductionVO> pageData = statementService.listWeekProductionStatement(selectDTO);
        // 处理需要导出的日期字段
        SimpleDateFormat formatter = new SimpleDateFormat(DateUtil.DATE_FORMAT);
        for (StatementProductionDTO.StatementProductionVO vo : pageData.getRecords()) {
            vo.setProductionTime(formatter.format(vo.getTimeRange().getStartTime()) + "~" + formatter.format(vo.getTimeRange().getEndTime()));
        }
        EasyExcelUtil.export(response, "生产周报默认导出模板", "数据源", pageData.getRecords(), StatementProductionDTO.StatementProductionVO.class);
    }
    /**
     * 生产周报导出 - 自定义模板上传
     */
    @PostMapping("/production/week/upload/export/template")
    public ResponseData productionWeekExportTemplate(MultipartFile file) throws IOException {
        EasyExcelUtil.isValidExcelFile(file);
        MultipartFile modifiedFile = new MockMultipartFile(
                file.getName(),
                file.getOriginalFilename(),
                file.getContentType(),
                EasyExcelUtil.clearAndConvertToBytes(file, "数据源"));
        modelUploadFileService.uploadReferencedFile(modifiedFile, ModelUploadFileEnum.WEEK_PRODUCTION_REPORT.getCode(), getUsername());
        return ResponseData.success();
    }
    /**
     * 生产周报导出 - 自定义模板下载
     * 分页查询并填写数据源sheet的内容
     */
    @GetMapping("/production/week/download/export/template")
    public void productionWeekDownloadExportTemplate(HttpServletResponse response, Integer id) throws IOException {
        //获取最新的十条数据源
        StatementProductionDTO.SelectDTO selectDTO = new StatementProductionDTO.SelectDTO();
        selectDTO.setCurrent(1);
        selectDTO.setSize(10);
        Page<StatementProductionDTO.StatementProductionVO> pageData = statementService.listWeekProductionStatement(selectDTO);
        // 处理需要导出的日期字段
        SimpleDateFormat formatter = new SimpleDateFormat(DateUtil.DATE_FORMAT);
        for (StatementProductionDTO.StatementProductionVO vo : pageData.getRecords()) {
            vo.setProductionTime(formatter.format(vo.getTimeRange().getStartTime()) + "~" + formatter.format(vo.getTimeRange().getEndTime()));
        }
        //获取模板文件
        ModelUploadFileEntity uploadFile = modelUploadFileService.getById(id);
        byte[] bytes = fastDfsClientService.getFileStream(uploadFile.getFileAddress());
        //下载模板
        EasyExcelUtil.writeToExcelTemplate(response, pageData.getRecords(), "数据源", uploadFile.getFileName(), bytes, StatementProductionDTO.StatementProductionVO.class);
    }
    /**
     * 生产周报导出-异步
     */
    @PostMapping("/production/week/syc/exports")
    public ResponseData productionWeekSycExport(@RequestParam(required = false) Integer templateId,
                                                @RequestBody StatementProductionDTO.SelectDTO selectDTO) {
        DataExportParam<StatementProductionDTO.SelectDTO> dataExportParam = new DataExportParam<>();
        dataExportParam.setExportFileName(BusinessCodeEnum.WEEK_PRODUCTION_REPORT.getCodeName());
        dataExportParam.setLimit(10000);
        dataExportParam.setBusinessCode(BusinessCodeEnum.WEEK_PRODUCTION_REPORT.name());
        dataExportParam.setCreateUserCode(getUsername());

        Map<String, Object> parameters = new HashMap<>();
        parameters.put(StatementProductionDTO.SelectDTO.class.getName(), selectDTO);
        parameters.put("templateId", templateId);
        parameters.put("productionWeek", "数据源");
        parameters.put("cleanSheetNames", "数据源");
        dataExportParam.setParameters(parameters);
        Long taskId = excelService.doExport(dataExportParam, ProductionWeekExportHandler.class);
        return ResponseData.success(taskId);
    }
    /**
     * 生产周报导出-查看日志,分页查询当前导出任务列表
     */
    @GetMapping("/production/week/export/task/page")
    public ResponseData productionWeekTaskPage(@RequestParam(required = false, defaultValue = "20") Integer pageSize,
                                               @RequestParam(required = false, defaultValue = "1") Integer currentPage) {
        ExcelTask excelTask = new ExcelTask();
        excelTask.setBusinessCode(BusinessCodeEnum.WEEK_PRODUCTION_REPORT.name());
        return success(excelService.listPage(excelTask, currentPage, pageSize));
    }

    /**
     * 报表中心-生产报表-生产月报 - 分页版
     */
    @PostMapping("/production/month/page")
    public ResponseData productionStatementMonthPage(@RequestBody StatementProductionDTO.SelectDTO selectDTO) {
        Assert.notNull(selectDTO.getCurrent(), RespCodeEnum.PARAM_CURRENT_EXCEPTION.getMsgDes());
        Assert.notNull(selectDTO.getSize(), RespCodeEnum.PARAM_SIZE_EXCEPTION.getMsgDes());

        Page<StatementProductionDTO.StatementProductionVO> pageData = statementService.listMonthProductionStatement(selectDTO);
        return ResponseData.success(pageData);
    }
    /**
     * 生产月报导出-下载默认导出模板
     */
    @GetMapping("/production/month/default/export/template")
    public void productionMonthDownloadDefaultExportTemplate(HttpServletResponse response) throws IOException {
        StatementProductionDTO.SelectDTO selectDTO = new StatementProductionDTO.SelectDTO();
        selectDTO.setCurrent(1);
        selectDTO.setSize(10);
        Page<StatementProductionDTO.StatementProductionVO> pageData = statementService.listMonthProductionStatement(selectDTO);
        // 处理需要导出的日期字段
        SimpleDateFormat formatter = new SimpleDateFormat(DateUtil.YYYY_MM);
        for (StatementProductionDTO.StatementProductionVO vo : pageData.getRecords()) {
            vo.setProductionTime(formatter.format(vo.getDateTime()));
        }
        EasyExcelUtil.export(response, "生产月报默认导出模板", "数据源", pageData.getRecords(), StatementProductionDTO.StatementProductionVO.class);
    }
    /**
     * 生产月报导出 - 自定义模板上传
     */
    @PostMapping("/production/month/upload/export/template")
    public ResponseData productionMonthExportTemplate(MultipartFile file) throws IOException {
        EasyExcelUtil.isValidExcelFile(file);
        MultipartFile modifiedFile = new MockMultipartFile(
                file.getName(),
                file.getOriginalFilename(),
                file.getContentType(),
                EasyExcelUtil.clearAndConvertToBytes(file, "数据源"));
        modelUploadFileService.uploadReferencedFile(modifiedFile, ModelUploadFileEnum.MONTH_PRODUCTION_REPORT.getCode(), getUsername());
        return ResponseData.success();
    }
    /**
     * 生产月报导出 - 自定义模板下载
     * 分页查询并填写数据源sheet的内容
     */
    @GetMapping("/production/month/download/export/template")
    public void productionMonthDownloadExportTemplate(HttpServletResponse response, Integer id) throws IOException {
        //获取最新的十条数据源
        StatementProductionDTO.SelectDTO selectDTO = new StatementProductionDTO.SelectDTO();
        selectDTO.setCurrent(1);
        selectDTO.setSize(10);
        Page<StatementProductionDTO.StatementProductionVO> pageData = statementService.listMonthProductionStatement(selectDTO);
        // 处理需要导出的日期字段
        SimpleDateFormat formatter = new SimpleDateFormat(DateUtil.YYYY_MM);
        for (StatementProductionDTO.StatementProductionVO vo : pageData.getRecords()) {
            vo.setProductionTime(formatter.format(vo.getDateTime()));
        }
        //获取模板文件
        ModelUploadFileEntity uploadFile = modelUploadFileService.getById(id);
        byte[] bytes = fastDfsClientService.getFileStream(uploadFile.getFileAddress());
        //下载模板
        EasyExcelUtil.writeToExcelTemplate(response, pageData.getRecords(), "数据源", uploadFile.getFileName(), bytes, StatementProductionDTO.StatementProductionVO.class);
    }
    /**
     * 生产月报导出-异步
     */
    @PostMapping("/production/month/syc/exports")
    public ResponseData productionMonthSycExport(@RequestParam(required = false) Integer templateId,
                                                 @RequestBody StatementProductionDTO.SelectDTO selectDTO) {
        DataExportParam<StatementProductionDTO.SelectDTO> dataExportParam = new DataExportParam<>();
        dataExportParam.setExportFileName(BusinessCodeEnum.MONTH_PRODUCTION_REPORT.getCodeName());
        dataExportParam.setLimit(10000);
        dataExportParam.setBusinessCode(BusinessCodeEnum.MONTH_PRODUCTION_REPORT.name());
        dataExportParam.setCreateUserCode(getUsername());

        Map<String, Object> parameters = new HashMap<>();
        parameters.put(StatementProductionDTO.SelectDTO.class.getName(), selectDTO);
        parameters.put("templateId", templateId);
        parameters.put("productionMonth", "数据源");
        parameters.put("cleanSheetNames", "数据源");
        dataExportParam.setParameters(parameters);
        Long taskId = excelService.doExport(dataExportParam, ProductionMonthExportHandler.class);
        return ResponseData.success(taskId);
    }
    /**
     * 生产月报导出-查看日志,分页查询当前导出任务列表
     */
    @GetMapping("/production/month/export/task/page")
    public ResponseData productionMonthTaskPage(@RequestParam(required = false, defaultValue = "20") Integer pageSize,
                                                @RequestParam(required = false, defaultValue = "1") Integer currentPage) {
        ExcelTask excelTask = new ExcelTask();
        excelTask.setBusinessCode(BusinessCodeEnum.MONTH_PRODUCTION_REPORT.name());
        return success(excelService.listPage(excelTask, currentPage, pageSize));
    }

    /**
     * 生产报表-生产绩效 分页版
     */
    @PostMapping("/work/order/efficiency/page")
    public ResponseData productionStatementDailyPage(@RequestBody StatementProductionDTO.WorkOrderEfficiencySelectDTO selectDTO) {
        Assert.notNull(selectDTO.getCurrent(), RespCodeEnum.PARAM_CURRENT_EXCEPTION.getMsgDes());
        Assert.notNull(selectDTO.getSize(), RespCodeEnum.PARAM_SIZE_EXCEPTION.getMsgDes());
        Page<StatementProductionDTO.WorkOrderEfficiencyVO> pageData = statementService.pageWorkOrderEfficiency(selectDTO);
        return ResponseData.success(pageData);
    }

    /**
     * 生产工单绩效明细表默认导出模板
     */
    @GetMapping("/work/order/efficiency/default/export/template")
    public void workOrderEfficiencyDefaultExportTemplate(HttpServletResponse response) throws IOException {
        StatementProductionDTO.WorkOrderEfficiencySelectDTO selectDTO = new StatementProductionDTO.WorkOrderEfficiencySelectDTO();
        selectDTO.setCurrent(1);
        selectDTO.setSize(10);
        Page<StatementProductionDTO.WorkOrderEfficiencyVO> pageData = statementService.pageWorkOrderEfficiency(selectDTO);
        EasyExcelUtil.export(response, "生产工单绩效明细默认导出模板", "数据源", pageData.getRecords(), StatementProductionDTO.WorkOrderEfficiencyVO.class);
    }

    /**
     * 生产报表-生产工单绩效明细表导出
     */
    @PostMapping("/work/order/efficiency/excel/exports")
    public ResponseData productionStatementDailyExport(@RequestParam(required = false) Integer templateId,
                                                       @RequestBody StatementProductionDTO.WorkOrderEfficiencySelectDTO selectDTO) {
        DataExportParam<StatementProductionDTO.WorkOrderEfficiencySelectDTO> dataExportParam = new DataExportParam<>();
        dataExportParam.setExportFileName(BusinessCodeEnum.WORK_ORDER_EFFICIENCY.getCodeName());
        dataExportParam.setLimit(10000);
        dataExportParam.setBusinessCode(BusinessCodeEnum.WORK_ORDER_EFFICIENCY.name());
        dataExportParam.setCreateUserCode(getUsername());
        Map<String, Object> parameters = new HashMap<>();
        parameters.put(StatementProductionDTO.WorkOrderEfficiencySelectDTO.class.getName(), selectDTO);
        parameters.put("cleanSheetNames", "数据源");
        parameters.put("templateId", templateId);
        parameters.put("workOrderEfficiency", "数据源");
        dataExportParam.setParameters(parameters);
        return ResponseData.success(excelService.doExport(dataExportParam, WorkOrderEfficiencyExportHandler.class));
    }

    /**
     * 生产工单绩效明细表导出:分页查询当前导出任务列表
     */
    @GetMapping("/work/efficiency/export/task/page")
    public ResponseData taskPageEfficiency(@RequestParam(required = false, defaultValue = "20") Integer pageSize,
                                           @RequestParam(required = false, defaultValue = "1") Integer currentPage) {
        ExcelTask excelTask = new ExcelTask();
        excelTask.setBusinessCode(BusinessCodeEnum.WORK_ORDER_EFFICIENCY.name());
        return success(excelService.listPage(excelTask, currentPage, pageSize));
    }

    /**
     * 销售报表-当前订单明细
     */
    @PostMapping("/sale/order/detail")
    public ResponseData listSaleOrderDetail(@RequestBody StatementProductionDTO.SaleOrderDetailSelectDTO selectDTO) {
        Page<StatementProductionDTO.SaleOrderDetailVO> page = statementService.listSaleOrderDetail(selectDTO);
        return ResponseData.success(page);
    }

    /**
     * 销售订单- 当前订单明细： 下载默认导出模板
     *
     * 默认获取十条数据生成模板文件写出
     * @param response
     * @throws IOException
     */
    @GetMapping("/sale/order/detail/export/default-template")
    public void orderDetailDefaultTemplate(HttpServletResponse response) throws IOException {
        StatementProductionDTO.SaleOrderDetailSelectDTO selectDTO = new StatementProductionDTO.SaleOrderDetailSelectDTO();
        selectDTO.setCurrent(1);
        selectDTO.setSize(10);
        List<StatementProductionDTO.SaleOrderDetailVO> list = statementService.listSaleOrderDetail(selectDTO).getRecords();
        EasyExcelUtil.export(response, "当前订单明细", "数据源", list, StatementProductionDTO.SaleOrderDetailVO.class);
    }

    /**
     * 销售报表-销售汇总-按照产品统计
     */
    @PostMapping("/sale/order/statistics/total/by/material")
    public ResponseData listSaleOrderStatisticsByMaterial(@RequestBody SaleOrderTotalStatisticsSelectDTO selectDTO) {
        return ResponseData.success(statementService.listSaleOrderStatisticsByMaterial(selectDTO));
    }

    /**
     * 销售报表-销售汇总-按照产品统计：excel导出
     */
    @PostMapping("/sale/order/statistics/total/by/material/export")
    public ResponseData listSaleOrderStatisticsByMaterialExport(@RequestBody SaleOrderTotalStatisticsSelectDTO selectDTO) throws IOException {
        Long taskId = statementService.listSaleOrderStatisticsByMaterialExport(selectDTO,getUsername());
        return ResponseData.success(taskId);
    }

    /**
     * 销售汇总（产品）默认导出模板
     */
    @GetMapping("/default/sale/order/statistics/total/by/material/export/template")
    public void downloadlistSaleOrderStatisticsByMaterialDefaultExportTemplate(HttpServletResponse response) throws IOException {
        SaleOrderTotalStatisticsSelectDTO selectDTO = new SaleOrderTotalStatisticsSelectDTO();
        selectDTO.setCurrent(1);
        selectDTO.setSize(10);
        Page<SaleOrderTotalStatisticsByMaterialVO> pageData = statementService.listSaleOrderStatisticsByMaterial(selectDTO);

        EasyExcelUtil.export(response, "销售汇总（产品）默认导出模板", "数据源", pageData.getRecords(), SaleOrderTotalStatisticsByMaterialVO.class);
    }

    /**
     * 导出
     */
    /*@PostMapping("/sale/order/statistics/total/by/material/export")
    public void listSaleOrderStatisticsByMaterialExport(@RequestParam(required = false) Integer templateId,
                                              HttpServletResponse response, @RequestBody SaleOrderTotalStatisticsSelectDTO selectDTO) throws IOException {
        selectDTO.setCurrent(1);
        selectDTO.setSize(Integer.MAX_VALUE);
        Page<SaleOrderTotalStatisticsByMaterialVO> pageData = statementService.listSaleOrderStatisticsByMaterial(selectDTO);

        statementService.listSaleOrderStatisticsByMaterialExport(selectDTO,getUsername());

        //获取模板
        byte[] bytes = statementService.getExportTemplate(templateId, ModelUploadFileEnum.MANAGE_REPORT_SALE_STATISTICS_TOTAL_MATERIAL_STATEMENT.getCode());
        EasyExcelUtil.writeToExcelTemplate(response, pageData.getRecords(),"原始数据","销售汇总（产品）.xlsx",bytes,SaleOrderTotalStatisticsByMaterialVO.class);
    }*/

    /**
     * 销售汇总（产品）_导出: 分页查询当前导出任务列表
     *
     * @param size
     * @param current
     * @return
     */
    @GetMapping("/sale/order/statistics/total/by/material/export/task/page")
    public ResponseData listSaleOrderStatisticsByMaterialTaskPage(@RequestParam(value = "pageSize", required = false, defaultValue = "20") Integer size,
                                 @RequestParam(value = "currentPage", required = false, defaultValue = "1") Integer current) {
        IPage<ExcelTask> iPage = statementService.taskPage(BusinessCodeEnum.SALE_ORDER_STATISTICS_TOTAL_MATERIAL,current, size);
        return ResponseData.success(iPage);
    }

    /**
     * 销售报表-销售汇总-按照销售员+客户统计
     */
    @PostMapping("/sale/order/statistics/total/by/salesman/customer")
    public ResponseData listSaleOrderStatisticsBySalesmanCustomer(@RequestBody SaleOrderTotalStatisticsSelectDTO selectDTO) {
        return ResponseData.success(statementService.listSaleOrderStatisticsBySalesmanCustomer(selectDTO));
    }

    /**
     * 销售报表-销售汇总-按照销售员+客户统计：excel导出
     */
    @PostMapping("/sale/order/statistics/total/by/salesman/customer/export")
    public ResponseData listSaleOrderStatisticsBySalesmanCustomerExport(@RequestBody SaleOrderTotalStatisticsSelectDTO selectDTO) throws IOException {
        Long taskId = statementService.listSaleOrderStatisticsBySalesmanCustomerExport(selectDTO,getUsername());
        return ResponseData.success(taskId);
    }

    /**
     * 销售汇总（销售员+客户）默认导出模板
     */
    @GetMapping("/default/sale/order/statistics/total/by/salesman/customer/export/template")
    public void downloadlistSaleOrderStatisticsBySalesmanCustomerDefaultExportTemplate(HttpServletResponse response) throws IOException {
        SaleOrderTotalStatisticsSelectDTO selectDTO = new SaleOrderTotalStatisticsSelectDTO();
        selectDTO.setCurrent(1);
        selectDTO.setSize(10);
        Page<SaleOrderTotalStatisticsBySalesmanCustomerVO> pageData = statementService.listSaleOrderStatisticsBySalesmanCustomer(selectDTO);

        EasyExcelUtil.export(response, "销售汇总（销售员+客户）默认导出模板", "数据源", pageData.getRecords(), SaleOrderTotalStatisticsBySalesmanCustomerVO.class);
    }

    /**
     * 导出
     */
    /*@PostMapping("/sale/order/statistics/total/by/salesman/customer/export")
    public void listSaleOrderStatisticsBySalesmanCustomerExport(@RequestParam(required = false) Integer templateId,
                                                        HttpServletResponse response, @RequestBody SaleOrderTotalStatisticsSelectDTO selectDTO) throws IOException {
        selectDTO.setCurrent(1);
        selectDTO.setSize(Integer.MAX_VALUE);
        Page<SaleOrderTotalStatisticsBySalesmanCustomerVO> pageData = statementService.listSaleOrderStatisticsBySalesmanCustomer(selectDTO);

        statementService.listSaleOrderStatisticsBySalesmanCustomerExport(selectDTO,getUsername());

        //获取模板
        byte[] bytes = statementService.getExportTemplate(templateId, ModelUploadFileEnum.MANAGE_REPORT_SALE_STATISTICS_TOTAL_SALESMAN_CUSTOMER_STATEMENT.getCode());
        EasyExcelUtil.writeToExcelTemplate(response, pageData.getRecords(),"原始数据","销售汇总（销售员+客户）.xlsx",bytes,SaleOrderTotalStatisticsBySalesmanCustomerVO.class);
    }*/

    /**
     * 销售汇总（销售员+客户）_导出: 分页查询当前导出任务列表
     *
     * @param size
     * @param current
     * @return
     */
    @GetMapping("/sale/order/statistics/total/by/salesman/customer/export/task/page")
    public ResponseData listSaleOrderStatisticsBySalesmanCustomerTaskPage(@RequestParam(value = "pageSize", required = false, defaultValue = "20") Integer size,
                                                                  @RequestParam(value = "currentPage", required = false, defaultValue = "1") Integer current) {
        IPage<ExcelTask> iPage = statementService.taskPage(BusinessCodeEnum.SALE_ORDER_STATISTICS_TOTAL_SALESMEN_CUSTOMER,current, size);
        return ResponseData.success(iPage);
    }


    /**
     * 销售报表-销售汇总-按照客户统计
     */
    @PostMapping("/sale/order/statistics/total/by/customer")
    public ResponseData listSaleOrderStatisticsByCustomer(@RequestBody SaleOrderTotalStatisticsSelectDTO selectDTO) {
        return ResponseData.success(statementService.listSaleOrderStatisticsByCustomer(selectDTO));
    }

    /**
     * 销售报表-销售汇总-按照客户统计：excel导出
     */
    @PostMapping("/sale/order/statistics/total/by/customer/export")
    public ResponseData listSaleOrderStatisticsByCustomerExport(@RequestBody SaleOrderTotalStatisticsSelectDTO selectDTO) throws IOException {
        Long taskId = statementService.listSaleOrderStatisticsByCustomerExport(selectDTO,getUsername());
        return ResponseData.success(taskId);
    }

    /**
     * 销售汇总（客户）默认导出模板
     */
    @GetMapping("/default/sale/order/statistics/total/by/customer/export/template")
    public void downloadlistSaleOrderStatisticsByCustomerDefaultExportTemplate(HttpServletResponse response) throws IOException { byte[] bytes = statementService.downloadDefaultExportTemplate("classpath:template/saleTotalByCustomerReportDefaultTemplate.xlsx");
        SaleOrderTotalStatisticsSelectDTO selectDTO = new SaleOrderTotalStatisticsSelectDTO();
        selectDTO.setCurrent(1);
        selectDTO.setSize(10);
        Page<SaleOrderTotalStatisticsByCustomerVO> pageData = statementService.listSaleOrderStatisticsByCustomer(selectDTO);

        EasyExcelUtil.export(response, "销售汇总（客户）默认导出模板", "数据源", pageData.getRecords(), SaleOrderTotalStatisticsByCustomerVO.class);
    }

    /**
     * 导出
     */
    /*@PostMapping("/sale/order/statistics/total/by/customer/export")
    public void listSaleOrderStatisticsByCustomerExport(@RequestParam(required = false) Integer templateId,
                                                                HttpServletResponse response, @RequestBody SaleOrderTotalStatisticsSelectDTO selectDTO) throws IOException {
        selectDTO.setCurrent(1);
        selectDTO.setSize(Integer.MAX_VALUE);
        Page<SaleOrderTotalStatisticsByCustomerVO> pageData = statementService.listSaleOrderStatisticsByCustomer(selectDTO);

        statementService.listSaleOrderStatisticsBySalesmanCustomerExport(selectDTO,getUsername());

        //获取模板
        byte[] bytes = statementService.getExportTemplate(templateId, ModelUploadFileEnum.MANAGE_REPORT_SALE_STATISTICS_TOTAL_CUSTOMER_STATEMENT.getCode());
        EasyExcelUtil.writeToExcelTemplate(response, pageData.getRecords(),"原始数据","销售汇总（客户）.xlsx",bytes,SaleOrderTotalStatisticsByCustomerVO.class);
    }*/

    /**
     * 销售汇总（客户）_导出: 分页查询当前导出任务列表
     *
     * @param size
     * @param current
     * @return
     */
    @GetMapping("/sale/order/statistics/total/by/customer/export/task/page")
    public ResponseData listSaleOrderStatisticsByCustomerTaskPage(@RequestParam(value = "pageSize", required = false, defaultValue = "20") Integer size,
                                                                          @RequestParam(value = "currentPage", required = false, defaultValue = "1") Integer current) {
        IPage<ExcelTask> iPage = statementService.taskPage(BusinessCodeEnum.SALE_ORDER_STATISTICS_TOTAL_CUSTOMER,current, size);
        return ResponseData.success(iPage);
    }

    /**
     * 生产工单报表-工单汇总-按照生产中心+产品统计
     */
    @PostMapping("/work/order/statistics/total/by/unit/material")
    public ResponseData listGroupUnitMaterial(@RequestBody WorkOrderTotalStatisticsSelectDTO selectDTO) {
        return ResponseData.success(statementService.listGroupUnitMaterial(selectDTO));
    }

    /**
     * 生产工单报表-工单汇总-按照生产中心+产品统计：excel导出
     */
    @PostMapping("/work/order/statistics/total/by/unit/material/export")
    public ResponseData listGroupUnitMaterialExport(@RequestBody WorkOrderTotalStatisticsSelectDTO selectDTO) throws IOException {
        Long taskId = statementService.listGroupUnitMaterialExport(selectDTO,getUsername());
        return ResponseData.success(taskId);
    }

    /**
     * 生产工单汇总（生产基本单元+产品）默认导出模板
     */
    @GetMapping("/default/work/order/statistics/total/by/unit/material/export/template")
    public void downloadGroupUnitMaterialDefaultExportTemplate(HttpServletResponse response) throws IOException {
        WorkOrderTotalStatisticsSelectDTO selectDTO = new WorkOrderTotalStatisticsSelectDTO();
        selectDTO.setCurrent(1);
        selectDTO.setSize(10);
        Page<WorkOrderTotalStatisticsByUnitMaterialVO> pageData = statementService.listGroupUnitMaterial(selectDTO);

        EasyExcelUtil.export(response, "生产工单汇总（生产基本单元+产品）默认导出模板", "数据源", pageData.getRecords(), WorkOrderTotalStatisticsByUnitMaterialVO.class);

    }

    /**
     * 导出
     */
    /*@PostMapping("/work/order/statistics/total/by/unit/material/export")
    public void listGroupUnitMaterialExport(@RequestParam(required = false) Integer templateId,
                                              HttpServletResponse response, @RequestBody WorkOrderTotalStatisticsSelectDTO selectDTO) throws IOException {
        selectDTO.setCurrent(1);
        selectDTO.setSize(Integer.MAX_VALUE);
        Page<WorkOrderTotalStatisticsByUnitMaterialVO> pageData = statementService.listGroupUnitMaterial(selectDTO);

        statementService.listGroupUnitMaterialExport(selectDTO,getUsername());

        //获取模板
        byte[] bytes = statementService.getExportTemplate(templateId, ModelUploadFileEnum.MANAGE_REPORT_PRODUCT_STATISTICS_TOTAL_UNIT_MATERIAL_STATEMENT.getCode());
        EasyExcelUtil.writeToExcelTemplate(response, pageData.getRecords(),"原始数据","生产工单汇总（生产基本单元+产品）.xlsx",bytes,WorkOrderTotalStatisticsByUnitMaterialVO.class);
    }*/

    /**
     * 生产工单汇总（生产基本单元+产品）_导出: 分页查询当前导出任务列表
     *
     * @param size
     * @param current
     * @return
     */
    @GetMapping("/work/order/statistics/total/by/unit/material/export/task/page")
    public ResponseData listGroupUnitMaterialTaskPage(@RequestParam(value = "pageSize", required = false, defaultValue = "20") Integer size,
                                                                  @RequestParam(value = "currentPage", required = false, defaultValue = "1") Integer current) {
        IPage<ExcelTask> iPage = statementService.taskPage(BusinessCodeEnum.WORK_ORDER_STATISTICS_TOTAL_UNIT_MATERIAL,current, size);
        return ResponseData.success(iPage);
    }

    /**
     * 生产工单报表-工单汇总-按照产品统计
     */
    @PostMapping("/work/order/statistics/total/by/material")
    public ResponseData listGroupMaterial(@RequestBody WorkOrderTotalStatisticsSelectDTO selectDTO) {
        return ResponseData.success(statementService.listGroupMaterial(selectDTO));
    }

    /**
     * 生产工单报表-工单汇总-按照产品统计：excel导出
     */
    @PostMapping("/work/order/statistics/total/by/material/export")
    public ResponseData listGroupMaterialExport(@RequestBody WorkOrderTotalStatisticsSelectDTO selectDTO) throws IOException {
        Long taskId = statementService.listGroupMaterialExport(selectDTO,getUsername());
        return ResponseData.success(taskId);
    }

    /**
     * 生产工单汇总（产品）默认导出模板
     */
    @GetMapping("/default/work/order/statistics/total/by/material/export/template")
    public void downloadGroupMaterialDefaultExportTemplate(HttpServletResponse response) throws IOException {
        WorkOrderTotalStatisticsSelectDTO selectDTO = new WorkOrderTotalStatisticsSelectDTO();
        selectDTO.setCurrent(1);
        selectDTO.setSize(10);
        Page<WorkOrderTotalStatisticsByMaterialVO> pageData = statementService.listGroupMaterial(selectDTO);

        EasyExcelUtil.export(response, "生产工单汇总（产品）默认导出模板", "数据源", pageData.getRecords(), WorkOrderTotalStatisticsByMaterialVO.class);
    }

    /**
     * 导出
     */
    /*@PostMapping("/work/order/statistics/total/by/material/export")
    public void listGroupMaterialExport(@RequestParam(required = false) Integer templateId,
                                            HttpServletResponse response, @RequestBody WorkOrderTotalStatisticsSelectDTO selectDTO) throws IOException {
        selectDTO.setCurrent(1);
        selectDTO.setSize(Integer.MAX_VALUE);
        Page<WorkOrderTotalStatisticsByMaterialVO> pageData = statementService.listGroupMaterial(selectDTO);

        statementService.listGroupMaterialExport(selectDTO,getUsername());

        //获取模板
        byte[] bytes = statementService.getExportTemplate(templateId, ModelUploadFileEnum.MANAGE_REPORT_PRODUCT_STATISTICS_TOTAL_MATERIAL_STATEMENT.getCode());
        EasyExcelUtil.writeToExcelTemplate(response, pageData.getRecords(),"原始数据","生产工单汇总（产品）.xlsx",bytes,WorkOrderTotalStatisticsByMaterialVO.class);
    }*/

    /**
     * 生产工单汇总（+产品）_导出: 分页查询当前导出任务列表
     *
     * @param size
     * @param current
     * @return
     */
    @GetMapping("/work/order/statistics/total/by/material/export/task/page")
    public ResponseData listGroupMaterialTaskPage(@RequestParam(value = "pageSize", required = false, defaultValue = "20") Integer size,
                                                      @RequestParam(value = "currentPage", required = false, defaultValue = "1") Integer current) {
        IPage<ExcelTask> iPage = statementService.taskPage(BusinessCodeEnum.WORK_ORDER_STATISTICS_TOTAL_MATERIAL,current, size);
        return ResponseData.success(iPage);
    }

    /**
     * 生产工单报表-工单汇总-按照工作中心+产品统计
     */
    @PostMapping("/work/order/statistics/total/by/center/material")
    public ResponseData listGroupCenterMaterial(@RequestBody WorkOrderTotalStatisticsSelectDTO selectDTO) {
        return ResponseData.success(statementService.listGroupCenterMaterial(selectDTO));
    }

    /**
     * 生产工单报表-工单汇总-按照工作中心+产品统计：excel导出
     */
    @PostMapping("/work/order/statistics/total/by/center/material/export")
    public ResponseData listGroupCenterMaterialExport(@RequestBody WorkOrderTotalStatisticsSelectDTO selectDTO) throws IOException {
        Long taskId = statementService.listGroupCenterMaterialExport(selectDTO,getUsername());
        return ResponseData.success(taskId);
    }

    /**
     * 生产工单汇总（工作中心+产品）默认导出模板
     */
    @GetMapping("/default/work/order/statistics/total/by/center/material/export/template")
    public void downloadGroupCenterMaterialDefaultExportTemplate(HttpServletResponse response) throws IOException {

        WorkOrderTotalStatisticsSelectDTO selectDTO = new WorkOrderTotalStatisticsSelectDTO();
        selectDTO.setCurrent(1);
        selectDTO.setSize(10);
        Page<WorkOrderTotalStatisticsByCenterMaterialVO> pageData = statementService.listGroupCenterMaterial(selectDTO);

        EasyExcelUtil.export(response, "生产工单汇总（工作中心+产品）默认导出模板", "数据源", pageData.getRecords(), WorkOrderTotalStatisticsByCenterMaterialVO.class);
    }

    /**
     * 导出
     */
    /*@PostMapping("/work/order/statistics/total/by/center/material/export")
    public void listGroupCenterMaterialExport(@RequestParam(required = false) Integer templateId,
                                            HttpServletResponse response, @RequestBody WorkOrderTotalStatisticsSelectDTO selectDTO) throws IOException {
        selectDTO.setCurrent(1);
        selectDTO.setSize(Integer.MAX_VALUE);
        Page<WorkOrderTotalStatisticsByCenterMaterialVO> pageData = statementService.listGroupCenterMaterial(selectDTO);

        statementService.listGroupCenterMaterialExport(selectDTO,getUsername());

        //获取模板
        byte[] bytes = statementService.getExportTemplate(templateId, ModelUploadFileEnum.MANAGE_REPORT_PRODUCT_STATISTICS_TOTAL_CENTER_MATERIAL_STATEMENT.getCode());
        EasyExcelUtil.writeToExcelTemplate(response, pageData.getRecords(),"原始数据","生产工单汇总（工作中心+产品）.xlsx",bytes,WorkOrderTotalStatisticsByCenterMaterialVO.class);
    }*/

    /**
     * 生产工单汇总（工作中心+产品）_导出: 分页查询当前导出任务列表
     *
     * @param size
     * @param current
     * @return
     */
    @GetMapping("/work/order/statistics/total/by/center/material/export/task/page")
    public ResponseData listGroupCenterMaterialTaskPage(@RequestParam(value = "pageSize", required = false, defaultValue = "20") Integer size,
                                                      @RequestParam(value = "currentPage", required = false, defaultValue = "1") Integer current) {
        IPage<ExcelTask> iPage = statementService.taskPage(BusinessCodeEnum.WORK_ORDER_STATISTICS_TOTAL_CENTER_MATERIAL,current, size);
        return ResponseData.success(iPage);
    }

    /**
     * 销售订单- 当前订单明细：上传自定义导出模板
     * @param file
     * @throws IOException
     */
    @PostMapping("/sale/order/detail/export/upload-template")
    public ResponseData orderDetailUploadCustomTemplate(MultipartFile file) throws IOException {
        statementService.uploadListExportTemplate(ModelUploadFileEnum.MANAGE_REPORT_SALE_ORDER_DETAIL,file, getUsername());
        return ResponseData.success();
    }


    /**
     * 销售报表-当前订单明细：excel导出
     */
    @PostMapping("/sale/order/detail/export")
    public ResponseData listSaleOrderDetailExport(@RequestBody StatementProductionDTO.SaleOrderDetailSelectDTO selectDTO) throws IOException {
        Long taskId = statementService.listSaleOrderDetailExport(selectDTO,getUsername());
        return ResponseData.success(taskId);
    }


    /**
     *  销售报表-当前订单明细： 查询 导出进度
     *
     * @return
     */
    @GetMapping("/sale/order/detail/export/task/{taskId}")
    public ResponseData saleOrderDetailExportExcel(@PathVariable Long taskId) {
        ExcelTask excelTask = statementService.taskById(BusinessCodeEnum.SALE_ORDER_DETAIL,taskId);
        return ResponseData.success(excelTask);
    }

    /**
     *  销售报表-当前订单明细：分页查询当前导出任务列表
     *
     * @param size
     * @param current
     * @return
     */
    @GetMapping("/sale/order/detail/export/task/page")
    public ResponseData saleOrderDetailTaskPage(@RequestParam(value = "pageSize", required = false, defaultValue = "20") Integer size,
                                 @RequestParam(value = "currentPage", required = false, defaultValue = "1") Integer current) {
        IPage<ExcelTask> iPage = statementService.taskPage(BusinessCodeEnum.SALE_ORDER_DETAIL,current, size);
        return ResponseData.success(iPage);
    }


    /**
     * 销售报表-订单进度：分页查询
     * @param selectDTO
     * @return
     */
    @PostMapping("/sale/order/progress")
    public ResponseData listSaleOrderProgress(@RequestBody StatementProductionDTO.SaleOrderProgressSelectDTO selectDTO) {
        Page<StatementProductionDTO.SaleOrderProgressVO> page = statementService.listSaleOrderProgress(selectDTO);
        return ResponseData.success(page);
    }



    /**
     * 销售订单- 订单进度： 下载默认导出模板
     *
     * 默认获取十条数据生成模板文件写出
     * @param response
     * @throws IOException
     */
    @GetMapping("/sale/order/progress/export/default-template")
    public void orderProgressDefaultTemplate(HttpServletResponse response) throws IOException {
        StatementProductionDTO.SaleOrderProgressSelectDTO selectDTO = new StatementProductionDTO.SaleOrderProgressSelectDTO();
        selectDTO.setCurrent(1);
        selectDTO.setSize(10);
        List<StatementProductionDTO.SaleOrderProgressVO> list = statementService.listSaleOrderProgress(selectDTO).getRecords();
        EasyExcelUtil.export(response, "订单进度", "数据源", list, StatementProductionDTO.SaleOrderProgressVO.class);
    }


    /**
     * 销售订单- 订单进度：上传自定义导出模板
     * @param file
     * @throws IOException
     */
    @PostMapping("/sale/order/progress/export/upload-template")
    public ResponseData orderProgressUploadCustomTemplate(MultipartFile file) throws IOException {
        statementService.uploadListExportTemplate(ModelUploadFileEnum.MANAGE_REPORT_SALE_ORDER_PROGRESS,file, getUsername());
        return ResponseData.success();
    }


    /**
     * 销售报表-订单进度：excel导出
     */
    @PostMapping("/sale/order/progress/export")
    public ResponseData listSaleOrderProgressExport(@RequestBody StatementProductionDTO.SaleOrderProgressSelectDTO selectDTO) throws IOException {
        Long taskId = statementService.listSaleOrderProgressExport(selectDTO,getUsername());
        return ResponseData.success(taskId);
    }


    /**
     *  销售报表-订单进度： 查询 导出进度
     *
     * @return
     */
    @GetMapping("/sale/order/progress/export/task/{taskId}")
    public ResponseData saleOrderProgressExportExcel(@PathVariable Long taskId) {
        ExcelTask excelTask = statementService.taskById(BusinessCodeEnum.MANAGE_REPORT_SALE_ORDER_PROGRESS,taskId);
        return ResponseData.success(excelTask);
    }

    /**
     *  销售报表-订单进度：分页查询当前导出任务列表
     *
     * @param size
     * @param current
     * @return
     */
    @GetMapping("/sale/order/progress/export/task/page")
    public ResponseData saleOrderProgressTaskPage(@RequestParam(value = "pageSize", required = false, defaultValue = "20") Integer size,
                                                 @RequestParam(value = "currentPage", required = false, defaultValue = "1") Integer current) {
        IPage<ExcelTask> iPage = statementService.taskPage(BusinessCodeEnum.MANAGE_REPORT_SALE_ORDER_PROGRESS,current, size);
        return ResponseData.success(iPage);
    }


    /**
     * 销售报表	订单质量追踪 :列表分页查询
     */
    @PostMapping("/sale/order/quality/trace")
    public ResponseData listSaleOrderQualityTrace(@RequestBody StatementProductionDTO.SaleOrderQualityTraceSelectDTO selectDTO) {
        Assert.notNull(selectDTO.getTimeRange(), "时间段不能为空");
        Page<StatementProductionDTO.SaleOrderQualityTraceVO> page = statementService.listSaleOrderQualityTrace(selectDTO);
        return ResponseData.success(page);
    }


    /**
     * 销售订单- 订单质量追踪： 下载默认导出模板
     *
     * 默认获取十条数据生成模板文件写出
     * @param response
     * @throws IOException
     */
    @GetMapping("/sale/order/quality/trace/export/default-template")
    public void orderQualityTracesDefaultTemplate(HttpServletResponse response) throws IOException {
        StatementProductionDTO.SaleOrderQualityTraceSelectDTO selectDTO = new StatementProductionDTO.SaleOrderQualityTraceSelectDTO();
        selectDTO.setCurrent(1);
        selectDTO.setSize(10);
        Date date = new Date();
        selectDTO.setTimeRange(ProductionDailyDTO.TimeRange.builder().startTime(date).endTime(date).build());
        List<StatementProductionDTO.SaleOrderQualityTraceVO> list = statementService.listSaleOrderQualityTrace(selectDTO).getRecords();
        EasyExcelUtil.export(response, "订单质量追踪", "数据源", list, StatementProductionDTO.SaleOrderQualityTraceVO.class);
    }


    /**
     * 销售订单- 订单质量追踪：上传自定义导出模板
     * @param file
     * @throws IOException
     */
    @PostMapping("/sale/order/quality/trace/export/upload-template")
    public ResponseData orderQualityTraceUploadCustomTemplate(MultipartFile file) throws IOException {
        statementService.uploadListExportTemplate(ModelUploadFileEnum.MANAGE_REPORT_SALE_ORDER_QUALITY_TRACE,file, getUsername());
        return ResponseData.success();
    }


    /**
     * 销售报表-订单质量追踪：excel导出
     */
    @PostMapping("/sale/order/quality/trace/export")
    public ResponseData listSaleOrderQualityTraceExport(@RequestBody StatementProductionDTO.SaleOrderQualityTraceSelectDTO selectDTO) throws IOException {
        Long taskId = statementService.listSaleOrderQualityTraceExport(selectDTO,getUsername());
        return ResponseData.success(taskId);
    }


    /**
     *  销售报表-订单质量追踪： 查询 导出进度
     *
     * @return
     */
    @GetMapping("/sale/order/quality/trace/export/task/{taskId}")
    public ResponseData saleOrderQualityTraceExportExcel(@PathVariable Long taskId) {
        ExcelTask excelTask = statementService.taskById(BusinessCodeEnum.MANAGE_REPORT_SALE_ORDER_QUALITY_TRACE,taskId);
        return ResponseData.success(excelTask);
    }

    /**
     *  销售报表-当前订单明细：分页查询当前导出任务列表
     *
     * @param size
     * @param current
     * @return
     */
    @GetMapping("/sale/order/quality/trace/export/task/page")
    public ResponseData saleOrderQualityTaskPage(@RequestParam(value = "pageSize", required = false, defaultValue = "20") Integer size,
                                                 @RequestParam(value = "currentPage", required = false, defaultValue = "1") Integer current) {
        IPage<ExcelTask> iPage = statementService.taskPage(BusinessCodeEnum.MANAGE_REPORT_SALE_ORDER_QUALITY_TRACE,current, size);
        return ResponseData.success(iPage);
    }


}
