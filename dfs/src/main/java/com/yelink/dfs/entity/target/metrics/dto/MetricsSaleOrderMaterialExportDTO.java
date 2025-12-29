package com.yelink.dfs.entity.target.metrics.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfscommon.utils.converter.DoubleToPercentConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author sunwu
 * @Date 2023/8/15 16:45
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MetricsSaleOrderMaterialExportDTO {
    // 销售订单号	销售订单物料行id	物料编码	物料名称	销售数	计划数量	产出数量	不合格数	出货申请数	发货数	延期数
    // 出库数	合格率	达成率

    /**
     * 订单号
     */
    @ExcelProperty("销售订单号")
    private String saleOrderNumber;
    /**
     * 销售订单物料行
     */
    @ExcelProperty("销售订单物料行id")
    private Integer saleOrderMaterialId;
    /**
     * 物料编码
     */
    @ExcelProperty("物料编码")
    private String materialCode;
    /**
     * 物料名称
     */
    @ExcelProperty("物料名称")
    private String materialName;
    /**
     * 销售数
     */
    @ExcelProperty("销售数")
    private Double salesQuantity;
    /**
     * 计划数量
     */
    @ExcelProperty("计划数量")
    private Double planQuantity;
    /**
     * 产出数量
     */
    @ExcelProperty("产出数量")
    private Double produceQuantity;
    /**
     * 不良数量
     */
    @ExcelProperty("不合格数量")
    private Double unqualifiedQuantity;
    /**
     * 出货申请数量
     */
    @ExcelProperty("出货申请数量")
    private Double appliedShipmentQuantity;
    /**
     * 发货数量
     */
    @ExcelProperty("发货数")
    private Double appliedQuantity;
    /**
     * 延期数量 = 计划时间 < 发货时间时? 计划数 - 已发货数 : 0
     */
    @ExcelProperty("延期数")
    private Double delayQuantity;
    /**
     * 出库数量
     */
    @ExcelProperty("出库数")
    private Double outStockQuantity;
    /**
     * 合格率
     */
    @ExcelProperty(value = "合格率", converter = DoubleToPercentConverter.class)
    private Double qualifiedRate;
    /**
     * 达成率
     */
    @ExcelProperty(value = "达成率", converter = DoubleToPercentConverter.class)
    private Double finishRate;

    /**
     * 不良品记录数量: 流水码去重
     */
    @ExcelProperty("不良品记录数量")
    private Double unqualifiedRecordQuantity;
    /**
     * 不良项记录数量: 流水码不去重
     */
    @ExcelProperty("不良项记录数量")
    private Double unqualifiedRecordItemQuantity;
}
