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
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author shiqidi
 * 工单-每月汇总
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_work_order_summary_monthly")
public class MetricsWorkOrderSummaryMonthlyEntity extends Model<MetricsWorkOrderSummaryMonthlyEntity> {


    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 唯一标识: work_center_id + record_time
     */
    @TableField(value = "uni_code")
    private String uniCode;
    /**
     * 记录时间
     */
    @TableField(value = "record_time")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordTime;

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
     * 完成工单数量
     */
    @TableField(value = "finish_order_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer finishOrderCount;

    /**
     * 及时完成工单数 [计划完成时间<=实际完成时间]
     */
    @TableField(value = "no_delay_finish_order_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer noDelayFinishOrderCount;

    /**
     * 延期完成工单数 [计划完成时间>实际完成时间]
     */
    @TableField(value = "delay_finish_order_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer delayFinishOrderCount;

    /**
     * 生产物料款数 [完成的工单中，物料编码去重计数]
     */
    @TableField(value = "material_item_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer materialItemCount;

    /**
     * 当月产出数量  [依赖工单每日统计指标]
     */
    @TableField(value = "produce_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double produceQuantity;

    /**
     * 当月不良数量  [依赖工单每日统计指标]
     */
    @TableField(value = "unqualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedQuantity;


    /**
     * 当月直通数量  [依赖工单每日统计指标]
     */
    @TableField(value = "direct_access_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double directAccessQuantity;

    /**
     * 最新统计时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

    public String getUniCode() {
        return this.workCenterId
                + Constant.UNDERLINE + DateUtil.dateStr(this.recordTime)
        ;
    }
}
