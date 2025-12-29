package com.yelink.dfs.entity.statement.vo;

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
public class SaleOrderTotalStatisticsBySalesmanCustomerVO {

    /**
     * 统计时间
     */
    @ExcelProperty("统计时间")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    @ExcelProperty(value = "销售员编号")
    private String salesmanCode;

    @ExcelProperty(value = "销售员名称")
    private String salesmanName;

    @ExcelProperty(value = "客户编号")
    private String customerCode;

    @ExcelProperty(value = "客户名称")
    private String customerName;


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
}
