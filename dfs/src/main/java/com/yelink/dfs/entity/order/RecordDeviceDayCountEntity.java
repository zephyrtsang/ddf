package com.yelink.dfs.entity.order;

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

import java.util.Date;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/11/23
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_record_device_day_count")
public class RecordDeviceDayCountEntity extends Model<RecordDeviceDayCountEntity> {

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
     * 完成数量
     */
    @TableField(value = "day_count")
    private Double dayCount;

    /**
     * 不合格数量
     */
    @TableField(value = "unqualified")
    private Double unqualified;

    /**
     * 投入数
     */
    @TableField(value = "input")
    private Double input;

    /**
     * 时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date time;

    /**
     * batch
     */
    @TableField(value = "batch")
    private String batch;
    
    /**
     * 日期
     */
    @TableField(exist = false)
    private String date;

    /**
     * 设备编号
     */
    @TableField(exist = false)
    private String deviceCode;
    
    /**
     * 设备名称
     */
    @TableField(exist = false)
    private String deviceName;
    
    /**
     * 单位
     */
    @TableField(exist = false)
    private String unit;
    
    /**
     * 设备名称
     */
    @TableField(exist = false)
    private String lineName;
    
    /**
     * 单位
     */
    @TableField(exist = false)
    private String gridName;



}
