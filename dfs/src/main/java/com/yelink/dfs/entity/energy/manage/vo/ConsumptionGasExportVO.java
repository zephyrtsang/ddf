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
public class ConsumptionGasExportVO extends ConsumptionExportVO{


    @ExcelProperty(value = "耗气量")
    private Double consumption;
    @ExcelProperty(value = "起始气量")
    private Double startConsumption;
    @ExcelProperty(value = "截止气量")
    private Double endConsumption;
}
