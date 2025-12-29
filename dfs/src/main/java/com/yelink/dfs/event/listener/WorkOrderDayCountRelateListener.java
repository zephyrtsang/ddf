package com.yelink.dfs.event.listener;

import com.yelink.dfs.event.WorkOrderDayCountRelateDeleteEvent;
import com.yelink.dfs.event.WorkOrderDayCountRelateUpdateEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;

/**
 * @author idea
 */
public interface WorkOrderDayCountRelateListener {


    /**
     * 工单更新附带的监听
     * @param event 事件
     */
    @Async
    @EventListener(value = WorkOrderDayCountRelateUpdateEvent.class)
    void workOrderDayCountRelateUpdateListener(WorkOrderDayCountRelateUpdateEvent event);

    /**
     * 工单删除附带的监听
     * @param event
     */
    @Async
    @EventListener(value = WorkOrderDayCountRelateDeleteEvent.class)
    void WorkOrderDayCountRelateDeleteListener(WorkOrderDayCountRelateDeleteEvent event);
}
