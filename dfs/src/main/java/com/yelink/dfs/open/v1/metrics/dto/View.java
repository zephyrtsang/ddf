package com.yelink.dfs.open.v1.metrics.dto;

import lombok.Data;
import lombok.ToString;

/**
 * @Description:
 * @Author: shiqid
 * @Date: 2024/6/12
 */
@Data
@ToString
public class View {

    private String tableName;

    private String viewDefinition;

}
