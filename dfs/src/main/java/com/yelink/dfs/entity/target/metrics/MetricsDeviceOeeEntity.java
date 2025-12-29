package com.yelink.dfs.entity.target.metrics;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.utils.NullableDouble;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author yejiarun
 * @Date 2021-06-03 20:08
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_device_oee")
public class MetricsDeviceOeeEntity extends Model<MetricsDeviceOeeEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 记录id
     */
    @Schema(description = "记录id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 设备id
     */
    @Schema(description = "设备id")
    @TableField(value = "device_id")
    private Integer deviceId;
    /**
     * 设备名称
     */
    @Schema(description = "设备名称")
    @TableField(value = "device_name")
    private String deviceName;

    /**
     * 设备编号
     */
    @Schema(description = "设备编号")
    @TableField(value = "device_code")
    private String deviceCode;

    /**
     * 设备类型
     */
    @Schema(description = "设备类型")
    @TableField(value = "device_model_type")
    private String deviceModelType;

    @Schema(description = "状态")
    @TableField(value = "state")
    private Integer state;

    @Schema(description = "状态名称")
    @TableField(value = "state_name")
    private String stateName;

    /**
     * 关联产线名称
     */
    @Schema(description = "关联产线名称")
    @TableField(value = "relate_line_name")
    private String relateLineName;
    /**
     * 关联工位名称
     */
    @Schema(description = "关联工位名称")
    @TableField(value = "relate_fac_name")
    private String relateFacName;

    /**
     * 车间id[附属信息]
     */
    @TableField(value = "gid")
    private Integer gid;

    /**
     * 车间名称[附属信息]
     */
    @TableField(value = "gname")
    private String gname;

    /**
     * 工作中心id[附属信息]
     */
    @TableField(value = "work_center_id")
    private Integer workCenterId;

    /**
     * 工作中心名称[附属信息]
     */
    @TableField(value = "work_center_name")
    private String workCenterName;

    /**
     * 理论生产速度
     */
    @Schema(description = "理论生产速度")
    @TableField(value = "theoretical_speed")
    private Double theoreticalSpeed;

    /**
     * 生产数量
     */
    @Schema(description = "生产数量")
    @TableField(value = "amount")
    private Double amount;

    /**
     * 不合格量
     */
    @Schema(description = "不合格量")
    @TableField(value = "unqualified")
    private Double unqualified;

    /**
     * 开动时长（小时）
     */
    @Schema(description = "开动时长（小时）")
    @TableField(value = "run_time")
    private Double runTime;

    /**
     * 负荷时长（小时）
     */
    @Schema(description = "负荷时长（小时）")
    @TableField(value = "load_time")
    private Double loadTime;

    /**
     * 合格率
     */
    @Schema(description = "合格率")
    @TableField(value = "yield")
    private Double yield;

    /**
     * 性能开动率
     */
    @Schema(description = "性能开动率")
    @TableField(value = "performance")
    private Double performance;

    /**
     * 时间开动率
     */
    @Schema(description = "时间开动率")
    @TableField(value = "time_efficiency")
    private Double timeEfficiency;

    /**
     * OEE
     */
    @Schema(description = "OEE")
    @TableField(value = "oee")
    private Double oee;

    /**
     * 日期
     */
    @Schema(description = "日期")
    @TableField(value = "record_date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 设备计划数 = SUM[所有关联的工单](计划数)
     */
    @Schema(description = "计划数")
    @TableField(value = "plan_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double planQuantity;
    /**
     * 设备计划达成率 = SUM[所有关联的工单](计划数) / SUM[所有关联的工单](产出数)
     */
    @Schema(description = "计划达成率")
    @TableField(value = "plan_achievement_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double planAchievementRate;

    /**
     * 设备理论产出工时 = SUM[所有关联的工单](工单产出数 / 标准产能 * 理论生产人数)
     */
    @Schema(description = "理论产出工时")
    @TableField(value = "theory_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double theoryWorkingHour;

    /**
     * 当天的按工作日历算的
     */
    @Schema(description = "额定工作时长")
    @TableField(value = "rated_work_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double ratedWorkHour;

    @Schema(description = "投产工单数")
    @TableField(value = "input_work_order_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer inputWorkOrderCount;

    @Schema(description = "资源投入工时")
    @TableField(value = "resource_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double resourceWorkingHour;

    @Schema(description = "告警次数")
    @TableField(value = "alarm_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer alarmCount;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

    public Double getTotalAmount() {
        return NullableDouble.of(amount).add(unqualified).scale(2).cal(0);
    }

    public Double getYieldRate() {
        return NullableDouble.of(yield).mul(100).scale(2).cal(0);
    }

    public Double getPerformanceRate() {
        return NullableDouble.of(performance).mul(100).scale(2).cal(0);
    }

    public Double getTimeEfficiencyRate() {
        return NullableDouble.of(timeEfficiency).mul(100).scale(2).cal(0);
    }

    public Double getOeeRate() {
        return NullableDouble.of(oee).mul(100).scale(2).cal(0);
    }

}
