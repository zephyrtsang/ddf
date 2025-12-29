package com.yelink.dfs.entity.target.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * @author xiong
 * @Date 2021/7/8 10:37
 */
@Data
@Builder
@AllArgsConstructor
public class DeviceStateToYangzjDTO {
    private String deviceName;
    private Double run;
    private Double standby;
}
