package com.yelink.dfs.constant.target;

import org.apache.commons.lang3.StringUtils;

/**
 * @author yangyang
 * @Date 2022/1/21 17:05
 */
public enum TargetMethodsEnum {
    /**
     * 添加 不存在的自动指标 的方法名
     */
    COMMON_COLLECTOR("commonCollectorAutoCollect", "自动采集"),
    CUSTOM("custom","自定义");

    private String code;
    private String name;

    TargetMethodsEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public static String getNameByCode(String code) {
        if (StringUtils.isBlank(code)) {
            return null;
        }
        for (TargetMethodsEnum stateEnum : TargetMethodsEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum.name;
            }
        }
        return null;
    }

    public static String getCodeByName(String name) {
        if (StringUtils.isBlank(name)) {
            return null;
        }
        for (TargetMethodsEnum stateEnum : TargetMethodsEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }
}
