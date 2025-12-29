package com.yelink.dfs.entity.target.metrics;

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
 * @Description: 设备状态按天聚合
 * @Author: zengzhengfu
 * @Date: 2022/8/22
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_metrics_device_state_daily")
public class MetricsDeviceStateDailyEntity extends Model<MetricsDeviceStateDailyEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 设备id
     */
    @TableField(value = "device_id")
    private Integer deviceId;
    @TableField(value = "device_name")
    private String deviceName;

    /**
     * 工位运行时长（分钟）
     */
    @TableField(value = "running")
    private Integer running;

    /**
     * 产线暂停时长（分钟）
     */
    @TableField(value = "pause")
    private Integer pause;

    /**
     * 产线停止时长（分钟）
     */
    @TableField(value = "stop")
    private Integer stop;

    /**
     * 故障次数
     */
    @TableField(value = "fault_quantity")
    private Integer faultQuantity;

    /**
     * 记录日期
     */
    @TableField(value = "record_date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    /**
     * 最后更新时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date time;



    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
