package com.yelink.dfs.entity.energy.manage;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author shiqidi
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class BaseDeviceConsumptionConstantEntity <T extends BaseDeviceConsumptionConstantEntity<T>> extends Model<T>{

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
     * 设备编号
     */
    @TableField(value = "device_code")
    private String deviceCode;

    /**
     * 设备名称
     */
    @TableField(value = "device_name")
    private String deviceName;

    /**
     * 传感器eui
     */
    @TableField(value = "eui")
    private String eui;

    /**
     * 能耗
     */
    @TableField(value = "consumption")
    private Double consumption;

    /**
     * 日期
     */
    @TableField(value = "record_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date recordDate;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
