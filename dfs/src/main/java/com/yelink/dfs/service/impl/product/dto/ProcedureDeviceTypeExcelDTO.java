package com.yelink.dfs.service.impl.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 工艺设备类型excel导入dto
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureDeviceTypeExcelDTO {

    /**
     * 工序名称
     */
    @ExcelProperty(value = "工序名称*")
    private String procedureName;
    @ExcelIgnore
    private String procedureCode;

    /**
     * 设备类型
     */
    @ExcelProperty(value = "设备类型名称*")
    private String deviceTypeName;
    @ExcelIgnore
    private Integer deviceModelId;

    /**
     * 用量
     */
    @ExcelProperty(value = "用量*")
    private String number;

    @ExcelProperty(value = "配方号")
    private String formulaNum;


    /**
     * 校验是否通过
     */
    @ExcelIgnore
    private Boolean verifyPass;

    @ExcelProperty(value = "导入结果")
    private String importResult;
}
