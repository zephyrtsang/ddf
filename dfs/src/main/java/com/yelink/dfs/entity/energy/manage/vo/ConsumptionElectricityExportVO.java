package com.yelink.dfs.entity.energy.manage.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;


/**
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class ConsumptionElectricityExportVO extends ConsumptionExportVO{


    @ExcelProperty(value = "耗电量(kwh)")
    private Double consumption;
    @ExcelProperty(value = "起始电量")
    private Double startConsumption;
    @ExcelProperty(value = "截止电量")
    private Double endConsumption;
    @ExcelProperty(value = "预测电费(元)")
    private Double forecastElectricity;
}
