package com.yelink.dfs.constant.target;

/**
 * @author xiong
 * @Date 2021/5/28 17:05
 */
public enum TargetTypeEnum {
    /**
     * 状态编码及描述
     * 1-生产数据指标 2-设备管理指标
     */
    PRODUCTION(1, "生产数据指标"),
    ADMINISTRATION(2, "设备管理指标"),
    MERGE(3, "设备管理指标&设备管理指标");

    private int code;
    private String name;

    TargetTypeEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public static String getNameByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (TargetTypeEnum targetTypeEnum : TargetTypeEnum.values()) {
            if (targetTypeEnum.code == code) {
                return targetTypeEnum.name;
            }
        }
        return null;
    }

    public static Integer getCodeByName(String name) {
        for (TargetTypeEnum targetTypeEnum : TargetTypeEnum.values()) {
            if (name.equals(targetTypeEnum.name)) {
                return targetTypeEnum.code;
            }
        }
        return null;
    }
}
