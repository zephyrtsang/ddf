package com.yelink.dfs.service.impl.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * @author
 * @Date 2021/11/3 21:51
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialInspectExcelDTO {

    /**
     * 物料编码
     */
    @ExcelProperty(value = "物料编码*")
    private String materialCode;
    @ExcelIgnore
    private Integer materialId;

    /**
     * 检验类型
     */
    @ExcelProperty(value = "检验类型*")
    private String inspectTypeName;

    /**
     * 校验方式
     */
    @ExcelProperty(value = "校验方式")
    private String inspectMethodNames;

    /**
     * 检验触发条件
     */
    @ExcelProperty(value = "检验触发条件")
    private String inspectTriggerConditionNames;

    /**
     * 校验方案
     */
    @ExcelProperty(value = "检验方案")
    private String inspectSchemeNames;
    @ExcelIgnore
    private List<Integer> inspectSchemeIds;


    /**
     * 校验是否通过
     */
    @ExcelIgnore
    private Boolean verifyPass;

    @ExcelProperty(value = "导入结果")
    private String importResult;
}
