package com.yelink.dfs.entity.target.record;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.service.common.OrderChangeLog;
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
import java.util.List;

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
@TableName("dfs_report_count")
public class ReportCountEntity extends Model<ReportCountEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * investment-投入
     * hangup-挂起
     * report-报工
     * finish-完工
     */
    @Schema(description = "类型")
    @TableField(value = "type")
    private String type;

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
     * 完成数量
     */
    @Schema(description = "完成数量")
    // @LogTag(name = "完成数量")
    @OpLogField(name = "完成数量")
    @TableField(value = "finish_count")
    @OrderChangeLog(title = "产线报工")
    private Double finishCount;

    /**
     * 不合格数量
     */
    @Schema(description = "不合格数量")
    // @LogTag(name = "不良数量")
    @OpLogField(name = "不良数量")
    @TableField(value = "unqualified")
    private Double unqualified;

    /**
     * 账号
     */
    @Schema(description = "账号")
    @TableField(value = "user_name")
    private String userName;

    /**
     * 上报人姓名
     */
    @Schema(description = "上报人姓名")
    @TableField(value = "user_nickname")
    private String userNickname;

    /**
     * 报工时间
     */
    @Schema(description = "报工时间")
    // @LogTag(name = "报工时间")
    @OpLogField(name = "报工时间")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @TableField(value = "report_date")
    private Date reportDate;

    /**
     * 记录显示采集器采集数量的时间点
     */
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
//    @TableField(value = "auto_count_record_time")
//    private Date autoCountRecordTime;

    /**
     * 采集器采集数量(上个采集时间点到当前时间)
     */
//    @TableField(value = "auto_count")
//    private Integer autoCount;

    /**
     * 批次
     */
    @Schema(description = "批次")
    // @LogTag(name = "批次")
    @OpLogField(name = "批次")
    @TableField(value = "batch")
    private String batch;

    /**
     * 批次备注
     */
    @Schema(description = "批次备注")
    // @LogTag(name = "批次备注")
    @OpLogField(name = "批次备注")
    @TableField(value = "batch_remark")
    private String batchRemark;

    /**
     * 班次id
     */
    @Schema(description = "班次id")
    @TableField(value = "shift_id")
    private Integer shiftId;

    /**
     * 班次
     */
    @Schema(description = "班次")
    // @LogTag(name = "班次")
    @OpLogField(name = "班次")
    @TableField(value = "shift_type")
    private String shiftType;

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
    /**
     * 有效工时
     */
    @Schema(description = "有效工时")
    // @LogTag(name = "有效工时")
    @OpLogField(name = "有效工时")
    @TableField(value = "effective_hours")
    private Double effectiveHours;

    /**
     * 计数类型 0-普通次数 1-小计 2-汇总
     */
    @Schema(description = "计数类型 0-普通次数 1-小计 2-汇总")
    @TableField(exist = false)
    private Integer countType = 0;

    /**
     * 设备编号
     */
    @Schema(description = "设备编号")
    @TableField(exist = false)
    private String deviceCode;

    /**
     * 载具号
     */
    @Schema(description = "载具号")
    @TableField(exist = false)
    private String vehicleCode;

    /**
     * 操作员
     */
    @Schema(description = "操作员")
    @TableField(exist = false)
    private String operator;

    /**
     * 操作员姓名
     */
    @TableField(exist = false)
    private String operatorName;

    /**
     * 图片地址
     */
    @Schema(description = "图片地址")
    @TableField(exist = false)
    private String[] picUrls;

    /**
     * 不良描述
     */
    @Schema(description = "不良描述")
    @TableField(exist = false)
    private String defectDesc;

    /**
     * 本次报工计数器每日累加值
     */
    @Schema(description = "本次报工计数器每日累加值")
    @TableField(exist = false)
    private List<ReportDayCountEntity> reportDayCountList;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
