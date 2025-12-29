package com.yelink.dfscommon.constant.dfs.pushdown;

import com.yelink.dfscommon.entity.CommonEnumInterface;

/**
 * 下推单据 状态 枚举
 * @author idea
 */
public enum PushDownOrderStateEnum implements CommonEnumInterface {
    /**
     * 类型
     */
    RELEASED("生效"),
    FINISHED("完成"),
    CLOSED("关闭"),
    CANCELED("取消"),

    ;
    private final String name;


    PushDownOrderStateEnum(String name) {
        this.name = name;
    }

    @Override
    public String getCode() {
        return this.name();
    }

    @Override
    public String getName() {
        return name;
    }
}
