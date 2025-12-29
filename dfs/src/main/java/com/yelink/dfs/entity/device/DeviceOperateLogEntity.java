package com.yelink.dfs.entity.device;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 设备操作日志
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("dfs_device_operate_log")
public class DeviceOperateLogEntity extends Model<DeviceOperateLogEntity> {

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 设备id
     */
    @TableField(value = "device_id")
    private Integer deviceId;

    /**
     * 程序名称
     */
    @TableField(value = "app_name")
    private String appName;

    /**
     * 页面名称
     */
    @TableField(value = "page_name")
    private String pageName;

    /**
     * 操作对象
     */
    @TableField(value = "operate_target")
    private String operateTarget;

    /**
     * 操作内容
     */
    @TableField(value = "operate_content")
    private String operateContent;

    /**
     * 请求ip
     */
    @TableField(value = "ip")
    private String ip;

    /**
     * 请求url
     */
    @TableField(value = "url")
    private String url;
}
