package com.yelink.dfscommon.constant.dfs.barcode;


import java.util.Map;

/**
 * @Description: 其他打印类型枚举
 * @Author: zhengfu
 * @Date: 2020/12/5
 */
public enum OtherPrintTypeEnum {

    /**
     * 类型编码及描述
     */
    USER_INFO("userInfo", "员工信息"),
    DEVICE("device", "设备标签"),
    ;

    private String code;
    private String name;
    public static Map<String, String> map;

    OtherPrintTypeEnum(String code, String name) {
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
        for (OtherPrintTypeEnum stateEnum : OtherPrintTypeEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum.name;
            }
        }
        return null;
    }

    public static String getCodeByName(String name) {
        for (OtherPrintTypeEnum stateEnum : OtherPrintTypeEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }

}
