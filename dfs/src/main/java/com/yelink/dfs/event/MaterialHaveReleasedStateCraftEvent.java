package com.yelink.dfs.event;

import com.yelink.dfs.entity.product.CraftEntity;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 物料是否有生效状态的工艺 事件
 *
 * @author sunwu
 * @Date 2022/8/3 18:13
 */
@Getter
public class MaterialHaveReleasedStateCraftEvent extends ApplicationEvent {
    /**
     * bom
     */
    private final CraftEntity craftEntity;

    /**
     * Create a new {@code ApplicationEvent}.
     *
     * @param source the object on which the event initially occurred or with
     *               which the event is associated (never {@code null})
     */
    public MaterialHaveReleasedStateCraftEvent(Object source, CraftEntity craftEntity) {
        super(source);
        this.craftEntity = craftEntity;
    }
}
