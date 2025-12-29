package com.yelink.dfscommon.constant.dfs.product;


/**
 * 工艺版本管理中：生效限制范围
 * @author idea
 */
public enum CraftVersionLimitRangeEnum {

    /**
     */
    SAME_NAME("sameName", "同名称"),
    SAME_MATERIAL("sameMaterial", "同物料"),

    ;


    private final String code;
    private final String name;

    CraftVersionLimitRangeEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

}
