package com.yelink.dfs.entity.target.metrics;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.metrics.api.dto.common.BaseMaterialEntity;
import com.yelink.metrics.core.constant.annotations.MetricsColumn;
import com.yelink.metrics.core.constant.annotations.MetricsInfo;
import com.yelink.metrics.core.constant.enums.FieldDefine;
import com.yelink.metrics.core.constant.enums.TimeDimension;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author shiqidi
 * 生产订单 每日统计
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
//@MetricsInfo(comment = "生产日汇总-按生产订单", modelCode = "productOrderTarget")
@TableName(value = "dfs_metrics_product_order_daily", schema = "dfs_metrics")
public class MetricsProductOrderDailyEntity extends BaseMaterialEntity {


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
    @MetricsColumn(comment = "生产订单号")
    private String productOrderNumber;

    @MetricsColumn(comment = "物料编码")
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 记录日期（统计日期）
     */
    @MetricsColumn(comment = "记录日期", filedDefine = FieldDefine.TIME_DIMENSION, timeEnum = TimeDimension.DAY)
    @TableField(value = "record_date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    /**
     * 成品计划数量: 订单对应工单的（成品当日计划数）
     */
    @MetricsColumn(comment = "成品当日计划数",remark = "对应订单的生产日计划数量求和", filedDefine = FieldDefine.TARGET)
    @TableField(value = "end_plan_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double endPlanQuantity;

    /**
     * 成品产出数量: 订单对应工单的（成品当日完成数）
     */
    @MetricsColumn(comment = "成品当日完成数",remark = "订单最后一道工序的报工数量or产出工位日过站数量求和", filedDefine = FieldDefine.TARGET)
    @TableField(value = "end_produce_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double endProduceQuantity;

    /**
     * 成品不良数量（成品当日不良数）
     */
    @MetricsColumn(comment = "成品当日不良数",remark = "订单最后一道工序上报不良or工位机上报不良，且未经维修的数量", filedDefine = FieldDefine.TARGET)
    @TableField(value = "end_unqualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double endUnqualifiedQuantity;

    /**
     * 成品合格率: 成品产出数/（成品产出数+成品不良数）*100% (成品日合格率)
     */
    @MetricsColumn(comment = "成品日合格率",remark = "成品当日完成数/（成品当日完成数+成品当日不良数）", filedDefine = FieldDefine.TARGET)
    @TableField(value = "end_qualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double endQualifiedRate;

    /**
     * 计划数量: 订单对应工单的
     */
    @TableField(value = "plan_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double planQuantity;

    /**
     * 产出数量: 订单对应工单的（工序日完成数）
     */
    @MetricsColumn(comment = "工序日完成数",remark = "订单对应工单的完成数之和", filedDefine = FieldDefine.TARGET)
    @TableField(value = "produce_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double produceQuantity;

    /**
     * 不良数量: 订单对应工单的（工序日不良数）
     */
    @MetricsColumn(comment = "工序日不良数",remark = "订单对应工单的不良数之和", filedDefine = FieldDefine.TARGET)
    @TableField(value = "unqualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedQuantity;

    /**
     * 合格率: 订单产出数/（订单产出数+订单不良数）*100% （工序日合格率）
     */
    @MetricsColumn(comment = "工序日合格率",remark = "工序日完成数/（工序日完成数+工序日不良数）", filedDefine = FieldDefine.TARGET)
    @TableField(value = "qualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double qualifiedRate;


    /**
     * 最新统计时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;


    /**
     * 不良品记录数量: 流水码去重
     */
    /*@MetricsColumn(comment = "工序日不良品记录数量",remark = "流水码去重", filedDefine = FieldDefine.TARGET)
    @TableField(value = "unqualified_record_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedRecordQuantity;*/

    /**
     * 不良项记录数量: 流水码不去重
     */
    @MetricsColumn(comment = "工序日不良项记录数量",remark = "流水码不去重", filedDefine = FieldDefine.TARGET)
    @TableField(value = "unqualified_record_item_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedRecordItemQuantity;

    /**
     * 成品不良品记录数量: 流水码去重
     */
    /*@MetricsColumn(comment = "成品不良品记录数量",remark = "流水码去重", filedDefine = FieldDefine.TARGET)
    @TableField(value = "end_unqualified_record_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double endUnqualifiedRecordQuantity;*/

    /**
     * 成品不良项记录数量: 流水码不去重
     */
    @MetricsColumn(comment = "成品不良项记录数量",remark = "流水码不去重", filedDefine = FieldDefine.TARGET)
    @TableField(value = "end_unqualified_record_item_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double endUnqualifiedRecordItemQuantity;

    /**
     * 销售订单号
     */
    @MetricsColumn(comment = "销售订单号")
    @TableField(value = "sale_order_number", updateStrategy = FieldStrategy.ALWAYS)
    private String saleOrderNumber;

    /**
     * 客户名称
     */
    @MetricsColumn(comment = "客户名称", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "customer_name", updateStrategy = FieldStrategy.ALWAYS)
    private String customerName;

    /**
     * 计划开始时间
     */
    @MetricsColumn(comment = "计划开始时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "plan_start_time", updateStrategy = FieldStrategy.ALWAYS)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planStartTime;

    /**
     * 计划结束时间
     */
    @MetricsColumn(comment = "计划结束时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "plan_end_date", updateStrategy = FieldStrategy.ALWAYS)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planEndDate;

    /**
     * 实际开始时间
     */
    @MetricsColumn(comment = "实际开始时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "actual_start_date", updateStrategy = FieldStrategy.ALWAYS)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualStartDate;

    /**
     * 实际结束时间
     */
    @MetricsColumn(comment = "实际结束时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "actual_end_date", updateStrategy = FieldStrategy.ALWAYS)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualEndDate;

    /**
     * 单件理论工时
     */
    @MetricsColumn(comment = "单件理论工时",remark = "（工单计划数/生产订单计划数 * 工单单件理论工时）再进行累加", filedDefine = FieldDefine.TARGET)
    @TableField(value = "single_theory_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double singleTheoryHour;

    /**
     * 计划理论工时
     */
    @MetricsColumn(comment = "计划理论工时",remark = "单件理论工时 * 计划数量 再进行累加", filedDefine = FieldDefine.TARGET)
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
     * 成品日直通数
     */
    @TableField(value = "end_direct_access_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double endDirectAccessQuantity;

    /**
     * 成品日不良率 (成品当日不良数/（成品当日完成数+成品当日不良数）)
     */
    @TableField(value = "end_unqualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double endUnqualifiedRate;

    /**
     * 成品日直通率 (直通数/（完成数+维修报废数）)
     */
    @TableField(value = "end_direct_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double endDirectRate;

    /**
     * 工序日直通数
     */
    @TableField(value = "direct_access_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double directAccessQuantity;

    /**
     * 工序日不良率 （工序日不良数/（工序日完成数+工序日不良数））
     */
    @TableField(value = "unqualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedRate;

    /**
     * 工序日直通率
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
     * 成品总计划数
     */
    @TableField(value = "end_total_plan_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double endTotalPlanQuantity;

    /**
     * 成品总完成数
     */
    @TableField(value = "end_total_produce_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double endTotalProduceQuantity;

    /**
     * 成品总不良数
     */
    @TableField(value = "end_total_unqualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double endTotalUnqualifiedQuantity;

    /**
     * 成品总不良品记录数量: 流水码去重
     */
    /*@TableField(value = "end_total_unqualified_record_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double endTotalUnqualifiedRecordQuantity;*/

    /**
     * 成品总不良项记录数量: 流水码不去重
     */
    @TableField(value = "end_total_unqualified_record_item_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double endTotalUnqualifiedRecordItemQuantity;

    /**
     * 成品总直通数
     */
    @TableField(value = "end_total_direct_access_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double endTotalDirectAccessQuantity;

    /**
     * 成品总合格率
     */
    @TableField(value = "end_total_qualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double endTotalQualifiedRate;

    /**
     * 成品总不良率
     */
    @TableField(value = "end_total_unqualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double endTotalUnqualifiedRate;

    /**
     * 成品总直通率
     */
    @TableField(value = "end_total_direct_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double endTotalDirectRate;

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
     * 成品当日计划达成率
     */
    @TableField(value = "end_complete_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double endCompleteRate;

    /**
     * 厂区名称
     */
    @TableField(value = "area_name", updateStrategy = FieldStrategy.ALWAYS)
    private String areaName;

}
