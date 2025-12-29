package com.yelink.dfs.service.impl.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.*;


/**
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftProcedureParameterExportDTO {

    @ExcelProperty(value = "工艺编码*")
    private String originCode;
    @ExcelIgnore
    private String craftCode;

    /**
     * 工序名称(此字段为工艺工序名称，饶燕生的需求写着工序名称)
     */
    @ExcelProperty(value = "工序名称*")
    private String craftProcedureName;

    /**
     * 参数编码
     */
    @ExcelProperty(value = "参数编码*")
    private String parameterCoding;
    /**
     * 参数名称
     */
    @ExcelProperty(value = "参数名称*")
    private String parameterName;

    /**
     * 参数值
     */
    @ExcelProperty(value = "参数值")
    private String parameterValue;

    /**
     * 单位
     */
    @ExcelProperty(value = "单位")
    private String unit;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;


    /**
     * 参考值上限
     */
    @ExcelProperty(value = "参考值上限")
    private Double referenceUpper;

    /**
     * 参考值下限
     */
    @ExcelProperty(value = "参考值下限")
    private Double referenceLower;

    /**
     * 设备模型id
     */
    @ExcelProperty(value = "设备类型")
    private String deviceModelName;


}
