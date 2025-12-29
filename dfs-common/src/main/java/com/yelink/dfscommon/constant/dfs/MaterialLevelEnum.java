package com.yelink.dfscommon.constant.dfs;


/**
 * @Description: 物料等级枚举
 * @Author: zhuangwq
 * @Date: 2020/12/5
 */
public enum MaterialLevelEnum {

    /**
     */
    A("A", "A"),
    B("B", "B"),
    C("C", "C"),

    ;

    private String code;
    private String name;

    MaterialLevelEnum(String code, String name) {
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
