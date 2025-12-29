package com.yelink.dfs.entity.product.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 生产工单和物料信息
 *
 * @author yangyang
 * @Date 2021/10/11 21:02
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureInspectRecordExportDTO {

    @ExcelProperty(value = "记录号")
    private String recordCode;

    @ExcelProperty(value = "流水号")
    private String flowCode;

    @ExcelProperty(value = "生产工单号")
    private String workOrderNumber;

    @ExcelProperty(value = "工作中心")
    private String workCenterName;

    @ExcelProperty(value = "基本生产单元")
    private String productionBasicUnitName;

    @ExcelProperty(value = "关联资源")
    private String relevanceResourceName;

    @ExcelProperty(value = "工序名称")
    private String procedureName;

    @ExcelProperty(value = "工序检验项")
    private String inspectionName;

    @ExcelProperty(value = "检验标准")
    private String inspectionStandard;

    /**
     * 检验项标准值
     */
    @ExcelProperty(value = "检验项标准值")
    private String standardValue;

    /**
     * 比较符
     */
    @ExcelProperty(value = "比较符")
    private String comparatorName;

    /**
     * 上限
     */
    @ExcelProperty(value = "上限")
    private String upperLimit;

    /**
     * 下限
     */
    @ExcelProperty(value = "下限")
    private String downLimit;

    @ExcelProperty(value = "检验实际值")
    private String inspectValue;

    /**
     * 检验项目组编码
     */
    @ExcelProperty(value = "检验项目组编码")
    private String groupCode;

    /**
     * 检验项目组名称
     */
    @ExcelProperty(value = "检验项目组名称")
    private String groupName;

    @ExcelProperty(value = "样次号")
    private Integer sampleNumber;

    @ExcelProperty(value = "物料编码")
    private String materialCode;

    @ExcelProperty(value = "物料名称")
    private String materialName;

    @ExcelProperty(value = "物料规格")
    private String materialStandard;

    @ExcelProperty(value = "销售订单号")
    private String saleOrderNumber;

    @ExcelProperty(value = "生产订单号")
    private String productOrderNumber;

    @ExcelProperty(value = "客户编码")
    private String customerCode;

    @ExcelProperty(value = "客户名称")
    private String customerName;


    @ExcelProperty(value = "上报人")
    private String reporterName;

    @ExcelProperty(value = "上报时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String reportTime;
}
