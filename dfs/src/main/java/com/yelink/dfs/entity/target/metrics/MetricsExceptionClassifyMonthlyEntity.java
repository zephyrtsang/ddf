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
 * 异常管理: 每月
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_exception_classify_monthly")
public class MetricsExceptionClassifyMonthlyEntity extends Model<MetricsExceptionClassifyMonthlyEntity> {


    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 唯一标识: type + definition_code + record_time
     */
    @TableField(value = "uni_code")
    private String uniCode;

    /**
     * 告警/事件： alarm/event
     */
    @TableField(value = "type")
    private String type;

    /**
     * 分类编码
     */
    @TableField(value = "classify_code")
    private String classifyCode;

    /**
     * 分类名称
     */
    @TableField(value = "classify_name")
    private String classifyName;

    /**
     * 定义编码
     */
    @TableField(value = "definition_code")
    private String definitionCode;

    /**
     * 定义编码
     */
    @TableField(value = "definition_name")
    private String definitionName;

    /**
     * 异常发生次数 (当天存在的异常)
     */
    @TableField(value = "count", updateStrategy = FieldStrategy.ALWAYS)
    private Integer count;

    /**
     * 影响时长(unit: h)
     */
    @TableField(value = "influence_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double influenceHour;

    /**
     * 停机时长(unit: h)
     */
    @TableField(value = "stop_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double stopHour;

    /**
     * 记录时间
     */
    @TableField(value = "record_time")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordTime;

    /**
     * 最新统计时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

    public String getUniCode() {
        return this.type
                + Constant.UNDERLINE + this.definitionCode
                + Constant.UNDERLINE + DateUtil.dateStr(this.recordTime)
        ;
    }
}
