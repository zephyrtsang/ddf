package com.yelink.dfs.entity.target.metrics;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.Constant;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author shiqidi
 * 工单工序统计
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_work_order_procedure")
public class MetricsWorkOrderProcedureEntity extends Model<MetricsWorkOrderProcedureEntity> {


    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 唯一标识
     */
    @Schema(description = "唯一标识")
    @TableField(value = "uni_code")
    private String uniCode;

    /**
     * 工单号
     */
    @Schema(description = "工单号")
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    @TableField(value = "material_code")
    private String materialCode;

    @TableField(value = "material_name")
    private String materialName;

    /**
     * 工艺工序id
     */
    @TableField(value = "craft_procedure_id")
    private Integer craftProcedureId;

    /**
     * 工艺工序名称
     */
    @Schema(description = "工序名称")
    @TableField(value = "craft_procedure_name")
    private String craftProcedureName;


    /**
     * 过站数
     */
    @TableField(value = "crossing_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double crossingQuantity;

    /**
     * 不良数
     */
    @TableField(value = "unqualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedQuantity;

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
        return this.workOrderNumber + Constant.UNDERLINE + this.craftProcedureId;
    }
}
