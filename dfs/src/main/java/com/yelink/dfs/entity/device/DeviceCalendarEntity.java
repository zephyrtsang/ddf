package com.yelink.dfs.entity.device;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.device.dto.DeviceDownVo;
import com.yelink.dfs.entity.device.dto.DurationVo;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2021-05-22 11:46
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
// @LogTag(bean = "deviceCalendarServiceImpl", method = "getDetail", param = "id")
@TableName("dfs_device_calendar")
public class DeviceCalendarEntity extends Model<DeviceCalendarEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 记录id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 设备id
     */
    @TableField(value = "device_id")
    private Integer deviceId;

    /**
     * 单号/批次号
     */
    @TableField(value = "order_number")
    @OpLogField(name = "单号/批次号")
    private String orderNumber;

    /**
     * 单号/批次号
     */
    @TableField(value = "order_name")
    @OpLogField(name = "单号/批次号")
    private String orderName;

    /**
     * 理论生产速度
     */
    @TableField(value = "theoretical_speed")
    @OpLogField(name = "理论生产速度")
    private Double theoreticalSpeed;

    /**
     * 班次
     */
    // @LogTag(name = "班次")
    @OpLogField(name = "班次")
    @TableField(value = "shift")
    private String shift;

    /**
     * 上班时间
     */
    // @LogTag(name = "上班时间")
    @OpLogField(name = "上班时间")
    @TableField(value = "work_time")
    private String workTime;

    /**
     * 休息时间
     */
    // @LogTag(name = "休息时间")
    @OpLogField(name = "休息时间")
    @TableField(value = "rest_time")
    private String restTime;

    /**
     * 停机时间
     */
    // @LogTag(name = "停机时间")
    @OpLogField(name = "停机时间")
    @TableField(value = "down_time")
    private String downTime;

    /**
     * 上班时间
     */
    @TableField(exist = false)
    private List<DurationVo> workTimeList;

    /**
     * 休息时间
     */
    @TableField(exist = false)
    private List<DurationVo> restTimeList;

    /**
     * 停机时间
     */
    @TableField(exist = false)
    private List<DeviceDownVo> downTimeList;

    /**
     * 日历日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @TableField(value = "calendar_date")
    @OpLogField(name = "日历日期")
    private Date calendarDate;

    /**
     * 星期
     */
    @TableField(value = "week")
    @OpLogField(name = "星期")
    private String week;

    /**
     * 上班时长
     */
    @TableField(value = "work_duration")
    @OpLogField(name = "上班时长")
    private Double workDuration;

    /**
     * 休息时长
     */
    @TableField(value = "rest_duration")
    @OpLogField(name = "休息时长")
    private Double restDuration;

    /**
     * 停机时长
     */
    @TableField(value = "down_duration")
    @OpLogField(name = "停机时长")
    private Double downDuration;

    /**
     * 修改人
     */
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
