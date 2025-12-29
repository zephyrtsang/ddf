package com.yelink.dfs.open.v1.metrics.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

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
public class TableViewCreateDTO {

    /**
     * 表名/视图名
     */
    @Schema(description = "视图名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String tableName;

    /**
     * 表注释
     */
    @Schema(description = "视图名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String tableRemark;

    /**
     * 字段
     */
    @Schema(description = "字段", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<TableFieldCreateDTO> fields;

}
