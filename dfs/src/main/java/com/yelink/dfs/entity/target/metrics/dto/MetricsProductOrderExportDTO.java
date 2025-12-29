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
public class MetricsProductOrderExportDTO {
    // 生产订单号	成品计划数 成品生产数 成品不合格数
    // 订单计划总数	订单已生产数	生产工单计数	投产工单计数	已完成工单计数	延期工单计数	合格率 达成率
    /**
     * 生产订单号
     */
    @ExcelProperty("生产订单号")
    private String productOrderNumber;
    /**
     * 订单计划数: 成品计划数量
     */
    @ExcelProperty("成品计划数量")
    private Double endPlanQuantity;
    /**
     * 订单生产数: 成品产出数量
     */
    @ExcelProperty("成品生产数")
    private Double endProduceQuantity;
    /**
     * 订单不良数: 成品不良数量
     */
    @ExcelProperty("成品不合格数")
    private Double endUnqualifiedQuantity;
    /**
     * 订单计划总数: 生产订单下所有工单物料计划生产数量之和
     */
    @ExcelProperty("订单计划总数")
    private Double orderPlanQuantity;
    /**
     * 订单已生产总数: 生产订单下所有工单物料已生产数量之和
     */
    @ExcelProperty("订单已生产数")
    private Double orderProduceQuantity;
    /**
     * 所有工单计数
     */
    @ExcelProperty("生产工单计数")
    private Integer allOrderCount;
    /**
     * 投产工单计数: 生产订单对应的投产过的生产工单计数（非创建,生效,取消）
     */
    @ExcelProperty("投产工单计数")
    private Integer investedOrderCount;
    /**
     * 已完成工单计数: 生产订单对应的已完成生产工单计数（关闭 + 完成）
     */
    @ExcelProperty("已完成工单计数")
    private Integer finishOrderCount;
    /**
     * 延期工单计数: 超过计划完成时间未完成工单计数：工单完成时间大于订单计划完成时间
     */
    @ExcelProperty("延期工单计数")
    private Integer delayOrderCount;
    /**
     * 合格率: 订单不良数/（订单产出数+订单不良数）*100%
     */
    @ExcelProperty(value = "合格率", converter = DoubleToPercentConverter.class)
    private Double qualifiedRate;
    /**
     * 达成率: 订单产出数/订单计划数*100%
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
