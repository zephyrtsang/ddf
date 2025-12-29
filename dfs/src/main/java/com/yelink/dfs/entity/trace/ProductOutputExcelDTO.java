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
public class ProductOutputExcelDTO {


    /**
     * 仓库名称
     */
    @ExcelProperty(value = "库房名称")
    private String warehouseName;

    /**
     * 出入库类型
     */
    @ExcelProperty(value = "出库类型")
    private String inOrOutTypeName;

    /**
     * 出入库单号
     */
    @ExcelProperty(value = "出库单号")
    private String orderNumber;

    /**
     * 仓管员
     */
    @ExcelProperty(value = "仓管员")
    private String warehouseManagerName;

    /**
     * 仓管员联系方式
     */
    @ExcelProperty(value = "仓管员联系方式")
    private String managerPhone;


    /**
     * 计划出入库时间
     */
    @ExcelProperty(value = "计划出库时间")
    private Date planTime;

    /**
     * 实际出入库时间
     */
    @ExcelProperty(value = "实际出库时间")
    private Date actualTime;

    /**
     * 库单状态名称
     */
    @ExcelProperty(value = "状态")
    private String stateName;

}
