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
 * 员工工单-每日统计
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_staff_work_order_daily")
public class MetricsStaffWorkOrderDailyEntity extends Model<MetricsStaffWorkOrderDailyEntity> {

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField(value = "uni_code")
    private String uniCode;
    /**
     * 记录日期
     */
    @TableField(value = "record_time")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordTime;
    /**
     * 工单
     */
    @TableField(value = "work_order_number")
    private String workOrderNumber;
    @TableField(value = "username")
    private String username;
    @TableField(value = "nickname")
    private String nickname;

    /**
     * 物料编码: 工单冗余
     */
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 物料名称: 工单冗余
     */
    @TableField(value = "material_name")
    private String materialName;

    /**
     * 工作中心id: 工单冗余
     */
    @TableField(value = "work_center_id")
    private Integer workCenterId;

    /**
     * 工作中心名称: 工单冗余
     */
    @TableField(value = "work_center_name")
    private String workCenterName;

    /**
     * 车间id: 工单冗余
     */
    @TableField(value = "gid")
    private Integer gid;

    /**
     * 车间名称: 工单冗余
     */
    @TableField(value = "gname")
    private String gname;
    /**
     * 报工工时
     */
    @TableField(value = "report_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double reportHour;

    /**
     * 打卡工时
     */
    @TableField(value = "attendance_hour", updateStrategy = FieldStrategy.ALWAYS)
    private Double attendanceHour;

    /**
     * 不良数量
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
        return this.username
                + Constant.UNDERLINE + this.workOrderNumber
                + Constant.UNDERLINE + DateUtil.dateStr(this.recordTime);
    }
}