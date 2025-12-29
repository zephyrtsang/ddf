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
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_record_device_stop_count")
public class RecordDeviceStopCountEntity extends Model<RecordDeviceStopCountEntity> {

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
     * 工位停止时长（分钟）
     */
    @TableField(value = "count")
    private Integer count;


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
