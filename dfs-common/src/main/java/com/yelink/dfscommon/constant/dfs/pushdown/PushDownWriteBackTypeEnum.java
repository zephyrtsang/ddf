package com.yelink.dfscommon.constant.dfs.pushdown;

import com.yelink.dfscommon.entity.CommonEnumInterface;

/**
 * 下推反写类型
 * @author idea
 */
public enum PushDownWriteBackTypeEnum implements CommonEnumInterface {
    /**
     * 类型
     */
    STATE("状态"),
    DIY("自定义"),

    ;
    private final String name;


    PushDownWriteBackTypeEnum(String name) {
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
