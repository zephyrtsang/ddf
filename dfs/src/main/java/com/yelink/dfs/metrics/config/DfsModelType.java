package com.yelink.dfs.metrics.config;

import com.yelink.metrics.core.constant.ModelType;
import lombok.Getter;

/**
 * @author idea
 */

public enum DfsModelType implements ModelType {
    /**
     *
     */
    ALARM( "alarmTarget", "告警"),


    ;
    @Getter
    public final String name;
    @Getter
    public final String code;

    DfsModelType(String code, String name) {
        this.code = code;
        this.name = name;
    }
}