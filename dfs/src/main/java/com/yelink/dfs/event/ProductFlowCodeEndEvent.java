package com.yelink.dfs.event;

import com.yelink.dfs.entity.code.dto.ProductFlowCodeEndDTO;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 流水码结束时间
 * @author idea
 */
@Getter
public class ProductFlowCodeEndEvent extends ApplicationEvent {
    private final ProductFlowCodeEndDTO dto;

    /**
     * 重写构造函数
     *
     * @param source         发生事件的对象，一般我们在发布事件时使用的是this关键字代替本类对象
     * @param dto  我们自定义的物料信息改变后的对象，该对象可以在监听内被获取
     */
    public ProductFlowCodeEndEvent(Object source, ProductFlowCodeEndDTO dto) {
        super(source);
        this.dto = dto;
    }

}
