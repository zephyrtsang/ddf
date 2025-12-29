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
 * '销售订单物料 每日统计
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_sale_order_material_daily")
public class MetricsSaleOrderMaterialDailyEntity extends Model<MetricsSaleOrderMaterialDailyEntity> {
    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 销售订单物料行
     */
    @TableField(value = "sale_order_material_id")
    private Integer saleOrderMaterialId;

    /**
     * 订单id
     */
    @TableField(value = "sale_order_id")
    private Integer saleOrderId;

    /**
     * 订单号
     */
    @TableField(value = "sale_order_number")
    private String saleOrderNumber;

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

    @TableField(value = "record_date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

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
     * 合格率
     */
    @TableField(value = "qualified_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double qualifiedRate;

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
     * 月产出数量
     */
    @TableField(exist = false)
    private Double monthQuantity;

}
