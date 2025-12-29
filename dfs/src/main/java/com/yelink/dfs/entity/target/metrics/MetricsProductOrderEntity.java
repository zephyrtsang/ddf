package com.yelink.dfs.entity.target.metrics;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author shiqidi
 * 生产订单 整体统计
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_product_order")
public class MetricsProductOrderEntity extends Model<MetricsProductOrderEntity> {


    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 生产订单id
     */
    @TableField(value = "product_order_id")
    private Integer productOrderId;

    /**
     * 生产订单号
     */
    @TableField(value = "product_order_number")
    private String productOrderNumber;

    @TableField(value = "material_code")
    private String materialCode;
    @TableField(value = "material_name")
    private String materialName;

    /**
     * 订单计划数: 成品计划数量
     */
    @TableField(value = "end_plan_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double endPlanQuantity;

    /**
     * 订单不良数: 成品不良数量
     */
    @TableField(value = "end_unqualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double endUnqualifiedQuantity;

    /**
     * 订单生产数: 成品产出数量
     */
    @TableField(value = "end_produce_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double endProduceQuantity;

    /**
     * 订单计划总数: 生产订单下所有工单物料计划生产数量之和
     */
    @TableField(value = "order_plan_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double orderPlanQuantity;

    /**
     * 订单已生产总数: 生产订单下所有工单物料已生产数量之和
     */
    @TableField(value = "order_produce_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double orderProduceQuantity;

    /**
     * 所有工单计数
     */
    @TableField(value = "all_order_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer allOrderCount;

    /**
     * 投产工单计数: 生产订单对应的投产过的生产工单计数（非创建,生效,取消）
     */
    @TableField(value = "invested_order_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer investedOrderCount;

    /**
     * 已完成工单计数: 生产订单对应的已完成生产工单计数（关闭 + 完成）
     */
    @TableField(value = "finish_order_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer finishOrderCount;

    /**
     * 延期工单计数: 超过计划完成时间未完成工单计数：工单完成时间大于订单计划完成时间
     */
    @TableField(value = "delay_order_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer delayOrderCount;

    /**
     * 合格率: 订单不良数/（订单产出数+订单不良数）*100%
     */
    @TableField(value = "qualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double qualifiedRate;

    /**
     * 达成率: 订单产出数/订单计划数*100%
     */
    @TableField(value = "finish_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double finishRate;


    /**
     * 最新统计时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;


    /**
     * 不良品记录数量: 流水码去重
     */
    @TableField(value = "unqualified_record_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedRecordQuantity;

    /**
     * 不良项记录数量: 流水码不去重
     */
    @TableField(value = "unqualified_record_item_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedRecordItemQuantity;

    /**
     * 工序时长：所有工单的实际工时（投产时长）相加
     */
    @TableField(value = "procedure_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double procedureWorkingHour;

    /**
     * 工序流转时长: 所有的工单流转时长相加
     */
    @TableField(value = "procedure_circulation_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double procedureCirculationHour;
}
