package com.yelink.dfs.entity.common;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfscommon.constant.ResponseException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Objects;

/**
 * @description: excel表格导入配置数据模板
 * @author: shuang
 * @time: 2023/1/3
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExcelTemplateSetDTO {

    /**
     * 行数
     */
    @ExcelProperty(value = "原始数据块行数")
    private Integer rowNum;

    /**
     * 列数
     */
    @ExcelProperty(value = "原始数据块列数*")
    private Integer columnNum;

    /**
     * 模板版本号
     */
    @ExcelProperty(value = "模板版本号*")
    private String version;

    /**
     * 表格导入形式 :单据 、 列表  等等
     */
    @ExcelProperty(value = "导入数据模式*")
    private String excelType;

    /**
     * 起始行数
     */
    @ExcelProperty(value = "起始行数")
    private Integer startLine = 3;

    public Integer getStartLine() {
        if (Objects.isNull(startLine) || startLine < 1) {
            throw new ResponseException("起始行数填写有误");
        }
        return startLine;
    }
}
