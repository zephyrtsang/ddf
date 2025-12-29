package com.yelink.dfs.entity.order.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author shenzm
 * @Date 2022-11-03 21:00
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CustomerMaterialListImportDTO {

    /**
     * 客户编码
     */
    @ExcelProperty(value = "客户编码")
    private String customerCode;

    /**
     * 客户物料清单状态
     */
    @ExcelProperty(value = "状态")
    private String stateName;

    /**
     * 物料编码
     */
    @ExcelProperty(value = "物料编码")
    private String materialCode;

    /**
     * 客户物料编码
     */
    @ExcelProperty(value = "客户物料编码")
    private String customerMaterialCode;

    /**
     * 客户物料名称
     */
    @ExcelProperty(value = "客户物料名称")
    private String customerMaterialName;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * 备注
     */
    @ExcelProperty(value = "价格")
    private String price;

    @ExcelProperty(value = "扩展字段1")
    private String customerMaterialExtendFieldOne;

    @ExcelProperty(value = "扩展字段2")
    private String customerMaterialExtendFieldTwo;

    @ExcelProperty(value = "扩展字段3")
    private String customerMaterialExtendFieldThree;

    @ExcelProperty(value = "扩展字段4")
    private String customerMaterialExtendFieldFour;

    @ExcelProperty(value = "扩展字段5")
    private String customerMaterialExtendFieldFive;

    @ExcelProperty(value = "扩展字段6")
    private String customerMaterialExtendFieldSix;

    @ExcelProperty(value = "扩展字段7")
    private String customerMaterialExtendFieldSeven;

    @ExcelProperty(value = "扩展字段8")
    private String customerMaterialExtendFieldEight;

    @ExcelProperty(value = "扩展字段9")
    private String customerMaterialExtendFieldNine;

    @ExcelProperty(value = "扩展字段10")
    private String customerMaterialExtendFieldTen;


    @ExcelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 导出结果
     */
    @ExcelProperty(value = "导出结果")
    private String result;

}
