package com.yelink.dfs.entity.sys.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: sql对象
 * @author:
 * @time:
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class SelectSqlDTO {

    /**
     * 数据库
     */
    private String tableSchema;

    /**
     * 表名/视图名
     */
    private String tableName;

    /**
     * 数据来源类型
     */
    private String dataSourceType;

    /**
     * 查询语句的sql
     */
    private String sql;

}
