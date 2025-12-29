package com.yelink.dfs.entity.trace;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * @author
 * @Date 2021/11/3 21:51
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomExcelDTO {

    /**
     * BOM单号
     */
    @ExcelProperty(value = "BOM单号")
    private String bomNum;

    /**
     * bom名称
     */
    @ExcelProperty(value = "BOM名称")
    private String bomName;

    /**
     * 状态名称
     */
    @ExcelProperty(value = "BOM状态")
    private String stateName;

    /**
     * 物料编码
     */
    @ExcelProperty(value = "物料编号")
    private String code;

    /**
     * 物料名称
     */
    @ExcelProperty(value = "物料名称")
    private String name;

    /**
     * 物料规格
     */
    @ExcelProperty(value = "物料规格")
    private String standard;

    /**
     * 分子
     */
    @ExcelProperty(value = "分子")
    private BigDecimal num;

    /**
     * 分母
     */
    @ExcelProperty(value = "分母")
    private BigDecimal number;

    /**
     * 单位
     */
    @ExcelProperty(value = "单位")
    private String comp;


}
