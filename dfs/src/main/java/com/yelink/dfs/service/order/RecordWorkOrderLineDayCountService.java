package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.RecordWorkOrderDayCountEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderLineDayCountEntity;
import com.yelink.dfs.entity.order.dto.WorkOrderLineDayCountDTO;

import java.util.Date;
import java.util.List;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021/4/6 21:25
 */
public interface RecordWorkOrderLineDayCountService extends IService<RecordWorkOrderLineDayCountEntity> {

    /**
     * 更新工单每产线每日数量（单产线）
     *
     * @param entity
     */
    void saveOrUpdateWorkOrderLineDayCount(RecordWorkOrderDayCountEntity entity);

    /**
     * 更新工单每产线每日数量（多产线）
     *
     * @param entity
     */
    void saveOrUpdateWorkOrderLineDayCount(RecordWorkOrderDayCountEntity entity, List<WorkOrderLineDayCountDTO> lineDayCounts);

    /**
     * 根据日期获取产量
     *
     * @param start
     * @param end
     * @return
     */
    List<RecordWorkOrderLineDayCountEntity> getDayCountByDays(String start, String end);

    /**
     * 获取某个工单的当天的报工记录
     *
     * @param workOrderNumber
     * @return
     */
    List<RecordWorkOrderDayCountEntity> getLineDayCountListByWorkOrder(String workOrderNumber);

    /**
     * 根据日期产线查询
     *
     * @param date
     * @param lineIds
     * @return
     */
    List<RecordWorkOrderDayCountEntity> getByDateAndLineIds(Date date, List<Integer> lineIds);
}
