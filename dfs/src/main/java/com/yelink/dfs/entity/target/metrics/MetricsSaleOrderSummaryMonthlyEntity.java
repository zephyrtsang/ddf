package com.yelink.dfs.entity.target.metrics;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author shiqidi
 * 销售订单-汇总每月统计（销售月度汇总）
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_sale_order_summary_monthly")
public class MetricsSaleOrderSummaryMonthlyEntity extends Model<MetricsSaleOrderSummaryMonthlyEntity> {


    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 记录月份： yyyy-MM
     */
    @TableField(value = "record_month")
    private Date recordMonth;


    /**
     * <p>总订单数: 一段时间内产生销售订单的数量（新增订单数）</p>
     * <p>统计维度：销售订单计数</p>
     */
    @TableField(value = "all_order_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer allOrderCount;

    /**
     * <p>已交付订单数: 一段时间内交付的销售订单数（交付订单数）</p>
     * <p>统计维度：销售订单计数</p>
     * <p>统计条件：状态为已发货</p>
     */
    @TableField(value = "delivered_order_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer deliveredOrderCount;

    /**
     * <p>及时交付订单数: 一段时间内及时交付的销售订单数</p>
     * <p>统计维度：销售订单计数</p>
     * <p>统计条件：状态为已发货 && 发货时间 <= 要货时间</p>
     */
    @TableField(value = "delivered_timely_order_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer deliveredTimelyOrderCount;

    /**
     * <p>延期交付订单数: 一段时间内交付但超出了预计时间的销售订单数</p>
     * <p>统计维度：销售订单计数</p>
     * <p>统计条件：状态为已发货 && 发货日期 > 要货日期</p>
     */
    @TableField(value = "delivered_delay_order_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer deliveredDelayOrderCount;

    /**
     * <p>延期未交付订单数: 一段时间未交付且超出了预计时间的销售订单数</p>
     * <p>统计维度：销售订单计数</p>
     * <p>统计条件：状态为(未/部分)发货 && 当前日期 > 要货日期</p>
     */
    @TableField(value = "no_delivered_delay_order_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer noDeliveredDelayOrderCount;

    // ---------------产品数------------------
    /**
     * <p>销售产品总数: 一段时间内销售的产品总数</p>
     * <p>统计维度：销售的物料数求和</p>
     */
    @TableField(value = "all_order_material_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double allOrderMaterialQuantity;

    /**
     * <p>已交付产品总数: 一段时间内交付的产品总数</p>
     * <p>统计维度：发货的物料数求和</p>
     * <p>统计条件：状态为(已/部分)发货</p>
     */
    @TableField(value = "delivered_order_material_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double deliveredOrderMaterialQuantity;

    /**
     * <p>及时交付产品数: 一段时间内及时交付的产品总数</p>
     * <p>统计维度：发货的物料数求和</p>
     * <p>统计条件：状态为(已/部分)发货 && 发货时间 <= 要货时间</p>
     */
    @TableField(value = "delivered_timely_order_material_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double deliveredTimelyOrderMaterialQuantity;

    /**
     * <p>待交付产品数: 交货时间在指定时间内的产品中，未交付部分</p>
     * <p>统计维度：未发货的物料数求和</p>
     * <p>统计条件：状态为(未/部分)发货</p>
     */
    @TableField(value = "no_delivered_order_material_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double noDeliveredOrderMaterialQuantity;

    /**
     * <p>超期未交产品数: 交货时间在指定时间内的产品中，延期未交付部分</p>
     * <p>统计维度：未发货的物料数求和</p>
     * <p>统计条件：状态为(未/部分)发货 && 当前日期 > 要货日期</p>
     */
    @TableField(value = "no_delivered_delay_order_material_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double noDeliveredDelayOrderMaterialQuantity;


    // ---------------------率---------------------

    /**
     * <p>订单交付率</p>
     * cal: 已交付订单数/销售订单总数*100%
     */
    @TableField(value = "delivered_order_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double deliveredOrderRate;

    /**
     * <p>订单及时交付率</p>
     * cal: 及时交付订单数/(已交付订单数+延期未交付订单数) *100%
     */
    @TableField(value = "delivered_timely_order_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double deliveredTimelyOrderRate;

    /**
     * <p>销售订单完成率</p>
     * cal: 已交付产品总数/销售产品总数*100%
     */
    @TableField(value = "finish_order_material_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double finishOrderMaterialRate;

    /**
     * <p>产品及时交付率</p>
     * cal: 及时交付产品数/（已交付产品数+超期未交产品数）*100%
     */
    @TableField(value = "delivered_timely_order_material_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double deliveredTimelyOrderMaterialRate;

    /**
     * <p>交货及时率</p>
     * <p>订单个数权数+订单量权数=1，往往取订单个数权数=0.4；订单量权数=0.6</p>
     * cal: [(及时交货的销售订单个数／总的销售订单个数) × 销售订单个数权数 + (及时交付产品总数/销售产品总数) × 订单量权数] × 100％
     */
    @TableField(value = "delivered_timely_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double deliveredTimelyRate;

    /**
     * <p>新增客户数</p>
     */
    @TableField(value = "customer_add_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer customerAddCount;

    /**
     * <p>复购客户数</p>
     */
    @TableField(value = "customer_repeat_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer customerRepeatCount;

    /**
     * <p>活跃客户数</p>
     */
    /*@TableField(value = "customer_active_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer customerActiveCount;*/

    /**
     * <p>客均订单数（每客户平均订单数）</p>
     * cal: 物料行数/客户数
     */
    @TableField(value = "average_number_of_order_customer", updateStrategy = FieldStrategy.ALWAYS)
    private Double averageNumberOfOrderCustomer;

    /**
     * <p>客均下单数（每客户平均产品数）</p>
     * cal: 物料计划数和/客户数
     */
    @TableField(value = "average_number_plan_order_customer", updateStrategy = FieldStrategy.ALWAYS)
    private Double averageNumberPlanOrderCustomer;

    /**
     * <p>订单数环比（每客户平均订单环比）</p>
     * cal: 当月物料行数-上个月物料行数/上月物料行数*100%
     */
    /*@TableField(value = "order_qaq", updateStrategy = FieldStrategy.ALWAYS)
    private Double orderQaq;*/

    /**
     * <p>订单产品数环比（每客户平均产品环比）</p>
     * cal: 当月物料计划数和-上个月物料计划数和/上月物料计划数和*100%
     */
    /*@TableField(value = "order_product_qaq", updateStrategy = FieldStrategy.ALWAYS)
    private Double orderProductQaq;*/

    /**
     * <p>前三大客户占比（前三客户在总销售额中占比）</p>
     * cal: 前三大客户的物料计划数和/订单产品数*100%
     */
    /*@TableField(value = "proportion_of_three_customers", updateStrategy = FieldStrategy.ALWAYS)
    private Double proportionOfThreeCustomers;*/

    /**
     * 最新统计时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

    /**
     * <p>销售产品总额</p>
     */
    @TableField(value = "all_order_material_amount", updateStrategy = FieldStrategy.ALWAYS)
    private Double allOrderMaterialAmount;

    /**
     * <p>退货次数</p>
     */
    @TableField(value = "return_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer returnCount;

    /**
     * 业务单元名称
     */
    @TableField(value = "business_unit_name")
    private String businessUnitName;

    /**
     * <p>延期订单数=延期交付订单数+延期未交付订单数</p>
     */
    @TableField(value = "delay_order_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer delayOrderCount;

    /**
     * 平均交付周期
     * 周期内所有交付订单的交付周期之和/交付订单数（单个交付周期=发货日期-下单日期）
     */
    @TableField(value = "average_delivered_period", updateStrategy = FieldStrategy.ALWAYS)
    private Double averageDeliveredPeriod;

    /**
     * 平均延期天数
     * 周期内所有交付订单的延期天数之和/交付订单数(单个延期天数 = 发货日期 - 要货日期（若发货日期≤要货日期，则延期天数为 0，不纳入统计）)
     */
    @TableField(value = "average_delay_day", updateStrategy = FieldStrategy.ALWAYS)
    private Double averageDelayDay;

    @TableField(value = "uni_code")
    private String uniCode;

    public String getUniCode() {
        return DateUtil.dateStr(this.recordMonth)
                + Constant.UNDERLINE + this.businessUnitName;
    }


}
