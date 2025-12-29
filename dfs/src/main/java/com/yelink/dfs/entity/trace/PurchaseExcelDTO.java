package com.yelink.dfs.entity.trace;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author
 * @Date 2021/11/3 21:51
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseExcelDTO {

    /**
     * 采购单号
     */
    @ExcelProperty(value = "采购单号")
    private String purchaseCode;

    /**
     * 状态
     */
    @ExcelProperty(value = "状态")
    private String stateName;

    /**
     * 采购类型（正常采购：0，临时采购：1）
     */
    @ExcelProperty(value = "采购类型")
    private String purchaseTypeName;

    /**
     * 供应商编码
     */
    @ExcelProperty(value = "供应商编码")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @ExcelProperty(value = "供应商名称")
    private String supplierName;

    /**
     * 供应商联系方式
     */
    @ExcelProperty(value = "供应商联系方式")
    private String supplierPhone;

    /**
     * 供应商地址
     */
    @ExcelProperty(value = "供应商地址")
    private String supplierAddr;

    /**
     * 采购需求编号
     */
    @ExcelProperty(value = "采购需求编号")
    private String requestCode;

    /**
     * 采购员
     */
    @ExcelProperty(value = "采购员")
    private String buyerNickname;

    /**
     * 采购员联系方式
     */
    @ExcelProperty(value = "采购员联系方式")
    private String buyerPhone;

    /**
     * 创建人
     */
    @ExcelProperty(value = "创建人")
    private String createByNickname;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 计划采购时间
     */
    @ExcelProperty(value = "计划采购时间")
    private Date planTime;

    /**
     * 实际采购时间
     */
    @ExcelProperty(value = "实际采购时间")
    private Date realTime;

}
