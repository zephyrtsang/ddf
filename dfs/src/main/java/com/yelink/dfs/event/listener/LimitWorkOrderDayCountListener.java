package com.yelink.dfs.event.listener;

import com.yelink.dfs.event.LimitWorkOrderDayCountDeleteEvent;
import com.yelink.dfs.event.LimitWorkOrderDayCountUpdateEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;

/**
 * @author idea
 */
public interface LimitWorkOrderDayCountListener {

    /**
     * 每日统计更新的监听
     * @param event 事件
     */
    @Async
    @EventListener(value = LimitWorkOrderDayCountUpdateEvent.class)
    void dayCountUpdateListener(LimitWorkOrderDayCountUpdateEvent event);

    /**
     * 每日统计删除的监听
     * @param event 事件
     */
    @Async
    @EventListener(value = LimitWorkOrderDayCountDeleteEvent.class)
    void dayCountDeleteListener(LimitWorkOrderDayCountDeleteEvent event);

}
