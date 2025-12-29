package com.yelink.dfs.metrics.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.metrics.config.MetricsRemark;
import com.yelink.metrics.api.dto.common.BaseMaterialEntity;
import com.yelink.metrics.core.constant.annotations.MetricsColumn;
import com.yelink.metrics.core.constant.annotations.MetricsUniCode;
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
 * 生产月度汇总-按产品
 *
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
//转到metric项目
//@MetricsInfo(comment = "生产月度汇总-按产品", modelCode = "workOrderTarget", diyUniCode = true, hidden = true)
@TableName(value = "dfs_metrics_material_monthly", schema = "dfs_metrics")
public class MetricsMaterialMonthlyEntity extends BaseMaterialEntity {

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @MetricsColumn(comment = "记录日期", filedDefine = FieldDefine.TIME_DIMENSION, timeEnum = TimeDimension.MONTH)
    @TableField(value = "record_time")
    @MetricsUniCode
    private Date recordTime;

    @MetricsColumn(comment = "物料编码", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "material_code")
    @MetricsUniCode
    private String materialCode;

    /**
     * 以下俩产品希望是维度
     */
    @MetricsColumn(comment = "物料名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "material_name")
    private String materialName;

    @MetricsColumn(comment = "物料类型", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "material_type_name")
    private String materialTypeName;

    @MetricsColumn(comment = "计划数", filedDefine = FieldDefine.TARGET)
    @TableField(value = "plan_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double planQuantity;

    @MetricsColumn(comment = "产出数量", filedDefine = FieldDefine.TARGET)
    @TableField(value = "produce_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double produceQuantity;

    @MetricsColumn(comment = "不良数", remark = MetricsRemark.UNQUALIFIED_QUANTITY, filedDefine = FieldDefine.TARGET)
    @TableField(value = "unqualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedQuantity;

//    @MetricsColumn(comment = "不良品记录数量", remark = "流水码去重", filedDefine = FieldDefine.TARGET)
//    @TableField(value = "unqualified_record_quantity", updateStrategy = FieldStrategy.ALWAYS)
//    private Integer unqualifiedRecordQuantity;

    @MetricsColumn(comment = "不良项数", remark = MetricsRemark.UNQUALIFIED_RECORD_ITEM_QUANTITY, filedDefine = FieldDefine.TARGET)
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

    @MetricsColumn(comment = "直通数", remark = MetricsRemark.DIRECT_ACCESS_QUANTITY, filedDefine = FieldDefine.TARGET)
    @TableField(value = "direct_access_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double directAccessQuantity;

    @MetricsColumn(comment = "合格率", remark = MetricsRemark.QUALIFIED_RATE, filedDefine = FieldDefine.TARGET)
    @TableField(value = "qualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double qualifiedRate;

    @MetricsColumn(comment = "直通率", remark = MetricsRemark.DIRECT_ACCESS_RATE, filedDefine = FieldDefine.TARGET)
    @TableField(value = "direct_access_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double directAccessRate;

    @MetricsColumn(comment = "人员投入工时", remark = MetricsRemark.HUMAN_WORKING_HOUR, filedDefine = FieldDefine.TARGET)
    @TableField(value = "human_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double humanWorkingHour;

    @MetricsColumn(comment = "资源投入工时", remark = "生产资源分配时间求和", filedDefine = FieldDefine.TARGET)
    @TableField(value = "resource_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double resourceWorkingHour;

    @MetricsColumn(comment = "产出工时", remark = "完成数/产能", filedDefine = FieldDefine.TARGET)
    @TableField(value = "product_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double productHour;

    @MetricsColumn(comment = "人员生产效率", remark = MetricsRemark.HUMAN_EFFICIENCY_RATE, filedDefine = FieldDefine.TARGET)
    @TableField(value = "human_efficiency_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double humanEfficiencyRate;

    @MetricsColumn(comment = "资源生产效率", remark = "产出工时/资源投入工时", filedDefine = FieldDefine.TARGET)
    @TableField(value = "resource_efficiency_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double resourceEfficiencyRate;

    @MetricsColumn(comment = "告警发生次数", remark = MetricsRemark.ALARM_COUNT, filedDefine = FieldDefine.TARGET)
    @TableField(value = "alarm_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer alarmCount;

    @MetricsColumn(comment = "总处理时长", remark = MetricsRemark.ALARM_DEAL_DURATION_H, filedDefine = FieldDefine.TARGET)
    @TableField(value = "alarm_deal_duration_h", updateStrategy = FieldStrategy.ALWAYS)
    private Double alarmDealDurationH;

    @MetricsColumn(comment = "总故障时长", remark = MetricsRemark.ALARM_RECOVER_DURATION_H, filedDefine = FieldDefine.TARGET)
    @TableField(value = "alarm_recover_duration_h", updateStrategy = FieldStrategy.ALWAYS)
    private Double alarmRecoverDurationH;
}
