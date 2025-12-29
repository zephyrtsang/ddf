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
 * 产成品 整体统计
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_end_material_daily")
public class MetricsEndMaterialDailyEntity extends Model<MetricsEndMaterialDailyEntity> {


    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;


    /**
     * 物料编码
     */
    @TableField(value = "material_code")
    private String materialCode;
    @TableField(value = "material_name")
    private String materialName;

    /**
     * 记录日期
     */
    @TableField(value = "record_date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;


    /**
     * 产出数量
     */
    @TableField(value = "produce_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double produceQuantity;

    /**
     * 不良数量
     */
    @TableField(value = "unqualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedQuantity;

    /**
     * 直通数量
     */
    @TableField(value = "direct_access_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double directAccessQuantity;

    /**
     * 当日工时
     */
    @TableField(value = "working_hours", updateStrategy = FieldStrategy.ALWAYS)
    private Double workingHours;

    /**
     * 单件工时: 涉及到所有工单的生产工时 / 生产数
     */
    @TableField(value = "per_working_hours", updateStrategy = FieldStrategy.ALWAYS)
    private Double perWorkingHours;

    /**
     * 合格率: 产出数/（产出数+不良数）*100%
     */
    @TableField(value = "qualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double qualifiedRate;

    /**
     * 直通率: 直通数 / （产出数+不良数）*100%
     */
    @TableField(value = "direct_access_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double directAccessRate;


    /**
     * 最新统计时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

}
