package com.yelink.dfs.open.v1.metrics.dto;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class TableColumn {

    private String columnName;

    private String columnType;

    private String columnDefault;

    private String columnComment;

}
