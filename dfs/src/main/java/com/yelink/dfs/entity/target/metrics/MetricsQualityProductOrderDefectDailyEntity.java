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
 * 每日质量：生产订单不良
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_quality_product_order_defect_daily")
public class MetricsQualityProductOrderDefectDailyEntity extends Model<MetricsQualityProductOrderDefectDailyEntity> {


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
     * 生产订单号
     */
    @TableField(value = "product_order_number")
    private String productOrderNumber;

    /**
     * 不良类型编号
     */
    @TableField(value = "defect_type_code")
    private String defectTypeCode;
    @TableField(value = "defect_type_name")
    private String defectTypeName;


    /**
     * 物料编码
     */
    @TableField(value = "material_code")
    private String materialCode;
    @TableField(value = "material_name")
    private String materialName;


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
     * 记录日期
     */
    @TableField(value = "record_date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    /**
     * 最新统计时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

    public String getUniCode() {
        return this.getProductOrderNumber()+ Constant.UNDERLINE + this.getMaterialCode() + Constant.UNDERLINE + this.getDefectTypeCode() + Constant.UNDERLINE + DateUtil.dateStr(this.getRecordDate());
    }

}
