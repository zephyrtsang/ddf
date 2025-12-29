package com.yelink.dfs.entity.sys.dto;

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
public class TableIndexDTO {

    /**
     * 索引名称
     */
    @Schema(description = "索引名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String indexName;

    /**
     * 索引字段
     */
    @Schema(description = "索引包含的字段", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> indexFields;

    /**
     * 索引类型
     */
    @Schema(description = "索引类型，UNIQUE: 唯一索引, NORMAL: 普通索引", requiredMode = Schema.RequiredMode.REQUIRED)
    private String indexType;

}
