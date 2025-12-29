package com.yelink.dfs.constant.task;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务路由接口类型枚举
 * @author dfs-system
 * @date 2025-01-08
 */
@Getter
@AllArgsConstructor
public enum TaskRouteApiTypeEnum {

    /**
     * 路径参数类型：/xxx/{orderId}
     */
    PATH("PATH", "路径参数"),

    /**
     * 查询参数类型：/xxx?orderNumber=xxx
     */
    QUERY("QUERY", "查询参数"),

    /**
     * 请求体参数类型：POST请求体
     */
    BODY("BODY", "请求体参数");

    /**
     * 编码
     */
    private final String code;

    /**
     * 名称
     */
    private final String name;

    /**
     * 根据编码获取名称
     * @param code 编码
     * @return 名称
     */
    public static String getNameByCode(String code) {
        if (code == null) {
            return null;
        }
        for (TaskRouteApiTypeEnum typeEnum : values()) {
            if (typeEnum.getCode().equals(code)) {
                return typeEnum.getName();
            }
        }
        return null;
    }

    /**
     * 根据编码获取枚举
     * @param code 编码
     * @return 枚举
     */
    public static TaskRouteApiTypeEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (TaskRouteApiTypeEnum typeEnum : values()) {
            if (typeEnum.getCode().equals(code)) {
                return typeEnum;
            }
        }
        return null;
    }

}
