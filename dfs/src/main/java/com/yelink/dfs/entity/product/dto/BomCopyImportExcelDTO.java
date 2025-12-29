package com.yelink.dfs.entity.product.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.Constant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * BOM 复制导入 excel接收入参
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomCopyImportExcelDTO {


    /**
     * 必填
     * 原始BOM编号
     */
    @ExcelProperty(value = "复制BOM编号*")
    private String originBomNum;
    /**
     * 非必填
     * 仅便于用户是识别
     */
    @ExcelProperty(value = "物料编码")
    private String materialCode;

    /**
     * 非必填
     * BOM存在的特征参数特征值；多个用"."分隔，最终排列顺序以系统的为准；
     * eg: 黑色.大
     */
    @ExcelProperty(value = "BOM物料特征参数")
    private String valueNames;

    /**
     * 原始BOM子物料的顺序
     */
    @ExcelProperty(value = "子物料序号*")
    private String subNo;
    /**
     * 非必填
     * 仅便于用户是识别
     */
    @ExcelProperty(value = "子物料编码")
    private String subMaterialCode;

    /**
     * 非必填
     * BOM存在的特征参数特征值；多个用"."分隔，最终排列顺序以系统的为准；
     * eg: 黑色.大
     */
    @ExcelProperty(value = "子物料特征参数")
    private String subValueNames;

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

    public String getGroupCode() {
        return originBomNum + Constant.UNDERLINE + valueNames;
    }
}
