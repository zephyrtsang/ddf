package com.yelink.dfs.service.impl.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 工艺用料excel导入dto
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureMaterialUsedExcelDTO {

    /**
     * 工序名称
     */
    @ExcelProperty(value = "工序名称*")
    private String procedureName;
    @ExcelIgnore
    private String procedureCode;

    /**
     * 物料编码
     */
    @ExcelProperty(value = "物料编码*")
    private String materialCode;
    @ExcelIgnore
    private String materialName;
    @ExcelIgnore
    private String unit;

    /**
     * 用量
     */
    @ExcelProperty(value = "用量*")
    private String number;


    /**
     * 校验是否通过
     */
    @ExcelIgnore
    private Boolean verifyPass;

    @ExcelProperty(value = "导入结果")
    private String importResult;
}
