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
 * @author zhuangweiqin
 * @Date 2021-07-06 11:48
 * 每天一条
 * 状态改变、状态每持续5分钟、进入新的一天后更新
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_record_device_stop")
public class RecordDeviceStopEntity extends Model<RecordDeviceStopEntity> {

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
     * 设备类型
     */
    @TableField(value = "type_code")
    private Integer typeCode;

    /**
     * 停止时长（分钟）
     */
    @TableField(value = "stop")
    private Integer stop;

    /**
     * 持续停止时长（分钟）
     */
    @TableField(value = "stop_on_work")
    private Integer stopOnWork;

    /**
     * 批次号
     */
    @TableField(value = "batch")
    private String batch;

    /**
     * 最后一次更新时间
     */
    @TableField(value = "last_update_time")
    private Date lastUpdateTime;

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
