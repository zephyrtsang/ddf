package com.yelink.dfs.event;

import com.yelink.dfs.entity.order.RecordWorkOrderDayCountEntity;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 已完成工单的每日统计 删除事件
 * @Author shiqidi
 */
@Getter
public class LimitWorkOrderDayCountUpdateEvent extends ApplicationEvent {


    private final RecordWorkOrderDayCountEntity newEntity;

    private final RecordWorkOrderDayCountEntity oldEntity;


    /**
     * 重写构造函数
     *
     * @param source         发生事件的对象，一般我们在发布事件时使用的是this关键字代替本类对象
     * @param oldEntity,newEntity 我们自定义的物料信息改变后的对象，该对象可以在监听内被获取
     */
    public LimitWorkOrderDayCountUpdateEvent(Object source, RecordWorkOrderDayCountEntity oldEntity, RecordWorkOrderDayCountEntity newEntity) {
        super(source);
        this.oldEntity = oldEntity;
        this.newEntity = newEntity;
    }

    public <R> List<R> getChangeProp(Function<RecordWorkOrderDayCountEntity, R> mapper) {
        return Stream.of(
                Optional.ofNullable(newEntity).map(mapper).orElse(null),
                Optional.ofNullable(oldEntity).map(mapper).orElse(null)
        ).filter(Objects::nonNull).distinct().collect(Collectors.toList());
    }


}
