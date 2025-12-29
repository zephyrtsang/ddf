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
 * 员工每日统计
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_staff_daily")
public class MetricsStaffDailyEntity extends Model<MetricsStaffDailyEntity> {


    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 人员名称
     */
    @TableField(value = "username")
    private String username;

    /**
     * 投入工时
     */
    @TableField(value = "input_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double inputWorkingHour;

    /**
     * 有效工时
     */
    @TableField(value = "valid_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double validWorkingHour;
    /**
     * 生产数
     */
    @TableField(value = "produce_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double produceQuantity;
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
