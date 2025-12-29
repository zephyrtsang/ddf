package com.yelink.dfs.service.target.record;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.record.RecordWorkOrderStateEntity;

import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-16 20:39
 */
public interface RecordWorkOrderStateService extends IService<RecordWorkOrderStateEntity> {

    /**
     * 设置时间段
     *
     * @param workOrderEntity
     */
    void setProduceRange(WorkOrderEntity workOrderEntity);

    /**
     * 获取当前工单号在挂起状态的最新时间
     *
     * @param orderNumber
     * @return
     */
    Date getOldRecordWorkOrderStateEntity(String orderNumber);

    /**
     * 获取当前工单号在投产状态的最新时间
     *
     * @param orderNumber
     * @return
     */
    Date getNewRecordWorkOrderStateEntity(String orderNumber);

    /**
     * 计算第一次投产到完成的时长(期间减去挂起的时长)
     *
     * @param workOrderNumber
     * @return
     */
    Double getInvestmentToFinishedDuration(String workOrderNumber);

    /**
     * 插入状态
     *
     * @param number
     * @param state
     * @param time
     */
    void insertState(String number, Integer state, Date time);


    /**
     * 计算某一天工单的工时
     * @param allWorkOrders 工单列表
     * @param recordDate 记录时间
     * @return 工单：工时 Map
     */
    Map<String, Double> calWorkingHourDaily(List<WorkOrderEntity> allWorkOrders, Date recordDate);
}
