package com.yelink.dfs.constant.target;


/**
 * 精制的AI向量化信息
 * @author idea
 */
public enum JingzhiVectorEnum {

    TABLE_QUERY_EXAMPLE("TABLE_QUERY_EXAMPLE", "问答用例"),
    DIAGRAM_EXAMPLE("DIAGRAM_EXAMPLE", "绘图用例"),
    TABLE_VECTOR("TABLE_VECTOR", "指标表名提示词"),
    ;

    /**
     * 类型
     */
    public final String code;
    /**
     *
     */
    public final String name;

    private volatile boolean trigger;

    JingzhiVectorEnum(String code, String name) {
        this.code = code;
        this.name = name;
        this.trigger = false;
    }

    public String getPath() {
        return String.format("template/metrics/%s.xlsx", name);
    }
    public String getFilename() {
        return String.format("%s.xlsx", name);
    }

    public void use() {
        trigger = true;
    }

    public boolean needTrigger() {
        return trigger;
    }
}
