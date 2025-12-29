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

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:11
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_work_center_device")
public class WorkCenterDeviceEntity extends Model<WorkCenterDeviceEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工作中心ID
     */
    @TableField(value = "work_center_id")
    private Integer workCenterId;

    /**
     * 设备ID
     */
    @TableField(value = "device_id")
    private Integer deviceId;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
