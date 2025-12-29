package com.yelink.dfs.constant.target;

/**
 * @author yangyang
 * @Description 指标数据类型
 * @Date 2022/4/19 14:40
 */
public enum TargetDataTypeEnum {
    /**
     * 数据类型
     */
    NUMERICAL_TYPE("number","数值型"),
    STRING_TYPE("string","字符型"),
    DATE_TYPE("date","日期型");


    /**
     * 字段名
     */
    private String code;
    /**
     * 字段名称
     */
    private String name;

    TargetDataTypeEnum(String code, String name) {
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
        if (code == null) {
            return null;
        }
        for (TargetDataTypeEnum stateEnum : TargetDataTypeEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum.name;
            }
        }
        return null;
    }

    public static String getCodeByName(String name) {
        for (TargetDataTypeEnum stateEnum : TargetDataTypeEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }

    public static TargetDataTypeEnum getByCode(String name) {
        for (TargetDataTypeEnum stateEnum : TargetDataTypeEnum.values()) {
            if (name.equals(stateEnum.code)) {
                return stateEnum;
            }
        }
        return null;
    }

}
