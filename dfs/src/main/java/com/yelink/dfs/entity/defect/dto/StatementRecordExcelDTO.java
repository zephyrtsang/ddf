package com.yelink.dfs.entity.defect.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author zhuangweiqin
 * @Date 2021-10-19 10:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class StatementRecordExcelDTO {


    /**
     * 流水号
     */
    @ExcelProperty(value = "条码号/记录号")
    private String sequenceId;

    /**
     * 不良名称
     */
    @ExcelProperty(value = "不良项目")
    private String abnormalName;

    /**
     * 不良类型
     */
    @ExcelProperty(value = "不良类型")
    private String defectTypeName;

    /**
     * 工单号
     */
    @ExcelProperty(value = "生产工单号")
    private String workOrderNumber;

    /**
     * 订单号，用逗号隔开
     */
    @ExcelProperty(value = "关联生产订单")
    private String productOrderNumber;

    /**
     * 销售订单号，用逗号隔开
     */
    @ExcelProperty(value = "关联销售订单")
    private String saleOrderNumber;

    /**
     * 销售订单号-客户名称
     */
    @ExcelProperty(value = "客户名称")
    private String customer;

    /**
     * 工单名称
     */
    @ExcelProperty(value = "工单名称")
    private String workOrderName;

    /**
     * 工作中心名称
     */
    @ExcelProperty(value = "工作中心名称")
    private String workCenterName;

    /**
     * 生产基本单元名称
     */
    @ExcelProperty(value = "生产基本单元名称")
    private String productionBaseUnitName;



    /**
     * 关联资源名称
     */
    @ExcelProperty(value = "关联资源名称")
    private String relevanceResourceName;


    /**
     * 物料code
     */
    @ExcelProperty(value = "物料编码")
    private String materialCode;

    /**
     * 物料名称
     */
    @ExcelProperty(value = "物料名称")
    private String materialName;


    /**
     * 物料规格
     */
    @ExcelProperty(value = "物料规格")
    private String materialStandard;

    /**
     * 工厂型号
     */
    @ExcelProperty(value = "工厂型号")
    private String factoryModel;


    /**
     * 上报位置
     */
    @ExcelProperty(value = "上报位置")
    private String fname;

    /**
     * 创建人
     */
    @ExcelProperty(value = "质检员")
    private String createByName;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "质检时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createDate;

    /**
     * 备注说明
     */
    @ExcelProperty(value = "备注信息")
    private String remark;

    /**
     * 扩展字段1
     */
    @ExcelProperty(value = "扩展字段1")
    private String recordWorkOrderUnqualifiedExtendOne;
    /**
     * 扩展字段2
     */
    @ExcelProperty(value = "扩展字段2")
    private String recordWorkOrderUnqualifiedExtendTwo;
    /**
     * 扩展字段3
     */
    @ExcelProperty(value = "扩展字段3")
    private String recordWorkOrderUnqualifiedExtendThree;
    /**
     * 扩展字段4
     */
    @ExcelProperty(value = "扩展字段4")
    private String recordWorkOrderUnqualifiedExtendFour;

}
