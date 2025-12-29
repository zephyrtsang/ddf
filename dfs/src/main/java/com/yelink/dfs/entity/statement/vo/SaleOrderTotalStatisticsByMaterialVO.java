package com.yelink.dfs.entity.statement.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SaleOrderTotalStatisticsByMaterialVO {

    /**
     * 统计时间
     */
    @ExcelProperty("统计时间")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    @ExcelProperty(value = "产品编码")
    private String materialCode;

    @ExcelProperty(value = "产品名称")
    private String materialName;

    /**
     * 销售数量
     */
    @ExcelProperty("销售数量")
    private Double salesQuantity;

    /**
     * 销售订单数
     */
    @ExcelProperty("销售订单数")
    private Double saleOrderQuantity;

    /**
     * 采购数量 ：销售订单关联的采购需求单（非创建取消状态）
     */
    /*@ExcelProperty("采购数量")
    private Double purchaseQuantity;*/

    /**
     * 已生产数量
     */
    @ExcelProperty("已生产数量")
    private Double produceQuantity;

    /**
     * 不合格数
     */
    @ExcelProperty("不合格数")
    private Double unqualifiedQuantity;

    /**
     * 合格率
     */
    @ExcelIgnore
    private Double qualifiedRateValue;

    /**
     * 合格率(字符串)
     */
    @ExcelProperty("合格率")
    private String qualifiedRate;
}
