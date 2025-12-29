package com.yelink.dfs.entity.device.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 设备操作日志入参
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class DeviceOperateLogDTO {

    /**
     * 设备id
     */
    private Integer deviceId;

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
}
