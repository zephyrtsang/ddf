package com.yelink.dfscommon.constant.dfs.product;


/**
 * @Description: BOM版本管理中同物料允许生效个数
 * @Author: zhengfu
 * @Date: 2020/12/5
 */
public enum BomVersionReleaseEnum {

    /**
     */
    ONE("one", "仅一个"),
    MORE("more", "多个"),

    ;


    private String code;
    private String name;

    BomVersionReleaseEnum(String code, String name) {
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
