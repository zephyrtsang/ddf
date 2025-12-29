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
 * 生产指标 物料追踪
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_material_trace_daily")
public class MetricsMaterialTraceDailyEntity extends Model<MetricsMaterialTraceDailyEntity> {


    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 产线id
     */
    @TableField(value = "line_id")
    private Integer lineId;
    @TableField(value = "line_name")
    private String lineName;

    /**
     * 物料编码
     */
    @TableField(value = "material_code")
    private String materialCode;
    @TableField(value = "material_name")
    private String materialName;

    /**
     * 产成物料编码
     */
    @TableField(value = "produce_material_code")
    private String produceMaterialCode;
    @TableField(value = "produce_material_name")
    private String produceMaterialName;

    /**
     * 记录日期
     */
    @TableField(value = "record_date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    @TableField(value = "uni_code")
    private String uniCode;

    /**
     * 投入数量
     */
    @TableField(value = "input_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double inputQuantity;

    /**
     * 理论数量： 产成品bom推出来的
     */
    @TableField(value = "theory_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double theoryQuantity;

    /**
     * 损耗数量
     */
    @TableField(value = "loss_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double lossQuantity;

    /**
     * 产成数量
     */
    @TableField(value = "produce_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double produceQuantity;


    /**
     * 最新统计时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

    public String getUniCode() {
        return this.lineId
                + Constant.UNDERLINE + materialCode
                + Constant.UNDERLINE + produceMaterialCode
                + Constant.UNDERLINE + DateUtil.dateStr(this.recordDate);
    }
}
