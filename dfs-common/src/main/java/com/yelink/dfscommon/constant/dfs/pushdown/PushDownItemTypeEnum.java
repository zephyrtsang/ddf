package com.yelink.dfscommon.constant.dfs.pushdown;

import com.yelink.dfscommon.entity.CommonEnumInterface;

/**
 * 下推项 类型枚举
 * @author idea
 */
public enum PushDownItemTypeEnum implements CommonEnumInterface {
    /**
     * 类型
     */
    RULE("规则"),
    WRITE_BACK("反写"),
    VERIFY("校验"),

    ;
    private final String name;


    PushDownItemTypeEnum(String name) {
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
