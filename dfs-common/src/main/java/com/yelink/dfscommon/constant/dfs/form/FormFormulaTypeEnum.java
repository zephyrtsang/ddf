package com.yelink.dfscommon.constant.dfs.form;

import org.apache.commons.lang3.StringUtils;

/**
 * 输入方式类型
 *
 * @author xiong
 * @Date 2021/3/2 15:35
 */
public enum FormFormulaTypeEnum {

    /**
     * 类型
     */
    CHAR_CONCAT("charConcat", "字符拼接"),
    NUMBER_CAL("numberCal", "数字计算"),
    ;
    private String type;
    private String typeName;


    FormFormulaTypeEnum(String type, String typeName) {
        this.type = type;
        this.typeName = typeName;
    }

    public String getType() {
        return type;
    }

    public String getTypeName() {
        return typeName;
    }


    public static FormFormulaTypeEnum getByType(String type) {
        if (StringUtils.isBlank(type)) {
            return null;
        }
        for (FormFormulaTypeEnum modelEnum : FormFormulaTypeEnum.values()) {
            if (type.equals(modelEnum.getType())) {
                return modelEnum;
            }
        }
        return null;
    }

    public static String getNameByType(String type) {
        for (FormFormulaTypeEnum modelEnum : FormFormulaTypeEnum.values()) {
            if (modelEnum.type.equals(type)) {
                return modelEnum.typeName;
            }
        }
        return null;
    }

    public static String getTypeByName(String name) {
        for (FormFormulaTypeEnum modelEnum : FormFormulaTypeEnum.values()) {
            if (modelEnum.name().equals(name)) {
                return modelEnum.type;
            }
        }
        return null;
    }
}
