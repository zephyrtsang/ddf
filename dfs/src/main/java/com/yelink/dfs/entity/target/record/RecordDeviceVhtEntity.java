package com.yelink.dfs.entity.target.record;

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
 * @author zengzhengfu
 * @Date 2021-04-30 09:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_record_device_vht")
public class RecordDeviceVhtEntity extends Model<RecordDeviceVhtEntity> {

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
     * A相电压谐波畸变值
     */
    @TableField(value = "vhat")
    private String vhat;

    /**
     * B相电压谐波畸变值
     */
    @TableField(value = "vhbt")
    private String vhbt;

    /**
     * C相电压谐波畸变值
     */
    @TableField(value = "vhct")
    private String vhct;

    /**
     * 时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
