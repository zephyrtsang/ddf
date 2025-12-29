package com.yelink.inner.service.impl.kafka.junlan.consant;

import org.apache.commons.lang3.StringUtils;

/**
 * @description: 君兰SPI数据库字段对应枚举
 * @author: zhuang
 * @time: 2022/4/2
 */
public enum JunLanSPIDataEnum {

    /**
     * SPI数据库字段对应枚举
     */
    BAR_CODE("Symbol", "条码"),
    PANELS_QUANTITY("NgEntity", "拼板数量"),
    DEFECTIVE_COMPONENTS_QUANTITY("Reserved2byShort", "不良元件数"),
    NG_PANELS_QUANTITY("Reserved1byShort", "NG拼板数量"),
    RESULT_PATH("ResultPath", "检测结果路径"),
    ;


    private String code;
    private String name;

    JunLanSPIDataEnum(String code, String name) {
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
        for (JunLanSPIDataEnum typeEnum : JunLanSPIDataEnum.values()) {
            if (typeEnum.code.equals(code)) {
                return typeEnum.name;
            }
        }
        return null;
    }

}
