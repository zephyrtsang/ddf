package com.yelink.dfs.entity.device.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * 单品的设备加工参数
 * @author idea
 */
@Data
@ToString
public class DeviceProgressParamExcelVO {


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "入站时间")
    private Date startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "出站时间")
    private Date endTime;


    @ExcelProperty(value = "流水码")
    private String productFlowCode;

    /**
     * 单号
     */
    @ExcelProperty(value = "销售订单")
    private String saleOrderNumber;
    @ExcelProperty(value = "生产订单")
    private String productOrderNumber;
    @ExcelProperty(value = "生产工单")
    private String workOrderNumber;


    @ExcelProperty(value = "物料编码")
    private String materialCode;
    @ExcelProperty(value = "物料名称")
    private String materialName;
    @ExcelProperty(value = "物料规格")
    private String materialStandard;

    /**
     * 设备
     */
    @ExcelProperty(value = "设备编码")
    private String deviceCode;
    @ExcelProperty(value = "设备名称")
    private String deviceName;
    @ExcelProperty(value = "设备类型")
    private String deviceModelName;


    @ExcelProperty(value = "工序")
    private String produreName;


    @ExcelProperty(value = "工作中心")
    private String workCenterName;

    /**
     * 基本生产单元
     */
    @ExcelProperty(value = "产线")
    private String lineName;
    @ExcelProperty(value = "班组")
    private String teamName;

    /**
     * 客户
     */
    @ExcelProperty(value = "客户编码")
    private String customerCode;
    @ExcelProperty(value = "客户名称")
    private String customerName;

    /**
     * 参数
     */
    @ExcelProperty(value = "参数编码")
    private String targetName;
    @ExcelProperty(value = "参数名称")
    private String targetCname;
    @ExcelProperty(value = "最大值")
    private Double max;
    @ExcelProperty(value = "最小值")
    private Double min;
    @ExcelProperty(value = "均值")
    private Double average;
    @ExcelProperty(value = "中位数")
    private Double median;
}
