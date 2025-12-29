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
 * 维修指标 - 产线维度
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_maintain_team_daily")
public class MetricsMaintainTeamDailyEntity extends Model<MetricsMaintainTeamDailyEntity> {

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
     * 班组id
     */
    @TableField(value = "team_id")
    private Integer teamId;

    /**
     * 班组名称
     */
    @TableField(value = "team_name")
    private String teamName;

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
     * 维修记录数
     */
    @TableField(value = "maintain_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double maintainQuantity;

    /**
     * 维修不良项数
     */
    @TableField(value = "defect_item_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double defectItemQuantity;

    /**
     * 维修合格数: *没有维修结果的均算合格
     */
    @TableField(value = "finish_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double finishQuantity;

    /**
     * 维修报废数
     */
    @TableField(value = "scrap_quantity", updateStrategy = FieldStrategy.ALWAYS)
    private Double scrapQuantity;

    /**
     * 维修成功率
     */
    @TableField(value = "success_rate", updateStrategy = FieldStrategy.ALWAYS)
    private Double successRate;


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
        return this.teamId + Constant.UNDERLINE + Constant.UNDERLINE + this.materialCode + Constant.UNDERLINE + DateUtil.dateStr(this.recordDate);
    }
}
