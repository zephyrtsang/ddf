package com.yelink.dfs.constant.target;

import org.apache.commons.lang3.StringUtils;

/**
 * @author yangyang
 * @Date 2022/1/20 10:54
 */
public enum TargetSymbolEnum {
    /**
     * 指标状态值相连的符号 且 或
     */
    AND("and", "且"),
    OR("or", "或");

    private String code;
    private String name;

    TargetSymbolEnum(String code, String name) {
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
        for (TargetSymbolEnum stateEnum : TargetSymbolEnum.values()) {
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
        for (TargetSymbolEnum stateEnum : TargetSymbolEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }
}
