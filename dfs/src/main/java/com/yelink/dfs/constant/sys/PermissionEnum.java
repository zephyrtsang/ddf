package com.yelink.dfs.constant.sys;

import lombok.Getter;

/**
 * @author idea
 */

public enum PermissionEnum {
    /**
     * 权限枚举
     */
    DATA_CLEAN("数据清除")
    ;

    PermissionEnum(String name) {
        this.name = name;
    }
    @Getter
    private final String name;
}
