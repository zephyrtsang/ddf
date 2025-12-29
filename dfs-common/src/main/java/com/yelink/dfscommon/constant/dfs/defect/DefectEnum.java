package com.yelink.dfscommon.constant.dfs.defect;

import org.apache.commons.lang3.StringUtils;

/**
 * 不良涉及缺陷
 *
 * @author sunwu
 * @Date 2024/2/23 11:12
 */
public enum DefectEnum {
    /**
     * Cr（Critical致命缺陷）、Ma（Major主要缺陷）、Mi（Minor次要缺陷）
     */
    CR("Cr", "致命缺陷"),
    MA("Ma", "主要缺陷"),
    MI("Mi", "次要缺陷"),
    ;

    private final String code;
    private final String name;

    DefectEnum(String code, String name) {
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
        if (StringUtils.isNotBlank(code)) {
            for (DefectEnum typeEnum : DefectEnum.values()) {
                if (typeEnum.getCode().equals(code)) {
                    return typeEnum.getName();
                }
            }
        }
        return null;
    }

    public static String getCodeByName(String name) {
        if (StringUtils.isNotBlank(name)) {
            for (DefectEnum typeEnum : DefectEnum.values()) {
                if (typeEnum.getName().equals(name)) {
                    return typeEnum.getCode();
                }
            }
        }
        return null;
    }
}
