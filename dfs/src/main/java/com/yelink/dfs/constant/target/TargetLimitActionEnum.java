package com.yelink.dfs.constant.target;

import lombok.Getter;

/**
 * 指标限制 行为
 * @author idea
 */
public enum TargetLimitActionEnum {
    /**
     * 更新
     */
    UPDATE("TL:U:"),
    /**
     * 执行
     */
    EXEC("TL:E:"),
    ;

    @Getter
    private final String redisPrefix;

    TargetLimitActionEnum(String redisPrefix) {
        this.redisPrefix = redisPrefix;
    }

}
