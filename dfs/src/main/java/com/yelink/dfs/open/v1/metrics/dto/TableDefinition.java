package com.yelink.dfs.open.v1.metrics.dto;

import lombok.Builder;
import lombok.Data;

/**
 * @Description:
 * @Author: shiqid
 * @Date: 2024/6/12
 */
@Data
@Builder
public class TableDefinition {

    private String tableName;

    private String definition;

}
