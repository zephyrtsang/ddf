package com.yelink.dfscommon.constant.ams;

/**
 * @Description: 采购需求单状态枚举
 * @Author: zhuagnweiqin
 * @Date: 2021/04/09
 */
public enum RequestStateEnum {

    /**
     * 状态编码及描述
     * 创建1-生效4-完成5-关闭6-取消7
     */
    CREATE(1, "创建"),
    RELEASED(4, "生效"),
    FINISHED(5, "完成"),
    CLOSED(6, "关闭"),
    CANCELED(7, "取消");

    private int code;
    private String name;

    RequestStateEnum(int code, String name) {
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
        for (RequestStateEnum stateEnum : RequestStateEnum.values()) {
            if (stateEnum.code == code) {
                return stateEnum.name;
            }
        }
        return null;
    }

}
