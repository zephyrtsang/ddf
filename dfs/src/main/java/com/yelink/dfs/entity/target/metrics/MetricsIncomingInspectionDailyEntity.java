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
 * 来料检验 每日统计
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_incoming_inspection_daily")
public class MetricsIncomingInspectionDailyEntity extends Model<MetricsIncomingInspectionDailyEntity> {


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
     * 物料编码
     */
    @TableField(value = "material_code")
    private String materialCode;
    @TableField(value = "material_name")
    private String materialName;

    /**
     * 供应商代号
     */
    @TableField(value = "supplier_code")
    private String supplierCode;
    @TableField(value = "supplier_name")
    private String supplierName;

    /**
     * 记录日期
     */
    @TableField(value = "record_date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;


    /**
     * 来料数量
     */
    @TableField(value = "coming_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double comingQuantity;


    /**
     * 抽样数量
     */
    @TableField(value = "sampling_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double samplingQuantity;


    /**
     * 不合格数
     */
    @TableField(value = "unqualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double unqualifiedQuantity;

    /**
     * 合格数量
     */
    @TableField(value = "qualified_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double qualifiedQuantity;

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

    public String getUniCode() {
        return this.materialCode + Constant.UNDERLINE + this.supplierCode + Constant.UNDERLINE + DateUtil.dateStr(this.recordDate);
    }
}
