package com.yelink.dfs.entity.code.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordExtendEntity;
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
public class ProductFlowCodeRecordImportDTO {



    @ExcelIgnore
    private Integer id;

    /**
     * 生产流水码
     */
    @ExcelProperty(value = "流水码")
    private String productFlowCode;

    /**
     * 生产工单号
     */
    @ExcelProperty(value = "生产工单号")
    private String relationNumber;

    /**
     * 生产订单编号
     */
    @ExcelProperty("生产订单编号")
    private String productOrderNumber;

    /**
     * 销售订单编号
     */
    @ExcelProperty("销售订单编号")
    private String saleOrderNumber;

    /**
     * 类型
     */
    @ExcelIgnore
    private Integer type;

    /**
     * 类型名称
     */
    @ExcelProperty("类型")
    private String typeName;

    /**
     * 物料编码
     */
    @ExcelProperty(value = "物料编码")
    private String materialCode;

    /**
     * 物料名称
     */
    @ExcelProperty(value = "物料名称")
    private String materialName;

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
    private String produreName;

    @ExcelProperty("工作中心")
    private String workCenterName;

    /**
     * 状态名称
     */
    @ExcelProperty("状态名称")
    private String stateName;

    /**
     * 操作员
     */
    @ExcelProperty("操作员")
    private String reportByName;

    /**
     * 上报时间
     */
    @ExcelProperty(value = "上报时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date reportTime;

    /**
     * 版本号
     */
    @ExcelProperty("版本号")
    private Integer version;

    /**
     * 关联批次
     */
    @ExcelProperty("关联批次")
    private String batch;

    /**
     * 是否补报
     */
    @ExcelProperty("是否补报")
    private String supplementaryReportName;

    /**
     * 备注
     */
    @ExcelProperty("备注")
    private String remark;

    /**
     * 记录扩展信息
     */
    @ExcelIgnore
    private ProductFlowCodeRecordExtendEntity codeRecordExtendEntity;

}
