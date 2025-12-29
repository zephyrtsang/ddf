package com.yelink.dfs.entity.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.NullableDouble;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_work_order_basic_unit_input_record")
public class WorkOrderBasicUnitInputRecordEntity {

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工单号
     */
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 工作中心id
     */
    @TableField(value = "work_center_id")
    private Integer workCenterId;

    /**
     * 工作中心类型
     */
    @TableField(value = "work_center_type")
    private String workCenterType;

    /**
     * 生产基本单元id
     */
    @TableField(value = "production_basic_unit_id")
    private Integer productionBasicUnitId;

    /**
     * 生产基本单元名称
     */
    @TableField(value = "production_basic_unit_name")
    private String productionBasicUnitName;

    /**
     * 开始时间
     */
    @TableField(value = "start_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    /**
     * 结束时间
     */
    @TableField(value = "end_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    /**
     * 操作人
     */
    @TableField(value = "username")
    private String username;

    @TableField(exist = false)
    private String userNickName;

    public Date buildEndTime() {
        return endTime == null? new Date() : endTime;
    }
    /**
     * 获取时长
     * @return 时长（unit:h）
     */
    public double getDurationH() {
        if(startTime == null) {
            return 0d;
        }
        Date calStartTime = startTime;
        Date calEndTime = buildEndTime();
        if(calStartTime.after(calEndTime)) {
            return 0d;
        }
        return NullableDouble.of(calEndTime.getTime() - calStartTime.getTime()).div(1000 * 60 * 60).scale(2).cal(0);
    }
    /**
     * 获取时长
     * @param lower 下限
     * @param upper 上限
     * @return 时长（unit:h）
     */
    public double getDurationH(Date lower, Date upper) {
        if(startTime == null) {
            return 0d;
        }
        Date calStartTime = DateUtil.max(startTime, lower);
        Date calEndTime = DateUtil.min(buildEndTime(), upper);
        if(calStartTime.after(calEndTime)) {
            return 0d;
        }
        return NullableDouble.of(calEndTime.getTime() - calStartTime.getTime()).div(1000 * 60 * 60).scale(2).cal(0);
    }
    public String buildBasicCode() {
        return workOrderNumber
                + Constant.UNDERLINE + workCenterType
                + Constant.UNDERLINE + productionBasicUnitId
                ;
    }

}