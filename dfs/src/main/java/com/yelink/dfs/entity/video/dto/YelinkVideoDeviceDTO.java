package com.yelink.dfs.entity.video.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author sunwu
 * @Date 2022/12/13 16:11
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class YelinkVideoDeviceDTO {
    /**
     * Id
     */
    private String id;
    /**
     * 是否在线
     */
    private Boolean online;
    /**
     * 设备序列号
     */
    private String deviceCode;
    /**
     * 设备名称
     */
    private String deviceName;
    /**
     * 激活状态;1:已激活，0：未激活
     */
    private Boolean activatedState;
    /**
     * 端口
     */
    private String commandPort;
    /**
     * 软件版本
     */
    private String softVersion;
    /**
     * IPv4网关
     */
    private String ipv4;
    /**
     * http端口
     */
    private String httpPort;
    /**
     * DSP版本
     */
    private String dspVersion;
    /**
     * 启动时间
     */
    private String startTime;
    /**
     * IPv6地址
     */
    private String ipv6Address;
    /**
     * IPv6网关
     */
    private String ipv6Gateway;
    /**
     * IPv6子网前缀长度
     */
    private String ipv6Prefix;
    /**
     * 是否支持IPv6
     */
    private Integer supportIpv6;
    /**
     * 是否支持DHCP
     */
    private Integer supportDhcp;
    /**
     * IPv4 DHCP状态。1：开启。0：关闭
     */
    private Integer dhcpStatus;
    /**
     * 1：摄像头；2：NVR
     */
    private String type;
    /**
     * 边缘网关id
     */
    private String evomId;
    /**
     * 绑定的nvr编号
     */
    private String nvrCode;
    /**
     * 绑定的nvr通道
     */
    private Integer nvrChannel;
    /**
     * 绑定的appid
     */
    private String appid;
    /**
     * 是否支持云台 0-否，1-是
     */
    private String isSupportPtz;
}
