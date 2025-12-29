package com.yelink.dfs.service.target.record;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.reporter.dto.ReporterRecordDTO;
import com.yelink.dfs.entity.reporter.dto.ReporterRecordExportReq;
import com.yelink.dfs.entity.reporter.dto.ReporterRecordPrintSelectDTO;
import com.yelink.dfs.entity.reporter.excel.ReporterRecordExcelVO;
import com.yelink.dfs.entity.target.record.dto.ReportBatchRecordSelectDTO;
import com.yelink.dfs.entity.target.record.dto.ReportCompletePushDownSelectDTO;
import com.yelink.dfs.entity.target.record.vo.ReportCompleteBatchRecordVO;
import com.yelink.dfs.entity.target.record.vo.ReportCompletePushDownRecordVO;
import com.yelink.dfs.entity.target.record.vo.ReportCompleteSummary2VO;
import com.yelink.dfscommon.dto.dfs.ReporterRecordVO;
import com.yelink.dfs.entity.target.record.ReportLineEntity;
import com.yelink.dfs.entity.target.record.vo.ReportCompleteSummaryVO;
import com.yelink.dfs.open.v2.order.dto.ReportQueryDTO;
import com.yelink.dfscommon.entity.CommonType;
import com.yelink.dfscommon.entity.ams.dto.ProcedureProcessVO;
import com.yelink.dfscommon.entity.dfs.barcode.PrintDTO;

import jakarta.servlet.http.HttpServletResponse;
import java.util.Date;
import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/1/16
 */
public interface ReportLineService extends IService<ReportLineEntity> {

    /**
     * 通过工单号获取
     *
     * @param workOrderNumber
     * @param collect
     * @return
     */
    List<ReportLineEntity> getByWorkOrder(String workOrderNumber, List<String> collect);

    /**
     * 插入自动报工记录
     *
     * @param entity
     * @param count
     * @param now
     * @param deviceId
     * @param relevanceDeviceId
     * @param relevanceDeviceId
     * @return
     */
    ReportLineEntity addAutoReportLine(WorkOrderEntity entity, Double count, Double unqualified, Date now, Integer deviceId, Integer relevanceDeviceId, String relevanceDeviceCode);

    /**
     * 更新记录
     *
     * @param entity
     * @param finishCount
     * @param now
     * @return
     */
    int updateReportLineByProgress(ReportLineEntity entity, Double finishCount, Date now);

    int updateUnqualifiedLineByProgress(ReportLineEntity entity, Double finishCount, Date now);

    /**
     * 获取工单报工记录详情
     *
     * @param id 报工记录id
     * @return
     */
    ReportLineEntity getReportLineDetail(String id);

    /**
     * 更新或插入指定日期的报工记录
     *
     * @param entity
     * @param count
     * @param reportDate
     * @param now
     */
    void saveOrUpdateReportLine(WorkOrderEntity entity, double count, Date reportDate, Date now);

    /**
     * 获取最新的报工记录
     *
     * @param workOrderNumber
     * @return
     */
    ReportLineEntity getLastByWorkOrderAndType(String workOrderNumber, String type);


    /**
     * 获取产线某天的全部包工记录
     *
     * @param date
     */
    List<ReportLineEntity> listByDate(Date date, Integer lineId);

    /**
     * 查询生产工单的生产报工记录
     *
     * @param dto
     * @return
     */
    Page<ReporterRecordVO> getReporterRecord(ReporterRecordDTO dto);

    ReporterRecordVO getSumForReportLines(QueryWrapper<ReportLineEntity> queryWrapper);

    /**
     * 获取生产工单的产线数量报工表的所有上报方式
     *
     * @author laingyurong
     */
    List<CommonType> getAllReportType();

    /**
     * 将生产工单的报工记录数据导出到excel中
     */
    void exportData(List<ReporterRecordVO> voList, HttpServletResponse response);

    /**
     * 按人员统计产出
     *
     * @param lineModelId
     * @param recordDate
     * @return
     */
    List<ReportLineEntity> getFinishCountGroupByUser(Integer lineModelId, Date recordDate);

    /**
     * 报工标签打印
     *
     * @param selectDTO 查询条件
     * @return
     */
    PrintDTO print(ReporterRecordPrintSelectDTO selectDTO);

    ReportLineEntity getFirstByWorkOrder(List<String> workOrderNumbers, String productBatchCode);

    ///**
    // * 获取不良描述及照片
    // *
    // * @param workOrderNumber
    // * @return
    // */
    //ReportLineEntity getReportDefectAndPicsByWorkOrder(String workOrderNumber);

    /**
     * 统计批次的工艺工序报工次数
     *
     * @param productFlowCode
     * @return
     */
    List<ProcedureProcessVO> batchProcedureCount(String productFlowCode);

    Page<ReportLineEntity> getList(ReportQueryDTO dto);

    /**
     * 完工汇总的列表
     * @param workOrderNumbers 工单
     * @return 报工记录汇总
     */
    List<ReportCompleteSummaryVO> completeSummary(List<String> workOrderNumbers);

    List<ReportCompleteSummary2VO> completeSummary2(List<String> workOrderNumbers);

    List<ReportCompletePushDownRecordVO> completePushDownRecord(ReportCompletePushDownSelectDTO dto);

    List<ReportCompleteBatchRecordVO> completeBatchRecord(ReportBatchRecordSelectDTO dto);

    void setAdditionInfo(List<ReportLineEntity> records, List<String> queryAddition);

    List<ReporterRecordExcelVO> getReporterRecordV2(ReporterRecordExportReq dto);
}
