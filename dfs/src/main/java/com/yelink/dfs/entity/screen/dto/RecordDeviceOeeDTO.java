package com.yelink.dfs.entity.screen.dto;

import com.yelink.dfs.entity.target.metrics.MetricsDeviceOeeEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yejiarun
 * @Date 2021-06-03 20:08
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class RecordDeviceOeeDTO {
    /**
     * 设备id
     */
    private Integer deviceId;
    /**
     * 设备名称
     */
    private String deviceName;
    /**
     * 当天数据
     */
    private MetricsDeviceOeeEntity todayData;
    /**
     * 上一天数据
     */
    private MetricsDeviceOeeEntity lastDayData;
    /**
     * 上一天数据
     */
    private MetricsDeviceOeeEntity avgData;


}
