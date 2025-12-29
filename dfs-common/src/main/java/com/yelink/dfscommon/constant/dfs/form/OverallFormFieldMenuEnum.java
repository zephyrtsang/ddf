package com.yelink.dfscommon.constant.dfs.form;

import org.apache.commons.lang3.StringUtils;

/**
 * 全局表单字段菜单配置
 *
 * @author xiong
 * @Date 2021/3/2 15:35
 */
public enum OverallFormFieldMenuEnum {

    /**
     * 类型
     */
    MATERIAL_EXTEND_CONF("materialExtendConf", "物料扩展字段"),
    ;
    private String type;
    private String typeName;


    OverallFormFieldMenuEnum(String type, String typeName) {
        this.type = type;
        this.typeName = typeName;
    }

    public String getType() {
        return type;
    }

    public String getTypeName() {
        return typeName;
    }


    public static OverallFormFieldMenuEnum getByType(String type) {
        if (StringUtils.isBlank(type)) {
            return null;
        }
        for (OverallFormFieldMenuEnum modelEnum : OverallFormFieldMenuEnum.values()) {
            if (type.equals(modelEnum.getType())) {
                return modelEnum;
            }
        }
        return null;
    }

    public static String getNameByType(String type) {
        for (OverallFormFieldMenuEnum modelEnum : OverallFormFieldMenuEnum.values()) {
            if (modelEnum.type.equals(type)) {
                return modelEnum.typeName;
            }
        }
        return null;
    }

    public static String getTypeByName(String name) {
        for (OverallFormFieldMenuEnum modelEnum : OverallFormFieldMenuEnum.values()) {
            if (modelEnum.name().equals(name)) {
                return modelEnum.type;
            }
        }
        return null;
    }
}
