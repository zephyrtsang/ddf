package com.yelink.dfscommon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;
import java.util.Optional;

/**
 * 删除表数据的入参
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DataDelSchema {

    /**
     * 库名
     */
    private String tableSchema;
    /**
     * 表名
     */
    private String tableName;

    /**
     * 表注释
     */
    private String tableNickName;

    /**
     * 原始表的字段名 eg: 工艺工序id craft_procedure_id
     */
    private String originColumnName;

    /**
     * 用于解决相关表同义不同名的场景
     * 当前表的字段名 eg: 工艺工序id procedure_id
     */
    private String columnName;

    private List<Object> values;

    public String getColumnName() {
        return Optional.ofNullable(columnName).orElse(originColumnName);
    }

    public String getTableSchema() {
        return Optional.ofNullable(tableSchema).orElse("dfs");
    }
}
