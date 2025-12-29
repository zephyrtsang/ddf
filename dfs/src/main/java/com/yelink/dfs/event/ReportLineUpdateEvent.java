package com.yelink.dfs.event;

import com.yelink.dfs.entity.target.record.ReportLineEntity;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 已完成工单的每日统计 变更事件
 * @Author shiqidi
 */
@Getter
public class ReportLineUpdateEvent extends ApplicationEvent {

    /**
     * 物料基本信息改变后的对象
     */
    private final ReportLineEntity oldEntity;
    private final ReportLineEntity newEntity;


    /**
     * 重写构造函数
     *
     * @param source         发生事件的对象，一般我们在发布事件时使用的是this关键字代替本类对象
     * @param oldEntity,newEntity 我们自定义的物料信息改变后的对象，该对象可以在监听内被获取
     */
    public ReportLineUpdateEvent(Object source, ReportLineEntity oldEntity, ReportLineEntity newEntity) {
        super(source);
        this.oldEntity = oldEntity;
        this.newEntity = newEntity;
    }


}
