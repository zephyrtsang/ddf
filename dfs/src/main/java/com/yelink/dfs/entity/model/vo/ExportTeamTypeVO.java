package com.yelink.dfs.entity.model.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import lombok.ToString;

/**
 * 班组类型导入导出
 * @author idea
 */
@Data
@ToString
public class ExportTeamTypeVO {

    @ExcelProperty("*班组类型名称")
    private String typeDefName;

}
