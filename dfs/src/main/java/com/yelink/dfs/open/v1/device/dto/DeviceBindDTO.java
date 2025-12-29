package com.yelink.dfs.open.v1.device.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;


/**
 * @Description: 设备绑定采集器
 * @Author: zengzhengfu
 * @Date: 2022/12/2
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceBindDTO implements Serializable {

    /**
     * 设备id
     */
    @Schema(description = "设备id")
    private Integer deviceId;

    /**
     * 设备采集器，逗号隔开
     */
    @Schema(description = "设备采集器，逗号隔开")
    private String euis;
}

