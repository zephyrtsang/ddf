package com.yelink.dfs.entity.valuation.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.valuation.ValuationCalMethodEnum;
import com.yelink.dfs.constant.valuation.ValuationConfigMethodEnum;
import com.yelink.dfs.constant.valuation.ValuationConfigTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author idea
 */
@Data
@ToString
public class ValuationConfigExcelDTO {

    /**
     * 物料编码
     */
    @ExcelProperty(value = "物料编码")
    private String materialCode;


    @ExcelProperty(value = "工艺编号")
    private String craftCode;

    @ExcelProperty(value = "工序名称")
    private String procedureName;

    /**
     * @see ValuationConfigTypeEnum
     * 计价类型
     */
    @ExcelProperty(value = "计价类型")
    private String valuationType;

    /**
     * @see ValuationConfigMethodEnum
     * 计价方式
     */
    @ExcelProperty(value = "计价方式")
    private String valuationMethod;

    @ExcelProperty(value = "计算方式")
    private String calMethodStr;
    @ExcelIgnore
    private ValuationCalMethodEnum calMethod;
    /**
     * 单价: 元/件  或 元/h
     */
    @ExcelProperty(value = "单价")
    private BigDecimal unitPrice;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

    @ExcelProperty(value = "配置方案名称")
    private String customizeName;

    @ExcelIgnore
    private Integer craftProcedureId;

    @ExcelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 校验是否通过
     */
    @ExcelIgnore
    private Boolean verifyPass;

    @ExcelProperty(value = "导入结果")
    private String importResult;


}
