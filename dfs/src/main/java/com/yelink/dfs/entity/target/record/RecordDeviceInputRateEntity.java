package com.yelink.dfs.entity.target.record;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;


/**
 * @Description: 设备投入使用率
 * @Author: zengzhengfu
 * @Date: 2021/12/28
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_record_device_input_rate")
public class RecordDeviceInputRateEntity extends Model<RecordDeviceInputRateEntity> {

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

    /**
     * 设备投入率
     */
    @TableField(value = "input_rate")
    private Double inputRate;

    /**
     * 批次号
     */
    @TableField(value = "batch")
    private String batch;

    /**
     * 记录时间
     */
    @TableField(value = "time")
    private Date time;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
