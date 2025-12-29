package com.yelink.dfs.service.excel.excel;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;


/**
 * 设备 指标导入
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class DeviceTargetImportDTO extends BaseExcelImportDTO {

    /**
     * 设备编码
     */
    @ExcelProperty("设备模型编码")
    private String deviceModelCode;
    @ExcelIgnore
    private Integer modelId;

    /**
     * 指标名
     */
    @ExcelProperty("指标名")
    private String targetName;

    /**
     * 指标中文名
     */
    @ExcelProperty("指标中文名")
    private String targetCnname;

    /**
     * 单位
     */
    @ExcelProperty("单位")
    private String unit;

    /**
     * 计算周期单位(秒-s 分钟-m 小时-h)
     */
    @ExcelProperty("计算周期单位")
    private String frequencyUnit;

    /**
     * 计算周期
     */
    @ExcelProperty("计算周期")
    private Integer frequency;

    /**
     * 数据类型：number, string, date
     * DEFAULT 'number'
     */
    @ExcelProperty("数据类型")
    private String dataType;

    /**
     * 小数位数
     * DEFAULT '1'
     */
    @ExcelProperty("小数位数")
    private Integer dataDecimalPoint;


//    private String methodName;

//    public String getTargetType() {
//        return TargetTypeEnum.;
//    }
}
