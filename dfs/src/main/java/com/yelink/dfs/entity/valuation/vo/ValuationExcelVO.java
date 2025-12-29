package com.yelink.dfs.entity.valuation.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author idea
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValuationExcelVO {


    @ExcelProperty(value = "物料编码")
    private String materialCode;

    @ExcelProperty(value = "物料名称")
    private String materialName;

    @ExcelProperty(value = "物料规格")
    private String materialStandard;

    @ExcelProperty(value = "计价类型")
    private String valuationTypeName;

    @ExcelProperty(value = "计价方式")
    private String valuationMethodName;

    @ExcelProperty(value = "计算方式")
    private String calMethodName;

    @ExcelProperty(value = "单价")
    private BigDecimal unitPrice;

    @ExcelProperty(value = "状态")
    private String stateName;

    @ExcelProperty(value = "创建人")
    private String createByName;

    @ExcelProperty(value = "更新人")
    private String updateByName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "修改时间")
    private Date updateTime;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;


    @ExcelProperty(value = "工序名称")
    private String procedureName;

    @ExcelProperty(value = "工艺名称")
    private String craftName;
}
