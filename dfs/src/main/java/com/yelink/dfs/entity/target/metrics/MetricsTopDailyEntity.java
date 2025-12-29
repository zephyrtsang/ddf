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
 * Top每日排行
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_top_daily")
public class MetricsTopDailyEntity extends Model<MetricsTopDailyEntity> {


    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField(value = "record_date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    /**
     * 排行
     */
    @TableField(value = "`rank`")
    private Integer rank;

    /**
     * 唯一标识
     */
    @TableField(value = "uni_code")
    private String uniCode;

    /**
     * 最新统计时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

    /**
     * 不良项id
     */
    @TableField(value = "defect_id")
    private Integer defectId;

    /**
     * 不良项名称
     */
    @TableField(value = "defect_name")
    private String defectName;

    /**
     * 不良项计数
     */
    @TableField(value = "defect_count", updateStrategy = FieldStrategy.ALWAYS)
    private Long defectCount;

    /**
     * 维修项id
     */
    @TableField(value = "maintain_id")
    private Integer maintainId;

    /**
     * 维修项名称
     */
    @TableField(value = "maintain_name")
    private String maintainName;

    /**
     * 维修项计数
     */
    @TableField(value = "maintain_count", updateStrategy = FieldStrategy.ALWAYS)
    private Long maintainCount;

    /**
     * 不良上报工位类型id
     */
    @TableField(value = "defect_fac_model_id")
    private Integer defectFacModelId;
    /**
     * 不良上报工位类型名称
     */
    @TableField(value = "defect_fac_model_name")
    private String defectFacModelName;

    /**
     * 不良上报工位类型计数
     */
    @TableField(value = "defect_fac_model_count", updateStrategy = FieldStrategy.ALWAYS)
    private Long defectFacModelCount;

    /**
     * 不良上报工位类型id
     */
    @TableField(value = "maintain_fac_model_id")
    private Integer maintainFacModelId;

    /**
     * 维修上报工位类型名称
     */
    @TableField(value = "maintain_fac_model_name")
    private String maintainFacModelName;

    /**
     * 维修上报工位类型计数
     */
    @TableField(value = "maintain_fac_model_count", updateStrategy = FieldStrategy.ALWAYS)
    private Long maintainFacModelCount;

    public String getUniCode() {
        return DateUtil.dateStr(this.recordDate) + Constant.UNDERLINE + this.rank;
    }
}
