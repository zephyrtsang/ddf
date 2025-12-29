package com.yelink.dfs.constant.target;

/**
 * @author huangxiaocheng
 * @description 指标值类型 1-数字 2-字符
 * @Date 2021/6/1
 */
public enum TargetDictDataTypeEnum {

    /**
     * 指标值类型 1-数字 2-字符
     */

    FIGURE("1", "数字"),
    CHARACTER("2", "字符");

    private String code;
    private String type;

    TargetDictDataTypeEnum(String code, String type) {
        this.code = code;
        this.type = type;
    }

    public String getCode() {
        return code;
    }

    public String getType() {
        return type;
    }

    public static String getTypeByCode(String code) {
        if (code == null) {
            return null;
        }
        for (TargetDictDataTypeEnum targetShowTypeEnum : TargetDictDataTypeEnum.values()) {
            if (targetShowTypeEnum.code.equals(code)) {
                return targetShowTypeEnum.type;
            }
        }
        return null;
    }

}
