package com.yelink.dfs.constant.target;

/**
 * @author zhuang
 * @description 指标显示类型
 * @Date 2021/6/1
 */
public enum TargetShowTypeEnum {

    /**
     * 显示类型（1-APP 2-Web 3-APP和Web）
     */
    APP(1, "app"),
    WEB(2, "web"),
    APP_AND_WEB(3, "all");

    private int code;
    private String type;

    TargetShowTypeEnum(int code, String type) {
        this.code = code;
        this.type = type;
    }

    public int getCode() {
        return code;
    }

    public String getType() {
        return type;
    }

    public static String getTypeByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (TargetShowTypeEnum targetShowTypeEnum : TargetShowTypeEnum.values()) {
            if (targetShowTypeEnum.code == code) {
                return targetShowTypeEnum.type;
            }
        }
        return null;
    }

}
