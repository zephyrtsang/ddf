package com.yelink.dfs.entity.code.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author yangyang
 * @Date 2022/4/1 10:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FeedRecordImportDTO {

    /**
     * 上料人
     */
    @ExcelProperty(value = "上料人")
    private String feedByName;

    /**
     * 上料时间
     */
    @ExcelProperty(value = "上料时间")
    @TableField(value = "feed_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date feedTime;

    /**
     * 物料编码
     */
    @ExcelProperty(value = "物料编码")
    private String relevanceMaterialCode;

    /**
     * 物料名称
     */
    @ExcelProperty(value = "物料名称")
    private String materialName;

    /**
     * 物料码
     */
    @ExcelProperty(value = "原始码")
    private String materialCode;


    /**
     * 供应商名称
     */
    @ExcelProperty(value = "供应商名称")
    private String supplierName;

    /**
     * 生产流水码
     */
    @ExcelProperty(value = "生产流水码")
    private String productFlowCode;

    /**
     * 生产工单号
     */
    @ExcelProperty(value = "生产工单号")
    private String workOrderNum;


    /**
     * 生产订单编号
     */
    @ExcelProperty(value = "生产订单号")
    private String productOrderNumber;

    /**
     * 产品编码
     */
    @ExcelProperty(value = "产品编码")
    private String productCode;

    /**
     * 产品名称
     */
    @ExcelProperty(value = "产品名称")
    private String productName;


    /**
     * 类型
     */
    @ExcelProperty(value = "类型")
    private String typeName;



    /**
     * 制造单元名称
     */
    @ExcelProperty(value = "制造单元名称")
    private String lineName;


    /**
     * 工位名称
     */
    @ExcelProperty(value = "工位名称")
    private String facName;

    /**
     * 工序名称
     */
    @ExcelProperty(value = "工序名称")
    private String craftProcedureName;

    /**
     * 销售订单号
     */
    @ExcelProperty("销售订单号")
    @TableField(exist = false)
    private String saleOrderNumber;

    /**
     * 客户名称
     */
    @ExcelProperty("客户名称")
    @TableField(exist = false)
    private String customerName;

}
