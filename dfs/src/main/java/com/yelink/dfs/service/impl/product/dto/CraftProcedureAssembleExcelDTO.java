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
public class CraftProcedureAssembleExcelDTO {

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
     * 工装编号
     */
    @ExcelProperty(value = "工装编号*")
    private String assembleCode;
    /**
     * 数量
     */
    @ExcelProperty(value = "数量*")
    private Double count;

    /**
     * 单位
     */
    @ExcelIgnore
    private String unit;
    /**
     * 工装名称
     */
    @ExcelIgnore
    private String name;
    /**
     * 工装类型
     */
    @ExcelIgnore
    private String type;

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
