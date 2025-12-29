package com.yelink.dfs.entity.target.dto;

/**
 * @author idea
 * 精制 变更表状态
 */
public class JingzhiTableStatusDTO {

    /**
     * 状态，1: 启用；0: 禁用
     */
    private Integer isEnabled;

    /**
     * 表名
     */
    private String tableName;

    public Integer getIsEnabled() {
        return isEnabled;
    }

    public void setIsEnabled(Integer isEnabled) {
        this.isEnabled = isEnabled;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    @Override
    public String toString() {
        return "JingzhiTableStatusDTO{" +
                "isEnabled=" + isEnabled +
                ", tableName='" + tableName + '\'' +
                '}';
    }
}
