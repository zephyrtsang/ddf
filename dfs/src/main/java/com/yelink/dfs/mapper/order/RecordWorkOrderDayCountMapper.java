package com.yelink.dfs.mapper.order;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderDayCountEntity;
import com.yelink.dfs.entity.order.dto.BatchCountResultDTO;
import com.yelink.dfs.entity.order.dto.BatchQueryParamDTO;
import com.yelink.dfs.entity.order.dto.RecordDateDTO;
import com.yelink.dfs.entity.order.dto.WorkCountPerDayQueryDTO;
import com.yelink.dfs.entity.order.dto.WorkCountPerDayQuerySumDTO;
import com.yelink.dfs.entity.order.dto.WorkOrderLineDayCountDTO;
import com.yelink.dfs.entity.order.vo.WorkCountPerDayVO;
import com.yelink.dfs.entity.statement.dto.ProductionDailyResultDTO;
import com.yelink.dfs.entity.statement.dto.StatementProductionDTO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * RecordWorkOrderCountMapper
 *
 * @author zengzhengfu
 * @Date 2021-06-08 16:20
 */
@Repository
public interface RecordWorkOrderDayCountMapper extends BaseMapper<RecordWorkOrderDayCountEntity> {
    /**
     * 今天之前的产量
     *
     * @param workOrderNumber
     * @param date
     * @return
     */
    Double totalCountBeforeToday(String workOrderNumber, Date date);

    /**
     * 查询近七日数据
     * 构建一个最近七天的结果集，然后和查询的结果集合做left join
     *
     * @param lineIds
     * @return
     */
    List<RecordWorkOrderDayCountEntity> selectSevenDayData(String lineIds);

    /**
     * 查询近30日数据
     * 构建一个最近30天的结果集，然后和查询的结果集合做left join
     *
     * @param lineIds
     * @return
     */
    List<RecordWorkOrderDayCountEntity> selectThirtyDayData(String lineIds);

    /**
     * 查询时间范围内的产线产量信息
     *
     * @param productionLineOutputStartTime
     * @param productionLineOutputEndTime
     * @return
     * @author liangyurong
     */
    List<ProductionDailyResultDTO.ProductionLineOutputRecord> selectProductionLineOutputInfo(@Param("productionLineOutputStartTime") Date productionLineOutputStartTime,
                                                                                             @Param("productionLineOutputEndTime") Date productionLineOutputEndTime);

    /**
     * 按照日期，物料名称分组， 求产量
     */
    List<WorkCountPerDayQueryDTO> getWorkCountPerDay(WorkCountPerDayVO vo);
    /**
     * 按照物料名称分组， 求产量
     */
    List<WorkCountPerDayQuerySumDTO> getWorkCountPerDaySum(WorkCountPerDayVO vo);

    /**
     * 获取扫码报工工单每日完成数
     *
     * @param workOrderNumber
     * @param recordDate
     * @param productFlowCodes
     * @return
     */
    Double selectReportCount(String workOrderNumber, Date recordDate, List<String> productFlowCodes);

    /**
     * 获取扫码报工工单每日完成数
     *
     * @param workOrderNumber
     * @param recordDate
     * @return
     */
    List<WorkOrderLineDayCountDTO> selectLineReportCount(String workOrderNumber, Date recordDate);

    /**
     * 获取扫码报工工单每日投入数
     *
     * @param workOrderNumber
     * @param recordDate
     * @return
     */
    Double selectInputCount(String workOrderNumber, Date recordDate);

    /**
     * 获取扫码报工工单每日投入数
     *
     * @param workOrderNumber
     * @param recordDate
     * @return
     */
    List<WorkOrderLineDayCountDTO> selectLineInputCount(String workOrderNumber, Date recordDate);


    /**
     * 获取扫码报工工单每日不良数
     *
     * @param workOrderNumber
     * @param recordDate
     * @param productFlowCodes
     * @return
     */
    Double selectUnqualifiedCount(String workOrderNumber, Date recordDate, List<String> productFlowCodes);

    /**
     * 获取扫码报工工单每日不良数
     *
     * @param workOrderNumber
     * @param recordDate
     * @return
     */
    List<WorkOrderLineDayCountDTO> selectLineUnqualifiedCount(String workOrderNumber, Date recordDate);

    /**
     * 获取扫码报工工单每日初次不良数
     *
     * @param workOrderNumber
     * @param recordDate
     * @return
     */
    Double selectFirstUnqualifiedCount(String workOrderNumber, Date recordDate);

    /**
     * 批量查询多个工单的报工数据
     *
     * @param batchQueryParams 批量查询参数列表
     * @return 批量查询结果
     */
    List<BatchCountResultDTO> batchSelectReportCount(@Param("batchQueryParams") List<BatchQueryParamDTO> batchQueryParams);

    /**
     * 批量查询多个工单的不良数据
     *
     * @param batchQueryParams 批量查询参数列表
     * @return 批量查询结果
     */
    List<BatchCountResultDTO> batchSelectUnqualifiedCount(@Param("batchQueryParams") List<BatchQueryParamDTO> batchQueryParams);

    List<RecordDateDTO> selectRecordDateList(String workOrderNumber);

    /**
     * 生产报表-生产日报
     *
     * @param selectDTO
     * @param objectPage
     * @return
     */
    Page<StatementProductionDTO.StatementProductionVO> listProductionStatement(@Param("selectDTO") StatementProductionDTO.SelectDTO selectDTO,
                                                                               Page<StatementProductionDTO.StatementProductionVO> objectPage);

    /**
     * 报表中心-生产报表-生产周报
     *
     * @param selectDTO
     * @param page
     * @return
     */
    Page<StatementProductionDTO.StatementProductionVO> listWeekProductionStatement(@Param("selectDTO") StatementProductionDTO.SelectDTO selectDTO, Page<Object> page);

    /**
     * 报表中心-生产报表-生产月报
     *
     * @param selectDTO
     * @param page
     * @return
     */
    Page<StatementProductionDTO.StatementProductionVO> listMonthProductionStatement(@Param("selectDTO") StatementProductionDTO.SelectDTO selectDTO, Page<Object> page);

    /**
     * 生产报表-生产绩效 分页版
     *
     * @param selectDTO
     * @param page
     * @return
     */
    Page<StatementProductionDTO.WorkOrderEfficiencyVO> pageWorkOrderEfficiency(@Param("selectDTO") StatementProductionDTO.WorkOrderEfficiencySelectDTO selectDTO, Page<Object> page);
}
