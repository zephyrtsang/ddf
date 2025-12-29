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
 * 每日质量：不良分布
 * <p>eg: 耳机出现了2项不良(可相同), 则记录一条 [单品不良项数 = 2,  对应不良项数的计数=1]的记录</p>
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_quality_defect_distribution_daily")
public class MetricsQualityDefectDistributionDailyEntity extends Model<MetricsQualityDefectDistributionDailyEntity> {


    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 单品不良项数: 1,2,3,...,N
     */
    @TableField(value = "unqualified_item_count", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedItemCount;

    /**
     * 对应不良项数的出现次数
     */
    @TableField(value = "unqualified_item_count_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedItemCountQuantity;

    /**
     * 记录日期
     */
    @TableField(value = "record_date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    /**
     * 最新统计时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

}
