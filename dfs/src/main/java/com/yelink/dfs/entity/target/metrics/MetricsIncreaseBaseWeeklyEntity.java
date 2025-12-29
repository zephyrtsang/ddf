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
 * 增长基础数据-每周统计
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_increase_base_weekly")
public class MetricsIncreaseBaseWeeklyEntity extends Model<MetricsIncreaseBaseWeeklyEntity> {


    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 唯一标识: category+record_time
     */
    @TableField(value = "uni_code")
    private String uniCode;

    /**
     * 类型：material, bom, craft, procedure
     */
    @TableField(value = "category")
    private String category;

    /**
     * 所属周的日期（按周日为第一天算）
     */
    @TableField(value = "record_time")
    private Date recordTime;
    /**
     * 生产数
     */
    @TableField(value = "week_of_year")
    private Integer weekOfYear;
    /**
     * 生效增量
     */
    @TableField(value = "release_increase_count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer releaseIncreaseCount;

    /**
     * 最新统计时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

    public String getUniCode() {
        return this.category + Constant.UNDERLINE + DateUtil.dateStr(this.recordTime);
    }
}
