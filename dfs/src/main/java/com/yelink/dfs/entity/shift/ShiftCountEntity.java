package com.yelink.dfs.entity.shift;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zhuangweiqin
 * @Date 2021-08-26 21:44
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_shift_count")
public class ShiftCountEntity extends Model<ShiftCountEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 设备id
     */
    @TableField(value = "device_id")
    private Integer deviceId;

    /**
     * 产线id
     */
    @TableField(value = "line_id")
    private Integer lineId;

    /**
     * 班组id
     */
    @TableField(value = "team_id")
    private Integer teamId;

    /**
     * 工单号
     */
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 班次id
     */
    @TableField(value = "shift_id")
    private Integer shiftId;

    /**
     * 班次开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "shift_start_time")
    private Date shiftStartTime;

    /**
     * 班次结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "shift_end_time")
    private Date shiftEndTime;

    /**
     * 完成数量
     */
    @TableField(value = "finish_count")
    private Double finishCount;

    /**
     * 投入数
     */
    @TableField(value = "input")
    private Double input;

    /**
     * 不合格数量
     */
    @TableField(value = "unqualified")
    private Double unqualified;

    /**
     * 日期
     */
    @TableField(value = "record_date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
