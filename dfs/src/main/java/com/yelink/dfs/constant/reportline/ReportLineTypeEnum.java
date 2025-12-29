package com.yelink.dfs.constant.reportline;


/**
 * 产线数量报工表的上报方式枚举
 * @author liangyurong
 * @date 2022-08-23
 */
public enum ReportLineTypeEnum {

    REPORT("report", "手动报工"),
    AUTO("auto", "设备采集");

    private String code;
    private String name;

    ReportLineTypeEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public static String getNameByType(String type) {
        if (type == null) {
            return null;
        }
        for (ReportLineTypeEnum en : ReportLineTypeEnum.values()) {
            if (en.code.equals(type)) {
                return en.name;
            }
        }
        return null;
    }

    public static String getTypeByName(String name) {
        if(name == null){
            return null;
        }
        for (ReportLineTypeEnum en : ReportLineTypeEnum.values()) {
            if (name.equals(en.name)) {
                return en.code;
            }
        }
        return null;
    }
}

