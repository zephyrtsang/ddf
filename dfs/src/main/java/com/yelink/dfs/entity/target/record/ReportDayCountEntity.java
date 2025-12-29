package com.yelink.dfs.entity.target.record;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2021-03-26 18:33
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
// @LogTag
@TableName("dfs_report_day_count")
public class ReportDayCountEntity extends Model<ReportDayCountEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 产线id
     */
    @Schema(description = "产线id")
    @TableField(value = "line_id")
    private Integer lineId;

    /**
     * 产线名称
     */
    @Schema(description = "产线名称")
    @TableField(value = "line_name")
    private String lineName;

    /**
     * 工单号
     */
    @Schema(description = "工单号")
    @TableField(value = "work_order")
    private String workOrder;

    /**
     * 自动计数参考值数量(默认为0)
     */
    @Schema(description = "自动计数参考值数量")
    @TableField(value = "auto_count")
    private Double autoCount;

    /**
     * 实际数量(默认为0)
     */
    @Schema(description = "实际数量")
    @TableField(value = "finish_count")
    private Double finishCount;

    /**
     * 归属日期
     */
    @Schema(description = "归属日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @TableField(value = "report_date")
    private Date reportDate;

    /**
     * 报工id
     */
    @Schema(description = "报工id")
    @TableField(value = "report_line_id")
    private Integer reportLineId;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
