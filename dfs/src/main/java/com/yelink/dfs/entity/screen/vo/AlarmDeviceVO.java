package com.yelink.dfs.entity.screen.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AlarmDeviceVO {

    private Integer deviceId;

    private String deviceName;

    private Long durationMs;

    private Long durationMin;

    private Double rate;
}
