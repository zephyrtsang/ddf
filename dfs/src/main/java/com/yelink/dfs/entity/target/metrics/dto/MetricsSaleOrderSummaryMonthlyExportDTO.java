package com.yelink.dfs.entity.target.metrics.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfscommon.utils.converter.DoubleToPercentConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author sunwu
 * @Date 2023/9/21 10:29
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MetricsSaleOrderSummaryMonthlyExportDTO {
    // 月份	总订单数	已交付订单数	及时交付订单数	延期交付订单数	延期未交付订单数	销售产品总数	已交付产品总数	及时交付产品总数
    // 待交付产品总数	超期未交付产品总数	订单交付率	订单及时交付率	销售订单完成率	产品及时交付率	交货及时率
    /**
     * 记录月份： yyyy-MM
     */
    @ExcelProperty("月份")
    private String recordMonth;
    /**
     * <p>总订单数: 一段时间内产生销售订单的数量</p>
     * <p>统计维度：销售订单计数</p>
     */
    @ExcelProperty("总订单数")
    private Integer allOrderCount;

    /**
     * <p>已交付订单数: 一段时间内交付的销售订单数</p>
     * <p>统计维度：销售订单计数</p>
     * <p>统计条件：状态为已发货</p>
     */
    @ExcelProperty("已交付订单数")
    private Integer deliveredOrderCount;

    /**
     * <p>及时交付订单数: 一段时间内及时交付的销售订单数</p>
     * <p>统计维度：销售订单计数</p>
     * <p>统计条件：状态为已发货 && 发货时间 <= 要货时间</p>
     */
    @ExcelProperty("及时交付订单数")
    private Integer deliveredTimelyOrderCount;

    /**
     * <p>延期交付订单数: 一段时间内交付但超出了预计时间的销售订单数</p>
     * <p>统计维度：销售订单计数</p>
     * <p>统计条件：状态为已发货 && 发货日期 > 要货日期</p>
     */
    @ExcelProperty("延期交付订单数")
    private Integer deliveredDelayOrderCount;

    /**
     * <p>延期未交付订单数: 一段时间未交付且超出了预计时间的销售订单数</p>
     * <p>统计维度：销售订单计数</p>
     * <p>统计条件：状态为(未/部分)发货 && 当前日期 > 要货日期</p>
     */
    @ExcelProperty("延期未交付订单数")
    private Integer noDeliveredDelayOrderCount;

    // ---------------产品数------------------
    /**
     * <p>销售产品总数: 一段时间内销售的产品总数</p>
     * <p>统计维度：销售的物料数求和</p>
     */
    @ExcelProperty("销售产品总数")
    private Double allOrderMaterialQuantity;

    /**
     * <p>已交付产品总数: 一段时间内交付的产品总数</p>
     * <p>统计维度：发货的物料数求和</p>
     * <p>统计条件：状态为(已/部分)发货</p>
     */
    @ExcelProperty("已交付产品总数")
    private Double deliveredOrderMaterialQuantity;

    /**
     * <p>及时交付产品总数: 一段时间内及时交付的产品总数</p>
     * <p>统计维度：发货的物料数求和</p>
     * <p>统计条件：状态为(已/部分)发货 && 发货时间 <= 要货时间</p>
     */
    @ExcelProperty("及时交付产品总数")
    private Double deliveredTimelyOrderMaterialQuantity;

    /**
     * <p>待交付产品总数: 交货时间在指定时间内的产品中，未交付部分</p>
     * <p>统计维度：未发货的物料数求和</p>
     * <p>统计条件：状态为(未/部分)发货</p>
     */
    @ExcelProperty("待交付产品总数")
    private Double noDeliveredOrderMaterialQuantity;

    /**
     * <p>超期未交付产品总数: 交货时间在指定时间内的产品中，延期未交付部分</p>
     * <p>统计维度：未发货的物料数求和</p>
     * <p>统计条件：状态为(未/部分)发货 && 当前日期 > 要货日期</p>
     *
     */
    @ExcelProperty("超期未交付产品总数")
    private Double noDeliveredDelayOrderMaterialQuantity;


    // ---------------------率---------------------

    /**
     * <p>订单交付率</p>
     * cal: 已交付订单数/销售订单总数*100%
     */
    @ExcelProperty(value = "订单交付率", converter = DoubleToPercentConverter.class)
    private Double deliveredOrderRate;

    /**
     * <p>订单及时交付率</p>
     * cal: 及时交付订单数/已交付订单数*100%
     */
    @ExcelProperty(value = "订单及时交付率", converter = DoubleToPercentConverter.class)
    private Double deliveredTimelyOrderRate;

    /**
     * <p>销售订单完成率</p>
     * cal: 已交付产品总数/销售产品总数*100%
     */
    @ExcelProperty(value = "销售订单完成率", converter = DoubleToPercentConverter.class)
    private Double finishOrderMaterialRate;

    /**
     * <p>产品及时交付率</p>
     * cal: 及时交付产品总数/已交付产品总数*100%
     */
    @ExcelProperty(value = "产品及时交付率", converter = DoubleToPercentConverter.class)
    private Double deliveredTimelyOrderMaterialRate;

    /**
     * <p>交货及时率</p>
     * <p>订单个数权数+订单量权数=1，往往取订单个数权数=0.4；订单量权数=0.6</p>
     * cal: [(及时交货的销售订单个数／总的销售订单个数) × 销售订单个数权数 + (及时交付产品总数/销售产品总数) × 订单量权数] × 100％
     */
    @ExcelProperty(value = "交货及时率", converter = DoubleToPercentConverter.class)
    private Double deliveredTimelyRate;

}
