package com.yelink.dfs.service.impl.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.TableField;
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
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftProcedureParameterExcelDTO {

    @ExcelProperty(value = "工艺编码*")
    private String originCode;

    @ExcelProperty(value = "版本*")
    private String version;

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
    private String optionalValue;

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
     * 排序
     */
    @ExcelProperty(value = "排序")
    private Integer sort;

    /**
     * 参考值上限
     */
    @ExcelProperty(value = "参考值上限")
    private String referenceUpperStr;
    @ExcelIgnore
    private Double referenceUpper;

    /**
     * 参考值下限
     */
    @ExcelProperty(value = "参考值下限")
    private String referenceLowerStr;
    @ExcelIgnore
    private Double referenceLower;

    /**
     * 设备模型id
     */
    @ExcelProperty(value = "设备模型名称")
    private String deviceModelName;
    @ExcelIgnore
    private Integer deviceModelId;

    /**
     * 可以为空，如果填否，则不做工序定义的工艺参数校验
     */
    @ExcelProperty(value = "是否需要进行工序定义的工艺参数校验")
    private String isCheckByProcedureDefine;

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
