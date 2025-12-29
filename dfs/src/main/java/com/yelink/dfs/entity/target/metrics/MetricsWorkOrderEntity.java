package com.yelink.dfs.entity.target.metrics;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.metrics.api.dto.common.BaseMaterialEntity;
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
@TableName("dfs_metrics_work_order")
public class MetricsWorkOrderEntity extends BaseMaterialEntity {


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

    @TableField(value = "material_code")
    private String materialCode;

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
     * 人员投入工时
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
     * 单件理论工时
     */
    @TableField(value = "single_theory_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double singleTheoryHour;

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
     * 生产效率 = 理论产出工时 / 实际投入工时 * 100%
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


    /**
     * 最新统计时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;


    /**
     * 不良品记录数量: 流水码去重
     */
    @TableField(value = "unqualified_record_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedRecordQuantity;

    /**
     * 不良项记录数量: 流水码不去重
     */
    @TableField(value = "unqualified_record_item_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedRecordItemQuantity;

    /**
     * 工单产能
     */
    @TableField(value = "capacity", updateStrategy = FieldStrategy.ALWAYS)
    private Double capacity;

    /**
     * 异常工时
     */
    @TableField(value = "exception_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double exceptionHour;

    /**
     * 直通数 = 流水码标记为产出的 - (维修记录在此批流水码中且去重)
     */
    @TableField(value = "direct_access_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double directAccessQuantity;

    // ---------------- v3.22
    /**
     * 覆盖父类
     */
    @TableField(exist = false)
    private String uniCode;

    @TableField(value = "sale_order_number")
    private String saleOrderNumber;

    @TableField(value = "product_order_number")
    private String productOrderNumber;

    @TableField(value = "business_unit_name")
    private String businessUnitName;

    @TableField(value = "business_unit_code")
    private String businessUnitCode;

    @TableField(value = "order_type")
    private String orderType;

    @TableField(value = "order_type_name")
    private String orderTypeName;
    /**
     * 工作中心类型
     */
    @TableField(value = "work_center_type")
    private String workCenterType;

    @TableField(value = "work_center_id")
    private Integer workCenterId;

    @TableField(value = "work_center_name")
    private String workCenterName;

    /**
     * 生产基本单元id
     */
    @TableField(value = "production_basic_unit_id")
    private String productionBasicUnitId;

    @TableField(value = "production_basic_unit_code")
    private String productionBasicUnitCode;

    /**
     * 生产基本单元名称
     */
    @TableField(value = "production_basic_unit_name")
    private String productionBasicUnitName;

    @TableField(value = "production_basic_unit_model_type")
    private String productionBasicUnitModelType;

    @TableField(value = "gid")
    private Integer gid;

    @TableField(value = "gname")
    private String gname;

    @TableField(value = "state")
    private Integer state;

    @TableField(value = "state_name")
    private String stateName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "start_date")
    private Date startDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "end_date")
    private Date endDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "actual_start_date")
    private Date actualStartDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "actual_end_date")
    private Date actualEndDate;
}
