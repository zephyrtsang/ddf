package com.yelink.dfs.entity.model.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfs.service.excel.excel.BaseExcelImportDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 模型导入导出
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class ExcelTeamDTO extends BaseExcelImportDTO {

    /**
     * 班组编号
     */
    @ExcelProperty(value = {"*班组编号", "班组编号"})
    private String teamCode;
    /**
     * 班组名称
     */
    @ExcelProperty(value = "*班组名称")
    private String teamName;

    /**
     * 班组类型名称
     */
    @ExcelProperty(value = "*班组类型名称")
    private String teamTypeName;


    @ExcelProperty(value = "*班组长")
    private String leaderNickName;

    /**
     * 是否支持维修
     */
    @ExcelProperty(value = "是否支持维修")
    private String isSchemeStr;


    @ExcelProperty(value = "维修方案")
    private String schemeName;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

}
