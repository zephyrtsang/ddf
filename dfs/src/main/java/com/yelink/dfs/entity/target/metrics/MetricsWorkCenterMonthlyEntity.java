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
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 工作中心-每月统计
 * @author idea
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_work_center_monthly")
public class MetricsWorkCenterMonthlyEntity extends Model<MetricsWorkCenterMonthlyEntity> {


    /**
     * 记录id
     */
    @Schema(description = "记录id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 唯一标识 [device_id + record_time]
     */
    @TableField(value = "uni_code")
    private String uniCode;

    /**
     * 工作中心id
     */
    @TableField(value = "work_center_id")
    private Integer workCenterId;

    /**
     * 工作中心名称
     */
    @TableField(value = "work_center_name")
    private String workCenterName;

    /**
     * 记录时间 [按月份统计:yyyy-MM-01]
     */
    @Schema(description = "记录日期")
    @TableField(value = "record_time")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordTime;


    /**
     * 生产基本单元数量
     */
    @TableField(value = "basic_unit_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer basicUnitCount;

    /**
     * 完成工单数
     */
    @TableField(value = "finish_work_order_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer finishWorkOrderCount;

    /**
     * 完成工单物料款数 [工单物料去重计数]
     */
    @TableField(value = "finish_material_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer finishMaterialCount;

    /**
     * 完成工单产出数 [工单产出数求和]
     */
    @TableField(value = "finish_produce_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double finishProduceQuantity;

    /**
     * 完成工单不良数  [工单不良数求和]
     */
    @TableField(value = "finish_unqualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double finishUnqualifiedQuantity;

    /**
     * 完成工单直通数 [参与报工的流水码去重 - 此批流水码有维修记录的]
     */
    @TableField(value = "finish_direct_access_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double finishDirectAccessQuantity;

    /**
     * 完成工单异常次数 [报工小程序上报异常次数]
     */
    @TableField(value = "finish_exception_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer finishExceptionCount;

    /**
     * 完成工单异常时长 [报工小程序上报异常工时求和]
     */
    @TableField(value = "finish_exception_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double finishExceptionHour;

    /**
     * 最新统计时间
     */
    @Schema(description = "最新统计时间")
    @TableField(value = "time")
    private Date time;


    /**
     * 车间名称列表 [多个按逗号分隔]
     */
    @TableField(value = "gname_list")
    private String gnameList;


    public String getUniCode() {
        return this.workCenterId
                + Constant.UNDERLINE + DateUtil.dateStr(this.recordTime)
        ;
    }
}
