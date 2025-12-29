package com.yelink.dfs.entity.target.record;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zengzhengfu
 * 已废弃
 * @Date 2021-05-22 15:02
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_record_device_day_union")
@Deprecated
public class RecordDeviceDayUnionEntity extends Model<RecordDeviceDayUnionEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 记录id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 设备id
     */
    @NotNull(message = "必须选定设备")
    @TableField(value = "device_id")
    private Integer deviceId;

    /**
     * 单号/批次号
     */
    @NotBlank(message = "必须选定单号/批次号")
    @TableField(value = "order_number")
    private String orderNumber;

    /**
     * 单号/批次号
     */
    @TableField(exist = false)
    private String orderName;

    /**
     * 理论生产速度
     */
    @TableField(value = "theoretical_speed")
    private Double theoreticalSpeed;

    /**
     * 生产数量
     */
    @TableField(value = "amount")
    private Double amount;

    /**
     * 不合格量
     */
    @TableField(value = "unqualified")
    private Double unqualified;

    /**
     * 单位
     */
    @TableField(value = "unit")
    private String unit;

    /**
     * 开动时长（分钟）
     */
    @TableField(value = "run_time")
    private Double runTime;

    /**
     * 负荷时长（分钟）
     */
    @TableField(value = "load_time")
    private Double loadTime;

    /**
     * 合格率
     */
    @TableField(value = "yield")
    private Double yield;

    /**
     * 性能开动率
     */
    @TableField(value = "performance")
    private Double performance;

    /**
     * 时间开动率
     */
    @TableField(value = "time_efficiency")
    private Double timeEfficiency;

    /**
     * OEE
     */
    @TableField(value = "oee")
    private Double oee;

    /**
     * 日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @TableField(value = "record_date")
    private Date recordDate;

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

    /**
     * 当年第几周
     */
    @TableField(exist = false)
    private Integer weekOfYear;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
