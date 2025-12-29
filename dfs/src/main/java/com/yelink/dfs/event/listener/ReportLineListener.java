package com.yelink.dfs.event.listener;

import com.yelink.dfs.event.ReportLineUpdateEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;

/**
 * @author idea
 */
public interface ReportLineListener {

    /**
     * 每日统计变更的监听
     * @param event 时间
     */
    @Async
    @EventListener(value = ReportLineUpdateEvent.class)
    void reportLineChangeListener(ReportLineUpdateEvent event);
}
