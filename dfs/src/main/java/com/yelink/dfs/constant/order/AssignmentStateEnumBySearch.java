package com.yelink.dfs.constant.order;

/**
 * @author zhuang
 * @Date 2021/11/8 15:35
 */
public enum AssignmentStateEnumBySearch {

    /**
     * 派工状态
     */
    TO_BE_ASSIGNED("toBeAssigned", "待派工"),
    ASSIGNED("assigned", "已派工"),
    ;

    private String code;
    private String name;


    AssignmentStateEnumBySearch(String code, String name) {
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
