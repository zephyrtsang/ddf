package com.yelink.dfs.entity.trace;

import com.alibaba.excel.annotation.ExcelIgnore;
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
public class ProductOrderExcelDTO {

    /**
     * 订单编号
     */
    @ExcelProperty(value = "订单编号")
    private String orderNumber;

    /**
     * 状态
     */
    @ExcelProperty(value = "状态")
    private String stateName;

    /**
     * 客户名称
     */
    @ExcelProperty(value = "客户名称")
    private String customerName;

    /**
     * 优先级
     */
    @ExcelProperty(value = "优先级")
    private String priority;

    /**
     * 发货日期
     */
    @ExcelProperty(value = "发货日期")
    private Date deliveryDate;

    @ExcelIgnore
    private Integer mergedState;

    /**
     * 合单状态
     */
    @ExcelProperty(value = "合单状态")
    private String mergedStateName;

    /**
     * 销售人
     */
    @ExcelProperty(value = "销售人")
    private String magNickname;

    /**
     * 创建人
     */
    @ExcelProperty(value = "创建人")
    private String createName;


}
