package com.yelink.dfs.service.impl.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @author 工序检验方案控制配置
 * @Date 2021/11/3 21:51
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftProcedureInspectControllerExcelDTO {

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
     * 检验类型
     */
    @ExcelProperty(value = "检验类型*")
    private String inspectTypeName;
    @ExcelIgnore
    private Integer inspectType;

    /**
     * 检验方案
     */
    @ExcelProperty(value = "检验方案")
    private String inspectSchemeNames;

    /**
     * 控制方式
     */
    @ExcelProperty(value = "控制方式")
    private String inspectMethodNames;
    @ExcelIgnore
    private String inspectMethodCodes;
    /**
     * 触发条件
     */
    @ExcelProperty(value = "触发条件")
    private String inspectTriggerConditionNames;
    @ExcelIgnore
    private String inspectTriggerConditionCodes;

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
