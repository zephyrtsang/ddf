package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.RecordWorkOrderDayCountEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.WorkCountPerDayDTOPage;
import com.yelink.dfs.entity.order.vo.WorkCountPerDayVO;
import com.yelink.dfs.open.v1.outpt.dto.OutputDTO;
import com.yelink.dfs.open.v1.outpt.dto.OutputReqDTO;
import com.yelink.dfscommon.dto.ScreenOutputDTO;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;
import java.util.List;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021/4/6 21:25
 */
public interface RecordWorkOrderDayCountService extends IService<RecordWorkOrderDayCountEntity> {
    /**
     * 更新
     *
     * @param workOrderEntity
     */
    void updateWorkOrderDayCount(WorkOrderEntity workOrderEntity);

    /**
     * 只更新工单每日完成量
     *
     * @param workOrderEntity
     */
    void updateWorkOrderDayCountOnly(WorkOrderEntity workOrderEntity);

    /**
     * 更新工单每日完成量(扫码报工)
     * 有具体时间刷具体时间的，没有刷全部
     *
     * @param workOrderEntity
     * @param date
     */
    void updateWorkOrderDayCountFlowCode(WorkOrderEntity workOrderEntity, Date date);

    /**
     * 更新工单每日投入量(扫码报工)
     * 有具体时间刷具体时间的，没有刷全部
     *
     * @param workOrderEntity
     * @param date
     */
    void updateWorkOrderDayInputFlowCode(WorkOrderEntity workOrderEntity, Date date);

    /**
     * 更新工单每日不良量(扫码报工)
     * 有具体时间刷具体时间的，没有刷全部
     *
     * @param workOrderEntity
     * @param date
     */
    void updateWorkOrderDayUnqualifiedFlowCode(WorkOrderEntity workOrderEntity, Date date);

    /**
     * 指定日期上报工单每日完成量
     *
     * @param workOrderEntity
     * @param count
     * @param unqualified
     * @param date
     */
    void saveOrUpdateWorkOrderDayCount(WorkOrderEntity workOrderEntity, Double count, Double unqualified, Date date);

    /**
     * 新增或更新工单每日投入数
     *
     * @param workOrderEntity
     * @param date
     * @param input
     */
    void updateOrSaveInput(WorkOrderEntity workOrderEntity, Date date, Double input);

    /**
     * 更新工单每日投入数
     *
     * @param workOrderEntity
     */
    void updateWorkOrderDayInput(WorkOrderEntity workOrderEntity);

    /**
     * 更新工单每日完成数
     *
     * @param workOrderEntity
     * @param count
     * @param recordDate
     */
    void saveOrUpdateWorkOrderDayCount(WorkOrderEntity workOrderEntity, Double count, Date recordDate);

    /**
     * 更新工单每日投入数
     *
     * @param workOrderEntity
     * @param input
     * @param recordDate
     */
    void saveOrUpdateWorkOrderDayInput(WorkOrderEntity workOrderEntity, Double input, Date recordDate);

    /**
     * 更新工单每日不良数
     *
     * @param workOrderEntity
     * @param unqualified
     * @param recordDate
     */
    void saveOrUpdateWorkOrderDayUnqualified(WorkOrderEntity workOrderEntity, Double unqualified, Date recordDate);

    /**
     * 根据工单获取产量
     *
     * @param date
     * @param lineId
     * @return
     */
    Double getCountByDate(Date date, Integer lineId);

    /**
     * 根据日期获取不合格率（不包含父工单）
     *
     * @param date
     * @param lineId
     * @return
     */
    Double getQualifiedRateCountByDate(Date date, Integer lineId);

    /**
     * 根据日期产线查询
     *
     * @param date
     * @param lineId
     * @return
     */
    List<RecordWorkOrderDayCountEntity> getByDateAndLineId(Date date, Integer lineId);

    /**
     * 统计近7天的产量
     *
     * @param lineId
     * @param gridId
     * @return
     */
    ScreenOutputDTO getRecordOutput(Integer lineId, Integer gridId);

    /**
     * 根据日期获取不合格数（不包含父工单）
     *
     * @param date
     * @param lineId
     * @return
     */
    Double getUnqualifiedCountCountByDate(Date date, Integer lineId);


    /**
     * 根据日期获取产量
     *
     * @param start
     * @param end
     * @return
     */
    List<RecordWorkOrderDayCountEntity> getDayCountByDays(String start, String end);


    List<RecordWorkOrderDayCountEntity> getDayCountByGridIdFilterParent(Integer girdId, String start, String end);

    /**
     * 获取某个工单的当天的报工记录
     *
     * @param workOrderNumber
     * @return
     */
    List<RecordWorkOrderDayCountEntity> getDayCountListByWorkOrder(String workOrderNumber);

    /**
     * 产量
     *
     * @param dto
     * @return
     */
    List<OutputDTO> outputOpenList(OutputReqDTO dto);


    /**
     * 拿到工单某日完成数
     *
     * @param workOrderNumber
     * @param date
     * @return
     */
    Double getWorkOrderDayCount(String workOrderNumber, Date date);

    /**
     * 回调更新工单每日产量
     *
     * @param workOrderNumber
     */
    void updateByWorkOrderNumberCallBack(String workOrderNumber);

    /**
     * 车间每日产品产量汇总报表 - 分页
     */
    WorkCountPerDayDTOPage getWorkCountPerDay(WorkCountPerDayVO vo);

    /**
     * 车间每日产品产量汇总报表 - 导出
     *
     * @param response
     * @param vo
     * @throws IOException
     */
    void exportWorkCountPerDay(HttpServletResponse response, WorkCountPerDayVO vo) throws IOException;

    /**
     * 查询工单每日产量
     *
     * @param workOrderNumber
     * @return
     */
    List<RecordWorkOrderDayCountEntity> getWorkOrderDayCountList(String workOrderNumber);
}
