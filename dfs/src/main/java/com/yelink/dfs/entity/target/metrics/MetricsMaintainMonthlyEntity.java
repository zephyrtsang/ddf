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
 * 维修-每月统计
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_maintain_monthly")
public class MetricsMaintainMonthlyEntity extends Model<MetricsMaintainMonthlyEntity> {


    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 唯一标识 [work_center_id + record_time]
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
     * 车间名称列表[多个按逗号分隔]
     */
    @TableField(value = "grid_names")
    private String gridNames;

    /**
     * 不良待维修数 [报工不良+扫码不良]
     */
    @TableField(value = "unqualified_to_repaired_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedToRepairedQuantity;

    /**
     * 维修成功数 [没有维修结果的均算合格]
     */
    @TableField(value = "finish_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double finishQuantity;

    /**
     * 维修报废数
     */
    @TableField(value = "scrap_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double scrapQuantity;

    /**
     * 维修成功率
     */
    @TableField(value = "success_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double successRate;

    /**
     * 记录时间
     */
    @TableField(value = "record_time")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordTime;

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
