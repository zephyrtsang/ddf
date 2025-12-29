package com.yelink.dfs.entity.sys.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 表结构创建对象
 * @author:
 * @time:
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class TableDeleteDTO {

    /**
     * 用户名
     */
    private String username;

    /**
     * 数据库
     */
    private String tableSchema;

    /**
     * 表名
     */
    private String tableName;

}
