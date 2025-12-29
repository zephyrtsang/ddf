package com.yelink.dfs.event.listener;

import com.yelink.dfs.event.WorkOrderDayCountDeleteEvent;
import com.yelink.dfs.event.WorkOrderDayCountUpdateEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;

/**
 * @author idea
 */
public interface WorkOrderDayCountListener {

    /**
     * 每日统计更新的监听
     * @param event 事件
     */
    @Async
    @EventListener(value = WorkOrderDayCountUpdateEvent.class)
    void dayCountUpdateListener(WorkOrderDayCountUpdateEvent event);

    /**
     * 每日统计删除的监听
     * @param event 事件
     */
    @Async
    @EventListener(value = WorkOrderDayCountDeleteEvent.class)
    void dayCountDeleteListener(WorkOrderDayCountDeleteEvent event);

}
