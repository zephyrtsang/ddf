package com.yelink.dfs.service.impl.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @author
 * @Date 2021/11/3 21:51
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftProcedureHumanResourcesExcelDTO {

    @ExcelProperty(value = "工艺编码*")
    private String originCode;

    @ExcelIgnore
    private String craftCode;
    @ExcelIgnore
    private Integer craftId;

    /**
     * 工序名称(此字段为工艺工序名称，饶燕生的需求写着工序名称)
     */
    @ExcelProperty(value = "工序名称*")
    private String craftProcedureName;
    /**
     * 工艺工序id
     */
    @ExcelIgnore
    private Integer craftProcedureId;

    /**
     * 岗位编码
     */
    @ExcelProperty(value = "岗位编码*")
    private String positionCode;
    /**
     * 岗位id
     */
    @ExcelIgnore
    private Integer positionId;
    /**
     * 岗位名称
     */
    @ExcelIgnore
    private String positionName;
    /**
     * 岗位级别
     */
    @ExcelIgnore
    private String positionLevel;


    /**
     * 用量
     */
    @ExcelProperty(value = "数量")
    private Double count;

    @ExcelProperty(value = "唯一标识符")
    private String uniCode;


    /**
     * 校验是否通过
     */
    @ExcelIgnore
    private Boolean verifyPass;

    @ExcelProperty(value = "导入结果")
    private String importResult;
}
