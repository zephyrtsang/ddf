package com.yelink.dfs.service.statement;

import com.asyncexcel.core.model.ExcelTask;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.common.ModelUploadFileEnum;
import com.yelink.dfs.entity.code.dto.CodeRecordSelectDTO;
import com.yelink.dfs.entity.reporter.dto.ReporterRecordDTO;
import com.yelink.dfscommon.dto.dfs.ReporterRecordVO;
import com.yelink.dfs.entity.statement.dto.ProductFlowCodeRecordDTO;
import com.yelink.dfs.entity.statement.dto.SaleOrderTotalStatisticsSelectDTO;
import com.yelink.dfs.entity.statement.dto.StatementProductionDTO;
import com.yelink.dfs.entity.statement.dto.WorkOrderOverviewDTO;
import com.yelink.dfs.entity.statement.dto.WorkOrderTodayPlanSelectDTO;
import com.yelink.dfs.entity.statement.dto.WorkOrderTotalStatisticsSelectDTO;
import com.yelink.dfs.entity.statement.vo.DailyExportFormVO;
import com.yelink.dfs.entity.statement.vo.SaleOrderTotalStatisticsByCustomerVO;
import com.yelink.dfs.entity.statement.vo.SaleOrderTotalStatisticsByMaterialVO;
import com.yelink.dfs.entity.statement.vo.SaleOrderTotalStatisticsBySalesmanCustomerVO;
import com.yelink.dfs.entity.statement.vo.WorkOrderDayPlanVO;
import com.yelink.dfs.entity.statement.vo.WorkOrderTotalStatisticsByCenterMaterialVO;
import com.yelink.dfs.entity.statement.vo.WorkOrderTotalStatisticsByMaterialVO;
import com.yelink.dfs.entity.statement.vo.WorkOrderTotalStatisticsByUnitMaterialVO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsWorkOrderSelectDTO;
import com.yelink.dfscommon.common.excel.BusinessCodeEnum;
import com.yelink.dfscommon.common.service.ExportDataService;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.List;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-05-21 14:14
 */
public interface StatementService extends ExportDataService {

    /**
     * 生产进度-生产工单总览
     *
     * @param selectDTO
     * @return
     */
    Page<WorkOrderOverviewDTO> statementListWorkOrder(MetricsWorkOrderSelectDTO selectDTO);

    /***
     * 生产报表-生产报工明细表
     *
     * @param dto
     * @return
     */
    Page<ReporterRecordVO> statementListReporterRecord(ReporterRecordDTO dto);

    /**
     * 生产报表-单品过站明细表
     *
     * @param codeRecordSelectDTO
     * @return
     */
    Page<ProductFlowCodeRecordDTO> statementListCodeRecord(CodeRecordSelectDTO codeRecordSelectDTO);

    /**
     * 保存日报报表配置
     *
     * @param config config
     * @return Boolean
     */
    @Deprecated
    Boolean saveConfig(String config);

    /**
     * 获取日报报表配置
     *
     * @return config
     */
    @Deprecated
    String getConfig();

    /**
     * 导出模板
     *
     * @param isDefault
     * @param type
     * @param response
     * @throws UnsupportedEncodingException
     */
    @Deprecated
    void exportTemplate(Boolean isDefault, Integer type, HttpServletResponse response) throws IOException;

    /**
     * 用户自己上传生产日报模板
     *
     * @param type
     * @param file
     */
    @Deprecated
    void uploadTemplate(Integer type, MultipartFile file);

    /**
     * 需要列出的导出表单信息
     * @return List
     *  @Deprecated 2.18.1 以后废弃该功能
     */
    @Deprecated
    List<DailyExportFormVO> listExportForm();

    /**
     * 报表中心-生产报表 日报
     *
     * @param selectDTO
     * @return
     */
    Page<StatementProductionDTO.StatementProductionVO> listDailyProductionStatement(StatementProductionDTO.SelectDTO selectDTO);

    /**
     * 报表中心-生产报表-生产周报 - 分页版
     *
     * @param selectDTO
     * @return
     */
    Page<StatementProductionDTO.StatementProductionVO> listWeekProductionStatement(StatementProductionDTO.SelectDTO selectDTO);

    /**
     * 报表中心-生产报表-生产月报 - 分页版
     *
     * @param selectDTO
     * @return
     */
    Page<StatementProductionDTO.StatementProductionVO> listMonthProductionStatement(StatementProductionDTO.SelectDTO selectDTO);

    /**
     * 生产报表-生产绩效 分页版
     *
     * @param selectDTO
     * @return
     */
    Page<StatementProductionDTO.WorkOrderEfficiencyVO> pageWorkOrderEfficiency(StatementProductionDTO.WorkOrderEfficiencySelectDTO selectDTO);

    /**
     * listSaleOrderDetail
     *
     * @param selectDTO
     * @return
     */
    Page<StatementProductionDTO.SaleOrderDetailVO> listSaleOrderDetail(StatementProductionDTO.SaleOrderDetailSelectDTO selectDTO);


