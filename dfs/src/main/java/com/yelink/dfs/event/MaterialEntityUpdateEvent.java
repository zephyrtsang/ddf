package com.yelink.dfs.event;

import com.yelink.dfs.entity.product.MaterialEntity;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * @description: 物料数据变更事件
 * @author: shuang
 * @time: 2022/7/15
 */
@Getter
public class MaterialEntityUpdateEvent extends ApplicationEvent {

    /**
     * 物料基本信息改变后的对象
     */
    private final MaterialEntity materialEntity;


    /**
     * 重写构造函数
     *
     * @param source         发生事件的对象，一般我们在发布事件时使用的是this关键字代替本类对象
     * @param materialEntity 我们自定义的物料信息改变后的对象，该对象可以在监听内被获取
     */
    public MaterialEntityUpdateEvent(Object source, MaterialEntity materialEntity) {
        super(source);
        this.materialEntity = materialEntity;
    }


}
