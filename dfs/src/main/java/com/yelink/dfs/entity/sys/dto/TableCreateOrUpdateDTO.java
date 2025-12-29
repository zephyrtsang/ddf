package com.yelink.dfs.entity.sys.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
public class TableCreateOrUpdateDTO {

    /**
     * 用户名
     */
    private String username;

    /**
     * 数据库
     */
    private String tableSchema;

    /**
     * 表名/视图名
     */
    @Schema(description = "表名/视图名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String tableName;

    /**
     * 表注释
     */
    private String tableRemark;

    /**
     * 字段
     */
    @Schema(description = "字段", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<TableFieldDTO> fields;

    /**
     * 表索引
     */
    private List<TableIndexDTO> indexDTOs;

    /**
     * 是否自动转换计算
     */
    @JsonIgnore
    private Boolean smartCal;
}
