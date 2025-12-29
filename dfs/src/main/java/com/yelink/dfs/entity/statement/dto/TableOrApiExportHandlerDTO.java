package com.yelink.dfs.entity.statement.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author sunwu
 * @Date 2024/6/26 20:38
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TableOrApiExportHandlerDTO {
    /**
     * sheet名称
     */
    private String templateSheetName;
    /**
     * sheet头
     */
    private List<List<String>> head;

    private String sourceCode;
    private String authorization;
    private String tableSchema;
    private String tableName;
    private String exportSelect;
}
