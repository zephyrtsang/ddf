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
 * 生产工单累计统计
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_work_order_total")
public class MetricsWorkOrderTotalEntity extends Model<MetricsWorkOrderTotalEntity> {


    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工单
     */
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 工单状态
     */
    @TableField(value = "state")
    private Integer state;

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
     * 检测数量
     */
    @TableField(value = "inspection_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double inspectionQuantity;

    /**
     * 不良数量
     */
    @TableField(value = "unqualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedQuantity;

    /**
     * 入库数量
     */
    @TableField(value = "inbound_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double inboundQuantity;

    /**
     * 实际产能 = 工单产出数 / 实际投入工时
     */
    @TableField(value = "actual_capacity", updateStrategy = FieldStrategy.ALWAYS)
    private Double actualCapacity;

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
     * 停线时长
     */
    @TableField(value = "stop_line_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double stopLineHour;

    /**
     * 达成率 = 工单产出数 / 工单计划数 * 100%
     */
    @TableField(value = "finish_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double finishRate;

    /**
     * 合格率 = 工单产出数 / (工单产出数 + 工单不良数) * 100%
     */
    @TableField(value = "qualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double qualifiedRate;

    /**
     * 生产效率 = 实际产出工时 / 理论投入工时 * 100%
     */
    @TableField(value = "product_efficiency_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double productEfficiencyRate;

    /**
     * 绩效 = 生产效率 - 1
     */
    @TableField(value = "achievements", updateStrategy = FieldStrategy.ALWAYS)
    private Double achievements;

    /**
     * 返修数： 单品去重计数
     */
    @TableField(value = "repair_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double repairQuantity;

    /**
     * 返修良品数（维修判定: 不报废的单品计数）
     */
    @TableField(value = "repair_qualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double repairQualifiedQuantity;

    /**
     * 返修率 = 返修数 / (工单产出数 + 返修数 - 返修良品数)
     */
    @TableField(value = "repair_quantity_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double repairQuantityRate;

    @TableField(value = "material_code")
    private String materialCode;

    @TableField(value = "material_name")
    private String materialName;

    @TableField(value = "production_basic_unit_id")
    private Integer productionBasicUnitId;

    @TableField(value = "production_basic_unit_name")
    private String productionBasicUnitName;

    @TableField(value = "production_basic_unit_type_id")
    private Integer productionBasicUnitTypeId;

    @TableField(value = "production_basic_unit_type_name")
    private String productionBasicUnitTypeName;

    @TableField(value = "work_center_id")
    private Integer workCenterId;

    @TableField(value = "work_center_name")
    private String workCenterName;


    /**
     * 最新统计时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

}
