package com.yelink.dfs.entity.target.metrics;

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
 * 销售订单-汇总每日统计
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_sale_order_summary_daily")
public class MetricsSaleOrderSummaryDailyEntity extends Model<MetricsSaleOrderSummaryDailyEntity> {


    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;


    @TableField(value = "record_date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;


    /**
     * <p>新增物料行数</p>
     */
    @TableField(value = "material_row_add_count")
    private Integer materialRowAddCount;


    /**
     * <p>发货物料行数</p>
     */
    @TableField(value = "material_row_delivery_count")
    private Integer materialRowDeliveryCount;

    /**
     * <p>超期物料行数</p>
     */
    @TableField(value = "material_row_delay_count")
    private Integer materialRowDelayCount;


    /**
     * 最新统计时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;


}
