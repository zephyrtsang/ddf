package com.yelink.dfs.metrics.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.metrics.config.MetricsRemark;
import com.yelink.metrics.core.constant.annotations.MetricsColumn;
import com.yelink.metrics.core.constant.annotations.MetricsUniCode;
import com.yelink.metrics.core.constant.enums.FieldDefine;
import com.yelink.metrics.core.constant.enums.TimeDimension;
import com.yelink.metrics.core.domain.BaseMetricsEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 生产月度汇总-按生产基本单元
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
//转到metric项目
//@MetricsInfo(comment = "生产月度汇总-按生产基本单元", modelCode = "workOrderTarget", diyUniCode = true)
@TableName(value = "dfs_metrics_basic_unit_monthly", schema = "dfs_metrics")
public class MetricsBasicUnitMonthlyEntity extends BaseMetricsEntity {

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @MetricsColumn(comment = "记录日期", filedDefine = FieldDefine.TIME_DIMENSION, timeEnum = TimeDimension.MONTH)
    @TableField(value = "record_time")
    @MetricsUniCode
    private Date recordTime;

    @MetricsColumn(comment = "业务单元名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "business_unit_name")
    @MetricsUniCode
    private String businessUnitName;

    @MetricsColumn(comment = "生产资源类型", remark = "工作中心类型", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "work_center_type")
    @MetricsUniCode
    private String workCenterType;

    @MetricsColumn(comment = "工作中心id", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "work_center_id")
    private Integer workCenterId;

    @MetricsColumn(comment = "工作中心名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "work_center_name")
    private String workCenterName;

    @MetricsColumn(comment = "生产基本单元id", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "production_basic_unit_id")
    @MetricsUniCode
    private Integer productionBasicUnitId;

    @MetricsColumn(comment = "生产基本单元编码", filedDefine = FieldDefine.ATTACHMENT)
//    @TableField(value = "production_basic_unit_code")
    private String productionBasicUnitCode;

    /**
     * 产品希望这个是维度
     */
    @MetricsColumn(comment = "生产基本单元名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "production_basic_unit_name")
    private String productionBasicUnitName;

    @MetricsColumn(comment = "生产基本单元类型", remark = "模型的类型", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "production_basic_unit_model_type")
    private String productionBasicUnitModelType;

    @MetricsColumn(comment = "车间id", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "gid")
    private Integer gid;

    @MetricsColumn(comment = "车间名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "gname")
    private String gname;


    // --------- 以下是指标  ----------

    @MetricsColumn(comment = "新增工单数", filedDefine = FieldDefine.TARGET, remark = "周期内新增的工单计数")
    @TableField(value = "add_work_order_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer addWorkOrderCount;

    @MetricsColumn(comment = "完成工单数", filedDefine = FieldDefine.TARGET, remark = "周期内完成的工单计数")
    @TableField(value = "finish_work_order_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer finishWorkOrderCount;

    @MetricsColumn(comment = "及时完成工单数", filedDefine = FieldDefine.TARGET, remark = "周期内在计划完成时间内完成的工单计数")
    @TableField(value = "timely_work_order_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer timelyWorkOrderCount;

    @MetricsColumn(comment = "延误完成工单数", filedDefine = FieldDefine.TARGET, remark = "周期内超出计划完成时间完成的工单计数")
    @TableField(value = "delay_work_order_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer delayWorkOrderCount;

    @MetricsColumn(comment = "当月计划数", filedDefine = FieldDefine.TARGET)
    @TableField(value = "plan_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double planQuantity;

    @MetricsColumn(comment = "当月完成数", remark = MetricsRemark.PRODUCE_QUANTITY, filedDefine = FieldDefine.TARGET)
    @TableField(value = "produce_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double produceQuantity;

    @MetricsColumn(comment = "当月不良数", remark = MetricsRemark.UNQUALIFIED_QUANTITY, filedDefine = FieldDefine.TARGET)
    @TableField(value = "unqualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedQuantity;

    @MetricsColumn(comment = "当月不良项数", remark = MetricsRemark.UNQUALIFIED_RECORD_ITEM_QUANTITY, filedDefine = FieldDefine.TARGET)
    @TableField(value = "unqualified_record_item_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Integer unqualifiedRecordItemQuantity;

    @MetricsColumn(comment = "维修数", remark = MetricsRemark.REPAIR_QUANTITY, filedDefine = FieldDefine.TARGET)
    @TableField(value = "repair_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double repairQuantity;

    @MetricsColumn(comment = "维修报废数", remark = MetricsRemark.REPAIR_SCRAP_QUANTITY, filedDefine = FieldDefine.TARGET)
    @TableField(value = "repair_scrap_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double repairScrapQuantity;

    @MetricsColumn(comment = "维修合格数", remark = MetricsRemark.REPAIR_QUALIFIED_QUANTITY, filedDefine = FieldDefine.TARGET)
    @TableField(value = "repair_qualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double repairQualifiedQuantity;

    @MetricsColumn(comment = "当月直通数", remark = MetricsRemark.DIRECT_ACCESS_QUANTITY, filedDefine = FieldDefine.TARGET)
    @TableField(value = "direct_access_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double directAccessQuantity;

    @MetricsColumn(comment = "当月合格率", remark = MetricsRemark.QUALIFIED_RATE, filedDefine = FieldDefine.TARGET)
    @TableField(value = "qualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double qualifiedRate;

    @MetricsColumn(comment = "当月直通率", remark = MetricsRemark.DIRECT_ACCESS_RATE, filedDefine = FieldDefine.TARGET)
    @TableField(value = "direct_access_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double directAccessRate;

    @MetricsColumn(comment = "当月计划达成率", remark = MetricsRemark.PLAN_ACHIEVEMENT_RATE, filedDefine = FieldDefine.TARGET)
    @TableField(value = "plan_achievement_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double planAchievementRate;

    @MetricsColumn(comment = "告警发生次数", remark = MetricsRemark.ALARM_COUNT, filedDefine = FieldDefine.TARGET)
    @TableField(value = "alarm_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer alarmCount;

    @MetricsColumn(comment = "总处理时长", remark = MetricsRemark.ALARM_DEAL_DURATION_H, filedDefine = FieldDefine.TARGET)
    @TableField(value = "alarm_deal_duration_h", updateStrategy = FieldStrategy.ALWAYS)
    private Double alarmDealDurationH;

    @MetricsColumn(comment = "总故障时长", remark = MetricsRemark.ALARM_RECOVER_DURATION_H, filedDefine = FieldDefine.TARGET)
    @TableField(value = "alarm_recover_duration_h", updateStrategy = FieldStrategy.ALWAYS)
    private Double alarmRecoverDurationH;

    // --------v3.25

    @MetricsColumn(comment = "厂区名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "a_name")
    private String aName;

    @MetricsColumn(comment = "当月不良率", remark = MetricsRemark.UNQUALIFIED_RATE, filedDefine = FieldDefine.TARGET)
    @TableField(value = "unqualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedRate;


}
