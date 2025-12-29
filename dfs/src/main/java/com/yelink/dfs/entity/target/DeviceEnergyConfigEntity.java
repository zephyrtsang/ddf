package com.yelink.dfs.entity.target;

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
 * @Date 2021-03-08 09:44
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_device_energy_config")
public class DeviceEnergyConfigEntity extends Model<DeviceEnergyConfigEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 设备模型id
     */
    @TableField(value = "model_id")
    private Integer modelId;

    /**
     * 类型 energy-耗电 gas-耗气
     */
    @TableField(value = "type")
    private String type;

    /**
     * 用于计算能耗的指标名
     */
    @TableField(value = "target_name")
    private String targetName;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
