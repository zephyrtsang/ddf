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
 * 生产工单_生产基本单元每日进度
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_work_order_basic_unit_daily")
public class MetricsWorkOrderBasicUnitDailyEntity extends Model<MetricsWorkOrderBasicUnitDailyEntity> {

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField(value = "uni_code")
    private String uniCode;

    /**
     * 记录日期
     */
    @TableField(value = "record_time")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordTime;

    /**
     * 工单
     */
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 生产基本单元类型
     */
    @TableField(value = "production_basic_unit_type")
    private String productionBasicUnitType;

    /**
     * 生产基本单元id
     */
    @TableField(value = "production_basic_unit_id")
    private Integer productionBasicUnitId;

    /**
     * 生产基本单元名称
     */
    @TableField(value = "production_basic_unit_name")
    private String productionBasicUnitName;

    /**
     * 物料编码
     */
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 物料名称
     */
    @TableField(value = "material_name")
    private String materialName;

    /**
     * 计划数量
     */
    @TableField(value = "plan_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double planQuantity;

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
     * 人员投入工时：产线的
     */
    @TableField(value = "human_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double humanWorkingHour;

    /**
     * 资源投入工时
     */
    @TableField(value = "resource_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double resourceWorkingHour;
    
    /**
     * 实际投入工时
     */
    @TableField(value = "actual_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double actualWorkingHour;

    /**
     * 理论产出工时 = 工单产出数 / 标准产能 * 理论生产人数
     */
    @TableField(value = "theory_working_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double theoryWorkingHour;

    /**
     * 当日合格率 = 工单产出数 / (工单产出数 + 工单不良数) * 100%
     */
    @TableField(value = "qualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double qualifiedRate;

    /**
     * 生产效率 = 理论产出工时 / 实际投入工时 * 100%
     */
    @TableField(value = "product_efficiency_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double productEfficiencyRate;

    /**
     * 最新统计时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;




    // *******************  关联资源  *************** 未使用

    /**
     * 关联资源类型
     * <p>未使用</p>
     */
   /* @TableField(value = "relevance_unit_type")
    private String relevanceUnitType;

    *//**
     * 关联资源id
     * <p>未使用</p>
     *//*
    @TableField(value = "relevance_unit_id")
    private Integer relevanceUnitId;

    *//**
     * 关联资源名称
     * <p>未使用</p>
     *//*
    @TableField(value = "relevance_unit_name")
    private String relevanceUnitName;

    // *******************  流水码相关的  *************** 未使用

    *//**
     * 过站数
     * <p>未使用</p>
     *//*
    @TableField(value = "cross_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double crossQuantity;

    *//**
     * 直通数
     * <p>未使用</p>
     *//*
    @TableField(value = "direct_access_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double directAccessQuantity;

    *//**
     * 不良品记录数量: 流水码去重
     * <p>未使用</p>
     *//*
    @TableField(value = "unqualified_record_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedRecordQuantity;

    *//**
     * 不良项记录数量: 流水码不去重
     * <p>未使用</p>
     *//*
    @TableField(value = "unqualified_record_item_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedRecordItemQuantity;

    *//**
     * 维修数
     * <p>未使用</p>
     *//*
    @TableField(value = "repair_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double repairQuantity;

    *//**
     * 维报废修数
     * <p>未使用</p>
     *//*
    @TableField(value = "repair_scrap_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double repairScrapQuantity;*/


    public String getUniCode() {
        return this.workOrderNumber
                + Constant.UNDERLINE + productionBasicUnitType
                + Constant.UNDERLINE + productionBasicUnitId
                + Constant.UNDERLINE + DateUtil.dateStr(this.recordTime);
    }
}