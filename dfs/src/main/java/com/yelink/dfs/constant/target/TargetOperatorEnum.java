package com.yelink.dfs.constant.target;

import org.apache.commons.lang3.StringUtils;

/**
 * @author yangyang
 * @Date 2022/1/20 10:31
 */
public enum TargetOperatorEnum {

    /**
     * 设备运行状态配置公式的运算符 =、>、>=、<、<=、介于(包含边界)、介于(不包含边界)
     */
    EQUAL("=", "等于"),
    BIG(">", "大于"),
    SMALL("<", "小于"),
    BIG_EQU(">=", "大于等于"),
    SMALL_EQUAL("<=", "小于等于"),
    BETWEEN("<=<=","介于(包含边界)"),
    BETWEEN_EX("<<", "介于(不包含边界)");

    private String code;
    private String name;

    TargetOperatorEnum(String code, String name) {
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
        for (TargetOperatorEnum stateEnum : TargetOperatorEnum.values()) {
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
        for (TargetOperatorEnum stateEnum : TargetOperatorEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }
}
