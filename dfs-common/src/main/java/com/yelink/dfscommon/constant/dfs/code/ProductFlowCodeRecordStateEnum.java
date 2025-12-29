package com.yelink.dfscommon.constant.dfs.code;

/**
 * @author yangyang
 * @Date 2022/4/1 9:50
 */
public enum ProductFlowCodeRecordStateEnum {
    /**
     * 类型编码及描述
     * 0-创建 1-完成 2-失效
     */
    CREAT(0,"创建"),
    COMPLETE(1,"完成"),
    DISABLE(2,"失效"),
    FAIL(3,"失败")
    ;

    private Integer code;
    private String name;

    ProductFlowCodeRecordStateEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public static String getNameByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ProductFlowCodeRecordStateEnum stateEnum : ProductFlowCodeRecordStateEnum.values()) {
            if (stateEnum.code.equals(code)) {
                return stateEnum.name;
            }
        }
        return null;
    }

    public static Integer getCodeByName(String name) {
        for (ProductFlowCodeRecordStateEnum stateEnum : ProductFlowCodeRecordStateEnum.values()) {
            if (name.equals(stateEnum.name)) {
                return stateEnum.code;
            }
        }
        return null;
    }
}
