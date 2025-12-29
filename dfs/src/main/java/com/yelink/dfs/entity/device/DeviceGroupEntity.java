package com.yelink.dfs.entity.device;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.oplog.annotation.OpLogField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author xiong
 * @Date 2021-07-08 15:54
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_device_group")
public class DeviceGroupEntity extends Model<DeviceGroupEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    @OpLogField(name = "id", isKey = true)
    private Integer id;

    /**
     * 设备组名称
     */
    @TableField(value = "group_name")
    @OpLogField(name = "设备组名称", isKey = true)
    private String groupName;

    /**
     * 设备ID
     */
    @TableField(exist = false)
    private String deviceId;

    /**
     * 设备组下的设备名称
     */
    @TableField(exist = false)
    private List<DeviceEntity> deviceName;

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
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 修改人
     */
    @TableField(value = "update_by")
    private String updateBy;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

    public class Insert {
    }

    public class Update {
    }
}
