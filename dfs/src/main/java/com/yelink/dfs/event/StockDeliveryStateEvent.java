package com.yelink.dfs.event;

import com.yelink.dfs.entity.stock.StockDeliveryEntity;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * @description: 发货状态改变事件
 * @author: shuang
 * @time: 2022/2/11
 */
@Getter
public class StockDeliveryStateEvent extends ApplicationEvent {

    /**
     * 发货单状态改变后的对象
     */
    private final StockDeliveryEntity stockDeliveryEntity;


    /**
     * 重写构造函数
     *
     * @param source              发生事件的对象，一般我们在发布事件时使用的是this关键字代替本类对象
     * @param stockDeliveryEntity 我们自定义的发货单状态改变后的对象，该对象可以在监听内被获取
     */
    public StockDeliveryStateEvent(Object source, StockDeliveryEntity stockDeliveryEntity) {
        super(source);
        this.stockDeliveryEntity = stockDeliveryEntity;
    }


}
