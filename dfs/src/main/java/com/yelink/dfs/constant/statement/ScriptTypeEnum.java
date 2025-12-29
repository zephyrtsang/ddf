package com.yelink.dfs.constant.statement;

/**
 * @author sunwu
 * @Date 2024/7/9 17:19
 */
public enum ScriptTypeEnum {
    /**
     * 状态编码及描述
     */
    JS("js", "js脚本"),
    JAVA("java", "java脚本"),
            ;

    private final String code;
    private final String name;

    ScriptTypeEnum(String code, String name) {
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
