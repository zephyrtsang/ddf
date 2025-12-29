package com.yelink.dfs.entity.target.metrics;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.Constant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author shiqidi
 * 生产订单：工序进度
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_product_order_procedure")
public class MetricsProductOrderProcedureEntity extends Model<MetricsProductOrderProcedureEntity> {


    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 唯一标识
     */
    @TableField(value = "uni_code")
    private String uniCode;

    /**
     * 生产订单id
     */
    @TableField(value = "product_order_id")
    private Integer productOrderId;

    /**
     * 生产订单号
     */
    @TableField(value = "product_order_number")
    private String productOrderNumber;

    /**
     * 销售订单号
     */
    @TableField(value = "sale_order_number")
    private String saleOrderNumber;

    /**
     * 工单号
     */
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 产线id
     */
    @TableField(value = "line_id")
    private Integer lineId;

    /**
     * 产线名称
     */
    @TableField(value = "line_name")
    private String lineName;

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
     * 工序id
     */
    @TableField(value = "procedure_id")
    private Integer procedureId;

    /**
     * 工序名称
     */
    @TableField(value = "procedure_name")
    private String procedureName;

    /**
     * 工艺工序id
     */
    @TableField(value = "craft_procedure_id")
    private Integer craftProcedureId;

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
     * 直通数量
     */
    @TableField(value = "direct_access_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double directAccessQuantity;

    /**
     * 过站数
     */
    @TableField(value = "crossing_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double crossingQuantity;

    /**
     * 过站完成数
     */
    @TableField(value = "crossing_finish_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double crossingFinishQuantity;

    /**
     * 工序间损耗率： $过站完成数 / 所有上一道工序过站完成
     */
    @TableField(value = "procedure_attrition_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double attritionRate;


    /**
     * 最新统计时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;


    public String getUniCode() {
        return this.productOrderNumber
                + Constant.UNDERLINE + this.workOrderNumber
                + Constant.UNDERLINE + this.craftProcedureId
        ;
    }
}
