package com.yelink.dfs.entity.screen;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfs.entity.device.DeviceEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;


/**
 * @author yijunxiong
 * @Date 2021-09-25 14:17
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_screen_device_tag")
public class ScreenDeviceTagEntity extends Model<ScreenDeviceTagEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * tag名称
     */
    @TableField(value = "tag_name")
    private String tagName;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 数据状态（0则失效）
     */
    @TableField(value = "state")
    private Integer state;

    /**
     * 大屏Id
     */
    @TableField(value = "screen_id")
    private Integer screenId;
    /**
     * 设备集合
     */
    @TableField(exist = false)
    private List<DeviceEntity> deviceEntities;

    /**
     * 设备ID集合
     * @return
     */
    @TableField(exist = false)
    private List<Integer> deviceIds;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
