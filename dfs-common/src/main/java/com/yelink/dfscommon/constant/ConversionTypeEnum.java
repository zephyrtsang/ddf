package com.yelink.dfscommon.constant;

import com.baomidou.mybatisplus.annotation.EnumValue;
import org.apache.commons.lang3.StringUtils;

/**
 * @Description: 转换类型枚举
 * @Author: AI Assistant
 * @Date: 2024/01/01
 */
public enum ConversionTypeEnum {

    /**
     * auto-自动换算  manual-手动填写
     */
    AUTO("auto", "自动换算"),
    MANUAL("manual", "手动填写"),
    ;

    @EnumValue
    private String code;
    private String name;

    ConversionTypeEnum(String code, String name) {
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
        for (ConversionTypeEnum typeEnum : ConversionTypeEnum.values()) {
            if (typeEnum.code.equals(code)) {
                return typeEnum.name;
            }
        }
        return null;
    }

    public static String getCodeByName(String name) {
        if (StringUtils.isBlank(name)) {
            return null;
        }
        for (ConversionTypeEnum typeEnum : ConversionTypeEnum.values()) {
            if (typeEnum.name.equals(name)) {
                return typeEnum.code;
            }
        }
        return null;
    }

}

