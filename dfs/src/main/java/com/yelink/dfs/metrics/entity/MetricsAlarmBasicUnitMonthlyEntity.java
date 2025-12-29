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
 * 告警每月汇总-按告警+生产基本单元
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
//转到metric项目
//@MetricsInfo(comment = "告警每月汇总-按告警+生产基本单元", modelEnum = DfsModelType.class, modelCode = "alarmTarget", diyUniCode = true)
@TableName(value = "dfs_metrics_alarm_basic_unit_monthly", schema = "dfs_metrics")
public class MetricsAlarmBasicUnitMonthlyEntity extends BaseMetricsEntity {

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @MetricsColumn(comment = "记录日期", filedDefine = FieldDefine.TIME_DIMENSION, timeEnum = TimeDimension.MONTH)
    @TableField(value = "record_time")
    @MetricsUniCode
    private Date recordTime;

    @MetricsColumn(comment = "告警编码", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "alarm_definition_code")
    @MetricsUniCode
    private String alarmDefinitionCode;

    @MetricsColumn(comment = "生产资源类型", remark = "工作中心类型", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "work_center_type")
    @MetricsUniCode
    private String workCenterType;

    @MetricsColumn(comment = "生产基本单元id", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "production_basic_unit_id")
    @MetricsUniCode
    private Integer productionBasicUnitId;

    // =======附属信息

    @MetricsColumn(comment = "告警类型", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "alarm_classify_name")
    private String alarmClassifyName;

    @MetricsColumn(comment = "告警名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "alarm_name")
    private String alarmName;

    @MetricsColumn(comment = "严重程度", remark = "默认的告警级别", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "alarm_level")
    private String alarmLevel;

    @MetricsColumn(comment = "业务单元名称", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "business_unit_name")
    private String businessUnitName;

    @MetricsColumn(comment = "车间名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "gname")
    private String gname;

    @MetricsColumn(comment = "工作中心名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "work_center_name")
    private String workCenterName;

    @MetricsColumn(comment = "生产基本单元编码", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "production_basic_unit_code")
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



    // --------- 以下是指标  ----------


    @MetricsColumn(comment = "发生次数", remark = "次数计数", filedDefine = FieldDefine.TARGET)
    @TableField(value = "alarm_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer alarmCount;

    @MetricsColumn(comment = "平均响应时长", remark = "创建 -> 处理中（未处理按当前时间）", filedDefine = FieldDefine.TARGET)
    @TableField(value = "average_alarm_response_duration_h", updateStrategy = FieldStrategy.ALWAYS)
    private Double averageAlarmResponseDurationH;

    @MetricsColumn(comment = "平均处理时长", remark = "处理中 -> 恢复", filedDefine = FieldDefine.TARGET)
    @TableField(value = "average_alarm_deal_duration_h", updateStrategy = FieldStrategy.ALWAYS)
    private Double averageAlarmDealDurationH;

    @MetricsColumn(comment = "平均恢复时长", remark = "创建 -> 恢复（未恢复按当前时间）", filedDefine = FieldDefine.TARGET)
    @TableField(value = "average_alarm_recover_duration_h", updateStrategy = FieldStrategy.ALWAYS)
    private Double averageAlarmRecoverDurationH;

    @MetricsColumn(comment = "总处理时长", remark = MetricsRemark.ALARM_DEAL_DURATION_H, filedDefine = FieldDefine.TARGET)
    @TableField(value = "alarm_deal_duration_h", updateStrategy = FieldStrategy.ALWAYS)
    private Double alarmDealDurationH;

    @MetricsColumn(comment = "总故障时长", remark = MetricsRemark.ALARM_RECOVER_DURATION_H, filedDefine = FieldDefine.TARGET)
    @TableField(value = "alarm_recover_duration_h", updateStrategy = FieldStrategy.ALWAYS)
    private Double alarmRecoverDurationH;



}
