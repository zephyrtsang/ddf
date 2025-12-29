package com.yelink.dfs.entity;

import lombok.Builder;
import lombok.Data;

/**
 * @description: excel模板导入功能基本配置对象
 * @author: shuang
 * @time: 2022/5/11
 */
@Data
@Builder
public class ExcelTemplateSetEntity {

    /**
     * 行数
     */
    private Integer rowNum;

    /**
     * 列数
     */
    private Integer columnNum;

    /**
     * 模板版本号
     */
    private String version;

    /**
     * 表格导入形式 :单据 、 列表  等等
     */
    private String excelType;
}
