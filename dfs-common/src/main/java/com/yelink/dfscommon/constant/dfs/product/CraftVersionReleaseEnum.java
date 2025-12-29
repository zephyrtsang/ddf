package com.yelink.dfscommon.constant.dfs.product;


/**
 * 工艺版本管理中：生效限制范围下允许生效的个数
 * @author idea
 */
public enum CraftVersionReleaseEnum {

    /**
     */
    ONE("one", "仅一个"),
    MORE("more", "多个"),

    ;


    private final String code;
    private final String name;

    CraftVersionReleaseEnum(String code, String name) {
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
