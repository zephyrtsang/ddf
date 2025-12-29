package com.yelink.dfs.open.v1.metrics.dto;

import com.yelink.dfs.entity.sys.dto.TableIndexDTO;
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
public class TableCreateDTO {

    /**
     * 表名/视图名
     */
    @Schema(description = "表名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String tableName;

    /**
     * 表注释
     */
    @Schema(description = "表名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String tableRemark;

    /**
     * 字段
     */
    @Schema(description = "表字段", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<TableFieldCreateDTO> fields;


    @Schema(description = "表索引", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<TableIndexDTO> indexDTOs;


}
