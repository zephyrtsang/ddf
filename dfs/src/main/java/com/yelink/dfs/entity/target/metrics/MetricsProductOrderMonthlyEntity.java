package com.yelink.dfs.entity.target.metrics;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.metrics.api.dto.common.BaseMaterialEntity;
import com.yelink.metrics.core.constant.annotations.MetricsInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author shiqidi
 * 生产订单汇总 每月统计
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
//@MetricsInfo(comment = "生产月度汇总-按生产订单", modelCode = "productOrderTarget")
@TableName(value = "dfs_metrics_product_order_monthly", schema = "dfs_metrics")
public class MetricsProductOrderMonthlyEntity extends BaseMaterialEntity {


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

    /**
     * 成品计划数量
     */
    @TableField(value = "end_plan_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double endPlanQuantity;

    /**
     * 成品产出数量（成品完成数）
     */
    @TableField(value = "end_produce_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double endProduceQuantity;

    /**
     * 成品不良品记录数量: 流水码去重
     */
    /*@TableField(value = "end_unqualified_record_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double endUnqualifiedRecordQuantity;*/

    /**
     * 成品不良项记录数量: 流水码不去重
     */
    @TableField(value = "end_unqualified_record_item_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double endUnqualifiedRecordItemQuantity;

    /**
     * 记录月份： yyyy-MM
     */
    @TableField(value = "record_month")
    @JsonFormat(pattern = "yyyy-MM", timezone = "GMT+8")
    private Date recordMonth;

    /**
     * 最新统计时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;


    /**
     * 销售订单号
     */
    @TableField(value = "sale_order_number", updateStrategy = FieldStrategy.ALWAYS)
    private String saleOrderNumber;

    /**
     * 客户名称
     */
    @TableField(value = "customer_name", updateStrategy = FieldStrategy.ALWAYS)
    private String customerName;

    /**
     * 计划开始时间
     */
    @TableField(value = "plan_start_time", updateStrategy = FieldStrategy.ALWAYS)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planStartTime;

    /**
     * 计划结束时间
     */
    @TableField(value = "plan_end_date", updateStrategy = FieldStrategy.ALWAYS)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planEndDate;

    /**
     * 实际开始时间
     */
    @TableField(value = "actual_start_date", updateStrategy = FieldStrategy.ALWAYS)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualStartDate;

    /**
     * 实际结束时间
     */
    @TableField(value = "actual_end_date", updateStrategy = FieldStrategy.ALWAYS)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualEndDate;

    /**
     * 单件理论工时
     */
    @TableField(value = "single_theory_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double singleTheoryHour;

    /**
     * 计划理论工时
     */
    @TableField(value = "plan_theory_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double planTheoryHour;

    /**
     * 车间名称
     */
    @TableField(value = "grid_name", updateStrategy = FieldStrategy.ALWAYS)
    private String gridName;

    /**
     * 工艺名称（多个使用‘,’分割）
     */
    /*@TableField(value = "craft_name", updateStrategy = FieldStrategy.ALWAYS)
    private String craftName;*/

    /**
     * 成品不良数量（成品不良数）
     */
    @TableField(value = "end_unqualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double endUnqualifiedQuantity;

    /**
     * 成品直通数
     */
    @TableField(value = "end_direct_access_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double endDirectAccessQuantity;

    /**
     * 成品合格率: 成品产出数/（成品产出数+成品不良数）*100% (成品日合格率)
     */
    @TableField(value = "end_qualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double endQualifiedRate;

    /**
     * 成品不良率 (成品日不良数/（成品完成数+成品不良数）)
     */
    @TableField(value = "end_unqualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double endUnqualifiedRate;

    /**
     * 成品直通率 (直通数/（完成数+维修报废数）)
     */
    @TableField(value = "end_direct_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double endDirectRate;

    /**
     * 产出数量: 订单对应工单的（工序完成数）
     */
    @TableField(value = "produce_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double produceQuantity;

    /**
     * 不良数量: 订单对应工单的（工序不良数）
     */
    @TableField(value = "unqualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedQuantity;

    /**
     * 工序不良品记录数量: 流水码去重
     */
    /*@TableField(value = "unqualified_record_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedRecordQuantity;*/

    /**
     * 工序不良项记录数量: 流水码不去重
     */
    @TableField(value = "unqualified_record_item_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedRecordItemQuantity;

    /**
     * 工序直通数
     */
    @TableField(value = "direct_access_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double directAccessQuantity;

    /**
     * 合格率: 订单产出数/（订单产出数+订单不良数）*100% （工序合格率）
     */
    @TableField(value = "qualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double qualifiedRate;

    /**
     * 工序不良率 （工序不良数/（工序完成数+工序不良数））
     */
    @TableField(value = "unqualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedRate;

    /**
     * 工序直通率
     */
    @TableField(value = "direct_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double directRate;

    /**
     * 工序时长
     */
    @TableField(value = "procedure_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double procedureWorkingHour;

    /**
     * 工序流转时长
     */
    /*@TableField(value = "procedure_circulation_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double procedureCirculationHour;*/

    /**
     * 流转时长占比
     */
    /*@TableField(value = "circulation_hour_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double circulationHourRate;*/

    /**
     * 覆盖父类
     */
    @TableField(exist = false)
    private String uniCode;

    /**
     * 业务单元名称
     */
    @TableField(value = "business_unit_name")
    private String businessUnitName;

    /**
     * 订单计划数(生产订单的物料表的计划数量)
     */
    @TableField(value = "order_plan_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double orderPlanQuantity;

    /**
     * 订单完成数(生产订单的物料表的完成数量)
     */
    @TableField(value = "order_produce_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double orderProduceQuantity;

    /**
     * 订单达成率(订单完成数/订单计划数)
     */
    @TableField(value = "order_complete_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double orderCompleteRate;

    /**
     * 订单不良数(生产订单的物料表的不合格数)
     */
    @TableField(value = "order_unqualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double orderUnqualifiedQuantity;

    /**
     * 订单不良率(订单不良数/(订单完成数+订单不良数))
     */
    @TableField(value = "order_unqualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double orderUnqualifiedRate;

    /**
     * 成品当月计划达成率
     */
    @TableField(value = "end_complete_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double endCompleteRate;

    /**
     * 厂区名称
     */
    @TableField(value = "area_name", updateStrategy = FieldStrategy.ALWAYS)
    private String areaName;

}
