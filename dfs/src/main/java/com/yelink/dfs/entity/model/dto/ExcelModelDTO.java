package com.yelink.dfs.entity.model.dto;

/**
 * 模型导入导出
 * @author idea
 */
public interface ExcelModelDTO {

    String getName();

    String getCode();

    String modelDesc();

    void setImportResult(String importResult);

}
