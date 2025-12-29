package com.yelink.dfs.entity.target.metrics;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.metrics.config.MetricsRemark;
import com.yelink.metrics.api.dto.common.BaseMaterialEntity;
import com.yelink.metrics.core.constant.annotations.MetricsColumn;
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
 * 生产日汇总-按工单(计划+投产+实际生产)
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
//转到metric项目
//@MetricsInfo(comment = "生产日汇总-按工单(有当日计划或实际投产）", modelCode = "workOrderTarget", targetName = "workOrderDailyProgress", methodName = "systemCollectWorkOrderDailyProgress")
@TableName(value = "dfs_metrics_work_order_daily", schema = "dfs_metrics")
public class MetricsWorkOrderDailyEntity extends BaseMaterialEntity {


    /**
     * 工单
     */
    @TableField(value = "work_order_number")
    @MetricsColumn(comment = "生产工单号", filedDefine = FieldDefine.DIMENSION)
    private String workOrderNumber;

    @TableField(value = "material_code")
    @MetricsColumn(comment = "物料编码", filedDefine = FieldDefine.DIMENSION)
    private String materialCode;


    /**
     * 记录日期
     */
    @TableField(value = "record_date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @MetricsColumn(comment = "记录日期", filedDefine = FieldDefine.TIME_DIMENSION, timeEnum = TimeDimension.DAY)
    private Date recordDate;


    /**
     * 工作中心类型
     */
    @TableField(value = "work_center_type")
    @MetricsColumn(comment = "生产资源类型", filedDefine = FieldDefine.DIMENSION)
    private String workCenterType;

    /**
     * 工作中心id
     */
    @TableField(value = "work_center_id")
    @MetricsColumn(comment = "工作中心id")
    private Integer workCenterId;
    /**
     * 工作中心名称
     */
    @TableField(value = "work_center_name")
    @MetricsColumn(comment = "工作中心名称", filedDefine = FieldDefine.DIMENSION)
    private String workCenterName;
    /**
     * 生产基本单元id
     */
    @TableField(value = "production_basic_unit_id")
    @MetricsColumn(comment = "生产基本单元id")
    private String productionBasicUnitId;

    /**
     * 生产基本单元名称
     */
    @TableField(value = "production_basic_unit_name")
    @MetricsColumn(comment = "生产基本单元名称", filedDefine = FieldDefine.DIMENSION)
    private String productionBasicUnitName;

    // ---------------- v3.22

    /**
     * 覆盖父类
     */
    @TableField(exist = false)
    private String uniCode;

    @TableField(value = "sale_order_number")
    @MetricsColumn(comment = "销售订单号")
    private String saleOrderNumber;

    @TableField(value = "product_order_number")
    @MetricsColumn(comment = "生产订单号")
    private String productOrderNumber;

    @TableField(value = "work_order_name")
    @MetricsColumn(comment = "生产工单名称")
    private String workOrderName;

    @TableField(value = "a_name")
    @MetricsColumn(comment = "厂区名称", filedDefine = FieldDefine.DIMENSION)
    private String aName;

    @TableField(value = "business_unit_name")
    @MetricsColumn(comment = "业务单元名称", filedDefine = FieldDefine.DIMENSION)
    private String businessUnitName;

    @TableField(value = "production_basic_unit_model_type")
    @MetricsColumn(comment = "生产基本单元类型", filedDefine = FieldDefine.DIMENSION)
    private String productionBasicUnitModelType;

    @TableField(value = "gid")
    @MetricsColumn(comment = "车间id")
    private Integer gid;

    @TableField(value = "gname")
    @MetricsColumn(comment = "车间名称", filedDefine = FieldDefine.DIMENSION)
    private String gname;

    @TableField(value = "craft_code")
    @MetricsColumn(comment = "工艺编码", filedDefine = FieldDefine.DIMENSION)
    private String craftCode;

    @TableField(value = "craft_name")
    @MetricsColumn(comment = "工艺名称", filedDefine = FieldDefine.DIMENSION)
    private String craftName;

    @TableField(value = "craft_procedure_name")
    @MetricsColumn(comment = "工序名称", remark = "多个按','分隔", filedDefine = FieldDefine.ATTACHMENT)
    private String craftProcedureName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "start_date")
    @MetricsColumn(comment = "计划开始时间", filedDefine = FieldDefine.ATTACHMENT)
    private Date startDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "end_date")
    @MetricsColumn(comment = "计划完成时间", filedDefine = FieldDefine.ATTACHMENT)
    private Date endDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "actual_start_date")
    @MetricsColumn(comment = "实际开始时间", filedDefine = FieldDefine.ATTACHMENT)
    private Date actualStartDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "actual_end_date")
    @MetricsColumn(comment = "实际完成时间", filedDefine = FieldDefine.ATTACHMENT)
    private Date actualEndDate;

    @TableField(value = "state")
