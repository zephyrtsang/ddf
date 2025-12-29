package com.yelink.dfs.entity.target.metrics;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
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
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_product_order_summary_monthly")
public class MetricsProductOrderSummaryMonthlyEntity extends Model<MetricsProductOrderSummaryMonthlyEntity> {


    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 记录月份： yyyy-MM
     */
    @TableField(value = "record_month")
    @JsonFormat(pattern = "yyyy-MM", timezone = "GMT+8")
    private Date recordMonth;

    /**
     * 本月新增订单数
     */
    @TableField(value = "new_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer newCount;

    /**
     * 本月已完成订单数
     */
    @TableField(value = "finish_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer finishCount;

    /**
     * 本月延期完成订单数
     */
    @TableField(value = "finish_delay_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer finishDelayCount;

    /**
     * 本月延期未完成订单数
     */
    @TableField(value = "no_finish_delay_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer noFinishDelayCount;

    /**
     * 最新统计时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

}
