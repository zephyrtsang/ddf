package com.yelink.dfs.event.listener;

import com.yelink.dfs.event.PerMinute;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;

/**
 * @author idea
 */
public interface PerMinuteListener {

    /**
     * 1点定时任务
     *
     * @param event
     */
    @Async
    @EventListener(value = PerMinute.class)
    void perMinuteTrigger(PerMinute event);
}