//    @MetricsColumn(comment = "状态码")
    private Integer state;

    @TableField(value = "state_name")
    @MetricsColumn(comment = "工单状态")
    private String stateName;

    @TableField(value = "remark")
    @MetricsColumn(comment = "工单备注", filedDefine = FieldDefine.ATTACHMENT)
    private String remark;


    // ------------------- 指标-----------------

    /**
     * 工单计划数
     */
    @TableField(value = "total_plan_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "工单计划数", remark = MetricsRemark.TOTAL_PLAN_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double totalPlanQuantity;
    /**
     * 工单完成数
     */
    @TableField(value = "total_finish_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "工单完成数", remark = MetricsRemark.TOTAL_FINISH_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double totalFinishQuantity;
    /**
     * 工单达成率
     */
    @TableField(value = "total_achievement_rate", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "工单达成率", remark = MetricsRemark.TOTAL_ACHIEVEMENT_RATE, filedDefine = FieldDefine.TARGET)
    private Double totalAchievementRate;
    /**
     * 工单不良数
     */
    @TableField(value = "total_unqualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "工单不良数", remark = MetricsRemark.TOTAL_UNQUALIFIED_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double totalUnqualifiedQuantity;
    /**
     * 工单不良项数
     */
    @TableField(value = "total_unqualified_record_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "工单不良项数", remark = MetricsRemark.TOTAL_UNQUALIFIED_RECORD_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double totalUnqualifiedRecordQuantity;
    /**
     * 工单直通数
     */
    @TableField(value = "total_direct_access_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "工单直通数", filedDefine = FieldDefine.TARGET)
    private Double totalDirectAccessQuantity;
    /**
     * 工单合格率
     */
    @TableField(value = "total_qualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "工单合格率", remark = MetricsRemark.TOTAL_QUALIFIED_RATE, filedDefine = FieldDefine.TARGET)
    private Double totalQualifiedRate;


    /**
     * 计划数量
     */
    @TableField(value = "plan_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "当日计划数", filedDefine = FieldDefine.TARGET)
    private Double planQuantity;

    /**
     * 产出数量
     */
    @TableField(value = "produce_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "当日完成数", remark = MetricsRemark.PRODUCE_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double produceQuantity;

    /**
     * 不良数量
     */
    @TableField(value = "unqualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "当日不良数", remark = MetricsRemark.UNQUALIFIED_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double unqualifiedQuantity;

//
//    /**
//     * 不良品记录数量: 流水码去重
//     */
//    @TableField(value = "unqualified_record_quantity", updateStrategy = FieldStrategy.ALWAYS)
//    private Double unqualifiedRecordQuantity;

    /**
     * 不良项记录数量: 流水码不去重
     */
    @TableField(value = "unqualified_record_item_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "当日不良项数", remark = MetricsRemark.UNQUALIFIED_RECORD_ITEM_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double unqualifiedRecordItemQuantity;

    /**
     * 直通数 = 流水码标记为产出的 - (维修记录在此批流水码中且去重)
     */
    @TableField(value = "direct_access_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "当日直通数", remark = MetricsRemark.DIRECT_ACCESS_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double directAccessQuantity;

    /**
     * 流水码标记为产出的数量：用于计算直通率
     * 不需要展示
     */
    @TableField(value = "flow_code_report_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double flowCodeReportQuantity;

    /**
     * 当日在岗人数
     */
    @TableField(value = "working_people_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "当日在岗人数", remark = MetricsRemark.WORKING_PEOPLE_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double workingPeopleQuantity;

//    /**
//     * 实际投入工时
//     */
//    @TableField(value = "actual_working_hour", updateStrategy = FieldStrategy.ALWAYS)
//    private Double actualWorkingHour;

    /**
     * 当日合格率 = 工单产出数 / (工单产出数 + 工单不良数) * 100%
     */
    @TableField(value = "qualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "当日合格率", remark = MetricsRemark.QUALIFIED_RATE, filedDefine = FieldDefine.TARGET)
    private Double qualifiedRate;

//    /**
//     * 生产效率 = 理论产出工时 / 实际投入工时 * 100%
//     */
//    @TableField(value = "product_efficiency_rate", updateStrategy = FieldStrategy.ALWAYS)
//    private Double productEfficiencyRate;

//    /**
//     * 绩效 = 生产效率 - 1
//     */
//    @TableField(value = "achievements", updateStrategy = FieldStrategy.ALWAYS)
//    private Double achievements;

    /**
     * 返修数： 单品去重计数
     */
    @TableField(value = "repair_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "维修数", remark = MetricsRemark.REPAIR_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double repairQuantity;

    /**
     * 返修良品数（维修判定: 不报废的单品计数）
     */
    @TableField(value = "repair_qualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "维修合格数", remark = MetricsRemark.REPAIR_QUALIFIED_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double repairQualifiedQuantity;

//    /**
//     * 当日返修率 = 返修数 / (工单产出数 + 返修数 - 返修良品数)
//     */
//    @TableField(value = "repair_quantity_rate", updateStrategy = FieldStrategy.ALWAYS)
//    private Double repairQuantityRate;


    @TableField(value = "direct_access_rate", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "当日直通率", remark = MetricsRemark.DIRECT_ACCESS_RATE, filedDefine = FieldDefine.TARGET)
    private Double directAccessRate;

    /**
     * 计划达成率 = 实际生产数/计划生产数
     */
    @TableField(value = "plan_achievement_rate", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "当日计划达成率", remark = MetricsRemark.PLAN_ACHIEVEMENT_RATE, filedDefine = FieldDefine.TARGET)
    private Double planAchievementRate;

    @TableField(value = "alarm_count", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "告警发生次数", remark = MetricsRemark.ALARM_COUNT, filedDefine = FieldDefine.TARGET)
    private Integer alarmCount;

    @TableField(value = "alarm_deal_duration_h", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "总处理时长", remark = MetricsRemark.ALARM_DEAL_DURATION_H, filedDefine = FieldDefine.TARGET)
    private Double alarmDealDurationH;

    @TableField(value = "alarm_recover_duration_h", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "总故障时长", remark = MetricsRemark.ALARM_RECOVER_DURATION_H, filedDefine = FieldDefine.TARGET)
    private Double alarmRecoverDurationH;

    // V3.25

    /**
     * 不良率
     */
    @TableField(value = "unqualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "当日不良率", remark = MetricsRemark.UNQUALIFIED_RATE, filedDefine = FieldDefine.TARGET)
    private Double unqualifiedRate;

    /**
     * 维修报废数
     */
    @TableField(value = "repair_scrap_quantity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "维修报废数", remark = MetricsRemark.REPAIR_SCRAP_QUANTITY, filedDefine = FieldDefine.TARGET)
    private Double repairScrapQuantity;


    /**
     * 标准产能, 单位：pcs/时
     */
    @TableField(value = "capacity", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "标准产能", remark = "单位：pcs/时", filedDefine = FieldDefine.TARGET)
    private Double capacity;
    /**
     * 标准人效, 单位：pcs/(人*时)
     */
    @TableField(value = "capacity_per", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "标准人效", remark = "单位：pcs/(人*时)", filedDefine = FieldDefine.TARGET)
    private Double capacityPer;
    /**
     * --0--
     * 单件标准工时, 单位：时
     */
    @TableField(value = "theory_hour", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "单件标准工时", remark = MetricsRemark.THEORY_HOUR, filedDefine = FieldDefine.TARGET)
    private Double theoryHour;
    /**
     * 人均单件标准工时, 单位：(人*时)
     */
    @TableField(value = "theory_hour_per", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "人均单件标准工时", remark = MetricsRemark.THEORY_HOUR_PER, filedDefine = FieldDefine.TARGET)
    private Double theoryHourPer;
    /**
     * --0--
     * 计划标准工时, 单位：时
     */
    @TableField(value = "plan_theory_hour", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "计划标准工时", remark = MetricsRemark.PLAN_THEORY_HOUR, filedDefine = FieldDefine.TARGET)
    private Double planTheoryHour;
    /**
     * 人均计划标准工时, 单位：(人*时)
     */
    @TableField(value = "plan_theory_hour_per", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "人均计划标准工时", remark = MetricsRemark.PLAN_THEORY_HOUR_PER, filedDefine = FieldDefine.TARGET)
    private Double planTheoryHourPer;
    /**
     * --0--
     * 产出标准工时, 单位：时
     */
    @TableField(value = "theory_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "产出标准工时", remark = MetricsRemark.PRODUCT_HOUR, filedDefine = FieldDefine.TARGET)
    private Double theoryWorkingHour;
    /**
     * 人均产出标准工时, 单位：(人*时)
     */
    @TableField(value = "theory_working_hour_per", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "人均产出标准工时", remark = MetricsRemark.PRODUCT_HOUR_PER, filedDefine = FieldDefine.TARGET)
    private Double theoryWorkingHourPer;


    /**
     * 人员投入工时
     */
    @TableField(value = "human_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "人员投入工时", remark = MetricsRemark.HUMAN_WORKING_HOUR, filedDefine = FieldDefine.TARGET)
    private Double humanWorkingHour;
    /**
     * 设备投入工时
     */
    @TableField(value = "device_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "设备投入工时", remark = MetricsRemark.DEVICE_WORKING_HOUR, filedDefine = FieldDefine.TARGET)
    private Double deviceWorkingHour;
    /**
     * 产线投入工时
     */
    @TableField(value = "line_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "产线投入工时", remark = MetricsRemark.LINE_WORKING_HOUR, filedDefine = FieldDefine.TARGET)
    private Double lineWorkingHour;
    /**
     * 班组投入工时
     */
    @TableField(value = "team_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "班组投入工时", remark = MetricsRemark.TEAM_WORKING_HOUR, filedDefine = FieldDefine.TARGET)
    private Double teamWorkingHour;

    /**
     * --0--
     * 人员生产效率
     */
    @TableField(value = "human_efficiency_rate", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "人员生产效率", remark = MetricsRemark.HUMAN_EFFICIENCY_RATE, filedDefine = FieldDefine.TARGET)
    private Double humanEfficiencyRate;

    /**
     * 设备生产效率
     */
    @TableField(value = "device_efficiency_rate", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "设备生产效率", remark = MetricsRemark.DEVICE_EFFICIENCY_RATE, filedDefine = FieldDefine.TARGET)
    private Double deviceEfficiencyRate;
    /**
     * 产线生产效率
     */
    @TableField(value = "line_efficiency_rate", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "产线生产效率", remark = MetricsRemark.LINE_EFFICIENCY_RATE, filedDefine = FieldDefine.TARGET)
    private Double lineEfficiencyRate;

    /**
     * 班组生产效率
     */
    @TableField(value = "team_efficiency_rate", updateStrategy = FieldStrategy.ALWAYS)
    @MetricsColumn(comment = "班组生产效率", remark = MetricsRemark.TEAM_EFFICIENCY_RATE, filedDefine = FieldDefine.TARGET)
    private Double teamEfficiencyRate;

}
