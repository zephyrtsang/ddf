package com.yelink.dfs.service.impl.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 工艺参数excel导入dto
 * @author
 * @Date 2021/11/3 21:51
 */
/**
 * 校验是否通过
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureDefectExcelDTO {

    /**
     * 工序定义名称
     */
    @ExcelProperty(value = "工序名称*")
    private String procedureName;
    @ExcelIgnore
    private String procedureCode;

    /**
     * 不良代号
     */
    @ExcelProperty(value = "不良代号*")
    private String defectCode;
    /**
     * 不良项目id
     */
    @ExcelIgnore
    private Integer defectDefineId;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;


    /**
     * 校验是否通过
     */
    @ExcelIgnore
    private Boolean verifyPass;

    @ExcelProperty(value = "导入结果")
    private String importResult;
}
