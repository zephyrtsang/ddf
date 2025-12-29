package com.yelink.dfs.event;

import com.yelink.dfs.entity.order.RecordWorkOrderDayCountEntity;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 已完成工单的每日统计 变更事件
 * @Author shiqidi
 */
@Getter
public class LimitWorkOrderDayCountDeleteEvent extends ApplicationEvent {

    /**
     * 物料基本信息改变后的对象
     */
    private final List<RecordWorkOrderDayCountEntity> deleteList;


    /**
     * 重写构造函数
     *
     * @param source         发生事件的对象，一般我们在发布事件时使用的是this关键字代替本类对象
     * @param deleteList 我们自定义的物料信息改变后的对象，该对象可以在监听内被获取
     */
    public LimitWorkOrderDayCountDeleteEvent(Object source, List<RecordWorkOrderDayCountEntity> deleteList) {
        super(source);
        this.deleteList = deleteList;
    }


    public <R> List<R> getChangeProp(Function<RecordWorkOrderDayCountEntity, R> mapper) {
        return deleteList.stream().map(mapper).filter(Objects::nonNull).distinct().collect(Collectors.toList());
    }
}
