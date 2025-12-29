package com.yelink.dfs.constant.maintain;


/**
 * @Description: 质检方案状态枚举
 * @Author: zhengfu
 * @Date: 2020/12/5
 */
public enum MaintainSchemeStatusEnum {

    /**
     * 状态编码及描述
     * 0-创建 1-生效
     */
    CREATE(0, "创建"),
    RELEASED(1, "生效");

    private int code;
    private String name;

    MaintainSchemeStatusEnum(int code, String name) {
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
        for (MaintainSchemeStatusEnum stateEnum : MaintainSchemeStatusEnum.values()) {
            if (stateEnum.code == code) {
                return stateEnum.name;
            }
        }
        return null;
    }

    public static Integer getCodeByName(String name) {
        for (MaintainSchemeStatusEnum stateEnum : MaintainSchemeStatusEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }
}