    Page<SaleOrderTotalStatisticsByMaterialVO> listSaleOrderStatisticsByMaterial(SaleOrderTotalStatisticsSelectDTO selectDTO);

    Page<SaleOrderTotalStatisticsBySalesmanCustomerVO> listSaleOrderStatisticsBySalesmanCustomer(SaleOrderTotalStatisticsSelectDTO selectDTO);

    Page<SaleOrderTotalStatisticsByCustomerVO> listSaleOrderStatisticsByCustomer(SaleOrderTotalStatisticsSelectDTO selectDTO);

    Page<WorkOrderTotalStatisticsByUnitMaterialVO> listGroupUnitMaterial( WorkOrderTotalStatisticsSelectDTO params);

    Page<WorkOrderTotalStatisticsByMaterialVO> listGroupMaterial( WorkOrderTotalStatisticsSelectDTO params);

    Page<WorkOrderTotalStatisticsByCenterMaterialVO> listGroupCenterMaterial( WorkOrderTotalStatisticsSelectDTO params);

    /**
     * 销售报表-销售汇总：excel导出
     * @param selectDTO
     * @param username
     * @return
     */
    Long listSaleOrderStatisticsByMaterialExport(SaleOrderTotalStatisticsSelectDTO selectDTO, String username);

    /**
     * 销售报表-销售汇总：excel导出
     * @param selectDTO
     * @param username
     * @return
     */
    Long listSaleOrderStatisticsBySalesmanCustomerExport(SaleOrderTotalStatisticsSelectDTO selectDTO, String username);

    /**
     * 销售报表-销售汇总：excel导出
     * @param selectDTO
     * @param username
     * @return
     */
    Long listSaleOrderStatisticsByCustomerExport(SaleOrderTotalStatisticsSelectDTO selectDTO, String username);

    /**
     * 销售报表-销售汇总：excel导出
     * @param selectDTO
     * @param username
     * @return
     */
    Long listGroupUnitMaterialExport(WorkOrderTotalStatisticsSelectDTO selectDTO, String username);

    /**
     * 销售报表-销售汇总：excel导出
     * @param selectDTO
     * @param username
     * @return
     */
    Long listGroupMaterialExport(WorkOrderTotalStatisticsSelectDTO selectDTO, String username);

    /**
     * 销售报表-销售汇总：excel导出
     * @param selectDTO
     * @param username
     * @return
     */
    Long listGroupCenterMaterialExport(WorkOrderTotalStatisticsSelectDTO selectDTO, String username);

    /**
     * listSaleOrderProgress
     *
     * @param selectDTO
     * @return
     */
    Page<StatementProductionDTO.SaleOrderProgressVO> listSaleOrderProgress(StatementProductionDTO.SaleOrderProgressSelectDTO selectDTO);

    /**
     * listSaleOrderQualityTrace
     *
     * @param selectDTO
     * @return
     */
    Page<StatementProductionDTO.SaleOrderQualityTraceVO> listSaleOrderQualityTrace(StatementProductionDTO.SaleOrderQualityTraceSelectDTO selectDTO);

    /**
     * 获取模板
     * @return
     */
    byte[] getExportTemplate(Integer templateId, Integer code) throws IOException;

    /**
     * 生产作业-生产看板-生产日计划
     *
     * @param selectDTO
     * @return
     */
    Page<WorkOrderDayPlanVO> workOrderDayPlan(WorkOrderTodayPlanSelectDTO selectDTO);
    /**
     * daoc    生产日看板导出
     * @param selectDTO
     */
    Long exportDailyTask(StatementProductionDTO.SelectDTO selectDTO, String username);

    /**
     * 查询 导出进度
     *
     * @return
     */
    ExcelTask taskById(BusinessCodeEnum businessCodeEnum,Long taskId);
    /**
     * 分页查询当前导出任务列表
     *
     * @param size
     * @param current
     * @return
     */
    IPage<ExcelTask> taskPage(BusinessCodeEnum businessCodeEnum,Integer current, Integer size);
    /**
     *  自定义模板上传
     * 接收文件并清空名称为数据源sheet的内容
     *
     * @param file
     * @return
     */
    void uploadListExportTemplate(ModelUploadFileEnum modelUploadFileEnum, MultipartFile file, String username) throws IOException;


    /**
     * 销售报表-当前订单明细：excel导出
     * @param selectDTO
     * @param username
     * @return
     */
    Long listSaleOrderDetailExport(StatementProductionDTO.SaleOrderDetailSelectDTO selectDTO, String username);


    /**
     * 销售报表-当前订单明细：excel导出
     * @param selectDTO
     * @param username
     * @return
     */
    Long listSaleOrderProgressExport(StatementProductionDTO.SaleOrderProgressSelectDTO selectDTO, String username);


    /**
     * 销售报表-订单质量追踪：excel导出
     * @param selectDTO
     * @param username
     * @return
     */
    Long listSaleOrderQualityTraceExport(StatementProductionDTO.SaleOrderQualityTraceSelectDTO selectDTO, String username);
    /**
     * 创建列表导出任务
     *
     * @param dto
     * @param username
     * @return
     */
    Long exportTask(ReporterRecordDTO dto, String username);
}
