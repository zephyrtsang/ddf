package com.yelink.dfs.service.impl.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.*;


/**
 * @author
 * @Date 2021/11/3 21:51
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftProcedureAssembleExportDTO {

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
     * 工装编号
     */
    @ExcelProperty(value = "工装编号*")
    private String assembleCode;

    @ExcelProperty(value = "工装类型")
    private String processAssemblyType;
    /**
     * 用量
     */
    @ExcelProperty(value = "数量*")
    private Double count;

    @ExcelProperty(value = "子项单位")
    private String unit;

}
