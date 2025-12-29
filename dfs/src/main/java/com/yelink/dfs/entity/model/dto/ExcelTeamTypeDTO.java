package com.yelink.dfs.entity.model.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfs.service.excel.excel.BaseExcelImportDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 班组类型导入导出
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class ExcelTeamTypeDTO extends BaseExcelImportDTO {

    @ExcelProperty("*班组类型名称")
    private String typeDefName;

}
