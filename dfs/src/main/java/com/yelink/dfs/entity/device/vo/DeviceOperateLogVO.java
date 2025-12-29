package com.yelink.dfs.entity.device.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 设备操作日志出参
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class DeviceOperateLogVO {

    private Integer id;

    /**
     * 设备
     */
    private Integer deviceId;
    private String deviceCode;
    private String deviceName;

    /**
     * 程序名称
     */
    private String appName;

    /**
     * 页面名称
     */
    private String pageName;

    /**
     * 操作对象
     */
    private String operateTarget;

    /**
     * 操作内容
     */
    private String operateContent;

    /**
     * 请求ip
     */
    private String ip;

    /**
     * 请求url
     */
    private String url;

    /**
     * 创建人
     */
    private String createBy;
    private String createByName;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
}
