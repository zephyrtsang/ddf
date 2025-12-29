package com.yelink.dfs.constant.target;

import com.yelink.dfscommon.entity.CommonEnumInterface;
import lombok.Getter;


/**
 * 指标阈值 触发类型
 * @author idea
 */
public enum TargetThresholdTriggerTypeEnum implements CommonEnumInterface {
    /**
     * 触发类型
     */
    CONSTANT("固定值"),
    INTERFACE("按接口"),
    CRAFT_PROCEDURE("按工艺工序");

    /**
     * 字段名称
     */
    @Getter
    private final String name;

    TargetThresholdTriggerTypeEnum(String name) {
        this.name = name;
    }

    @Override
    public String getCode() {
        return name();
    }

}
