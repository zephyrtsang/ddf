package com.yelink.dfs.event;

import com.yelink.dfs.entity.product.BomEntity;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 物料是否有生效状态的bom 事件
 *
 * @author sunwu
 * @Date 2022/8/3 16:36
 */
@Getter
public class MaterialHaveReleasedStateBomEvent extends ApplicationEvent {
    /**
     * bom 状态改变后的状态
     */
    private final BomEntity bomEntity;

    /**
     * Create a new {@code ApplicationEvent}.
     *
     * @param source the object on which the event initially occurred or with
     *               which the event is associated (never {@code null})
     */
    public MaterialHaveReleasedStateBomEvent(Object source, BomEntity bomEntity) {
        super(source);
        this.bomEntity = bomEntity;
    }
}
