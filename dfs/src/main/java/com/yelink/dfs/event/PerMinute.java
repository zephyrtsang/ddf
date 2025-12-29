package com.yelink.dfs.event;

import org.springframework.context.ApplicationEvent;

/**
 * @description: 1点的定时任务
 * @author: zengfu
 * @create: 2024-01-18 15:19
 **/
public class PerMinute extends ApplicationEvent {

    public PerMinute(Object source) {
        super(source);
    }


}
