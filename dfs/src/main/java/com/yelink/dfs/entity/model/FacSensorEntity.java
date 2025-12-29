package com.yelink.dfs.entity.model;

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
 * @author zengzhengfu
 * @Date 2020-12-18 10:41
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_fac_sensor")
public class FacSensorEntity extends Model<FacSensorEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 设备eui
     */
    @TableField(value = "eui")
    private String eui;

    /**
     * 设施id（工位id）
     */
    @TableField(value = "fid")
    private Integer fid;

    /**
     * 传感器类型
     */
    @TableField(value = "sensor_type")
    private Integer sensorType;

    /**
     * 工位上的位置 0-入 1-出 2-中间
     */
//    @TableField(value = "position")
//    private Integer position;

    /**
     * 创建时间
     */
    @TableField(value = "create_date")
    private Date createDate;

    /**
     * 用于计数的key
     */
    @TableField(exist = false)
    private String countTarget;

    /**
     * 设备id
     */
    @TableField(exist = false)
    private Integer deviceId;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
