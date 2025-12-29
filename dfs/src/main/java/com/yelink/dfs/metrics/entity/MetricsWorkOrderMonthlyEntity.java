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
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
//转到metric项目
//@MetricsInfo(comment = "生产月度汇总-按工单(计划+投产+实际生产)", modelCode = "workOrderTarget", diyUniCode = true)
@TableName(value = "dfs_metrics_work_order_monthly", schema = "dfs_metrics")
public class MetricsWorkOrderMonthlyEntity extends BaseMaterialEntity {


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @MetricsColumn(comment = "记录日期", filedDefine = FieldDefine.TIME_DIMENSION, timeEnum = TimeDimension.MONTH)
    @TableField(value = "record_time")
    @MetricsUniCode
    private Date recordTime;

    @MetricsColumn(comment = "销售订单号")
    @TableField(value = "sale_order_number")
    private String saleOrderNumber;

    @MetricsColumn(comment = "生产订单号")
    @TableField(value = "product_order_number")
    private String productOrderNumber;

    @MetricsColumn(comment = "生产工单号", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "work_order_number")
    @MetricsUniCode
    private String workOrderNumber;

    @MetricsColumn(comment = "物料编码", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "material_code")
    private String materialCode;

    @MetricsColumn(comment = "物料名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "material_name")
    private String materialName;

    @MetricsColumn(comment = "厂区名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "a_name")
    private String aName;

    @MetricsColumn(comment = "业务单元名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "business_unit_name")
    private String businessUnitName;

    @MetricsColumn(comment = "生产资源类型", remark = "工作中心类型", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "work_center_type")
    private String workCenterType;

    @MetricsColumn(comment = "工作中心id", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "work_center_id")
    private Integer workCenterId;

    @MetricsColumn(comment = "工作中心名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "work_center_name")
    private String workCenterName;

    @MetricsColumn(comment = "生产基本单元名称", filedDefine = FieldDefine.ATTACHMENT, remark = "多个按','分隔")
    @TableField(value = "production_basic_unit_name")
    private String productionBasicUnitName;

    @MetricsColumn(comment = "生产基本单元类型", filedDefine = FieldDefine.ATTACHMENT, remark = "模型的类型，多个按','分隔")
    @TableField(value = "production_basic_unit_model_type")
    private String productionBasicUnitModelType;

    @MetricsColumn(comment = "车间id", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "gid")
    private Integer gid;

    @MetricsColumn(comment = "车间名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "gname")
    private String gname;

    @MetricsColumn(comment = "工艺名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "craft_name")
    private String craftName;

    @MetricsColumn(comment = "工序名称", filedDefine = FieldDefine.ATTACHMENT, remark = "多个按','分隔")
    @TableField(value = "craft_procedure_name")
    private String craftProcedureName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @MetricsColumn(comment = "计划开始时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "start_date")
    private Date startDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @MetricsColumn(comment = "计划完成时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "end_date")
    private Date endDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @MetricsColumn(comment = "实际开始时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "actual_start_date")
    private Date actualStartDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @MetricsColumn(comment = "实际完成时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "actual_end_date")
    private Date actualEndDate;



    // ---------指标分界线---------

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

    /**
     * 不良率
     */
    @MetricsColumn(comment = "当月不良率", remark = MetricsRemark.UNQUALIFIED_RATE, filedDefine = FieldDefine.TARGET)
    @TableField(value = "unqualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedRate;

    @MetricsColumn(comment = "工单计划数", remark = MetricsRemark.TOTAL_PLAN_QUANTITY, filedDefine = FieldDefine.TARGET)
    @TableField(value = "total_plan_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double totalPlanQuantity;

    @MetricsColumn(comment = "工单完成数", remark = MetricsRemark.TOTAL_FINISH_QUANTITY, filedDefine = FieldDefine.TARGET)
    @TableField(value = "total_finish_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double totalFinishQuantity;

    @MetricsColumn(comment = "工单达成率", remark = MetricsRemark.TOTAL_ACHIEVEMENT_RATE, filedDefine = FieldDefine.TARGET)
    @TableField(value = "total_achievement_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double totalAchievementRate;


    // ---产能工时
    /**
     * 标准产能, 单位：pcs/时
     */
    @MetricsColumn(comment = "标准产能", remark = "单位：pcs/时", filedDefine = FieldDefine.TARGET)
    @TableField(value = "capacity", updateStrategy = FieldStrategy.ALWAYS)
    private Double capacity;
    /**
     * 标准人效, 单位：pcs/(人*时)
     */
    @MetricsColumn(comment = "标准人效", remark = "单位：pcs/(人*时)", filedDefine = FieldDefine.TARGET)
    @TableField(value = "capacity_per", updateStrategy = FieldStrategy.ALWAYS)
    private Double capacityPer;
    /**
     * --0--
     * 单件标准工时, 单位：时
     */
    @MetricsColumn(comment = "单件标准工时", remark = MetricsRemark.THEORY_HOUR, filedDefine = FieldDefine.TARGET)
    @TableField(value = "theory_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double theoryHour;
    /**
     * 人均单件标准工时, 单位：(人*时)
     */
    @MetricsColumn(comment = "人均单件标准工时", remark = MetricsRemark.THEORY_HOUR_PER, filedDefine = FieldDefine.TARGET)
    @TableField(value = "theory_hour_per", updateStrategy = FieldStrategy.ALWAYS)
    private Double theoryHourPer;
    /**
     * --0--
     * 计划标准工时, 单位：时
     */
    @MetricsColumn(comment = "计划标准工时", remark = MetricsRemark.PLAN_THEORY_HOUR, filedDefine = FieldDefine.TARGET)
    @TableField(value = "plan_theory_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double planTheoryHour;
    /**
     * 人均计划标准工时, 单位：(人*时)
     */
    @MetricsColumn(comment = "人均计划标准工时", remark = MetricsRemark.PLAN_THEORY_HOUR_PER, filedDefine = FieldDefine.TARGET)
    @TableField(value = "plan_theory_hour_per", updateStrategy = FieldStrategy.ALWAYS)
    private Double planTheoryHourPer;

    /**
     * --0--
     * 产出标准工时, 单位：时
     */
    @MetricsColumn(comment = "产出标准工时", remark = MetricsRemark.PRODUCT_HOUR, filedDefine = FieldDefine.TARGET)
    @TableField(value = "product_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double productHour;
    /**
     * 人均产出标准工时, 单位：(人*时)
     */
    @MetricsColumn(comment = "人均产出标准工时", remark = MetricsRemark.PRODUCT_HOUR_PER, filedDefine = FieldDefine.TARGET)
    @TableField(value = "product_hour_per", updateStrategy = FieldStrategy.ALWAYS)
    private Double productHourPer;

    /**
     * --0--
     * 人员投入工时
     */
    @MetricsColumn(comment = "人员投入工时", remark = MetricsRemark.HUMAN_WORKING_HOUR, filedDefine = FieldDefine.TARGET)
    @TableField(value = "human_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double humanWorkingHour;

    /**
     * 设备投入工时
     */
    @MetricsColumn(comment = "设备投入工时", remark = MetricsRemark.DEVICE_WORKING_HOUR, filedDefine = FieldDefine.TARGET)
    @TableField(value = "device_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double deviceWorkingHour;
    /**
     * 产线投入工时
     */
    @MetricsColumn(comment = "产线投入工时", remark = MetricsRemark.LINE_WORKING_HOUR, filedDefine = FieldDefine.TARGET)
    @TableField(value = "line_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double lineWorkingHour;
    /**
     * 班组投入工时
     */
    @MetricsColumn(comment = "班组投入工时", remark = MetricsRemark.TEAM_WORKING_HOUR, filedDefine = FieldDefine.TARGET)
    @TableField(value = "team_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double teamWorkingHour;

    /**
     * --0--
     * 人员生产效率
     */
    @MetricsColumn(comment = "人员生产效率", remark = MetricsRemark.HUMAN_EFFICIENCY_RATE, filedDefine = FieldDefine.TARGET)
    @TableField(value = "human_efficiency_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double humanEfficiencyRate;

    /**
     * 设备生产效率
     */
    @MetricsColumn(comment = "设备生产效率", remark = MetricsRemark.DEVICE_EFFICIENCY_RATE, filedDefine = FieldDefine.TARGET)
    @TableField(value = "device_efficiency_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double deviceEfficiencyRate;
    /**
     * 产线生产效率
     */
    @MetricsColumn(comment = "产线生产效率", remark = MetricsRemark.LINE_EFFICIENCY_RATE, filedDefine = FieldDefine.TARGET)
    @TableField(value = "line_efficiency_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double lineEfficiencyRate;
    /**
     * 班组生产效率
     */
    @MetricsColumn(comment = "班组生产效率", remark = MetricsRemark.TEAM_EFFICIENCY_RATE, filedDefine = FieldDefine.TARGET)
    @TableField(value = "team_efficiency_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double teamEfficiencyRate;

}
