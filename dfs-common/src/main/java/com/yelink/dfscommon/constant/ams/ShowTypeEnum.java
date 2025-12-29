package com.yelink.dfscommon.constant.ams;


/**
 * @author xiong
 * @Date 2021/3/2 15:35
 */
public enum ShowTypeEnum {

    /**
     * 类型
     */
    ORDER("order", "单据"),
    MATERIAL("material", "物料");

    private String type;
    private String typeName;


    ShowTypeEnum(String type, String typeName) {
        this.type = type;
        this.typeName = typeName;
    }

    public String getType() {
        return type;
    }

    public String getTypeName() {
        return typeName;
    }

}
