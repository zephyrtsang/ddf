package com.yelink.dfs.entity.code.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author yangyang
 * @Date 2022/4/1 10:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductFlowCodeExportDTO {

    /**
     * 生产流水码
     */
    @ExcelProperty("单品码")
    private String productFlowCode;

    /**
     * 类型名称
     */
    @ExcelProperty("单品类型")
    private String typeName;

    /**
     * 物料编码
     */
    @ExcelProperty("物料编码")
    private String materialCode;

    /**
     * 物料名称
     */
    @ExcelProperty("物料名称")
    private String materialName;

    /**
     * 物料分类
     */
    @ExcelProperty("物料分类")
    private String materialTypeName;

    /**
     * 关联单号
     */
    @ExcelProperty("关联单号")
    private String relationNumber;

    /**
     * 供应商编码
     */
    @ExcelProperty("供应商编码")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @ExcelProperty("供应商名称")
    private String supplierName;

    /**
     * 采购时间
     */
    @ExcelProperty("采购时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date purchaseTime;

    /**
     * 创建人名称
     */
    @ExcelProperty("创建人名称")
    private String createByNickName;

    /**
     * 创建时间
     */
    @ExcelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
}
