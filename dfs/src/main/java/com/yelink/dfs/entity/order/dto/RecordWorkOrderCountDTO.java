package com.yelink.dfs.entity.order.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfs.entity.product.MaterialEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author yangyang
 * @Date 2021/10/18 10:40
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class RecordWorkOrderCountDTO {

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
     * 工单名称
     */
    @ExcelProperty(value = "工单名称")
    private String workOrderName;

    /**
     * 产品编号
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
     * 产线Id
     */
    @ExcelProperty(value = "制造单元名称")
    private String lineName;

    /**
     * 工位名称
     */
    @ExcelProperty(value = "工位名称")
    private String fname;

    /**
     * 班次类型
     */
    @ExcelProperty(value = "班别")
    private String shiftType;

    /**
     * 已检查数量
     */
    @ExcelProperty(value = "已检查数")
    private Integer checkedQuantity;

    /**
     * 良品数
     */
    @ExcelProperty(value = "良品数")
    private Integer qualifiedNumber;

    /**
     * 直通率
     */
    @ExcelProperty(value = "直通率")
    private Double directRate;

    /**
     * 不良品数量
     */
    @ExcelProperty(value = "不良总数")
    private Integer defectiveQuantity;

    /**
     * 总不良率
     */
    @ExcelProperty(value = "总不良率")
    private Double defectiveRate;
    /**
     * 返修良品数
     */
    @ExcelProperty(value = "返修良品数")
    private Integer repairQualifiedNumber;
    /**
     * 最终良品数
     */
    @ExcelProperty(value = "最终良品数")
    private Integer finalQualifiedNumber;
    /**
     * 最终良率
     */
    @ExcelProperty(value = "最终良率")
    private Double finalQualifiedRate;

    /**
     * 生产日期
     */
    @ExcelProperty(value = "生产日期")
    private Date recordDate;

    /**
     * 物料字段
     */
    @ExcelIgnore
    private MaterialEntity materialFields;
}
