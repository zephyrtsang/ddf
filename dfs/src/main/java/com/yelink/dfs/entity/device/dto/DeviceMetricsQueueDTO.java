package com.yelink.dfs.entity.device.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.HashMap;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2024/1/30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceMetricsQueueDTO {

    //指标文档
    private DeviceMetricsDocument metricsDoc;
    //指标
    private HashMap<String, String> metrics;
    // 表名
    private String tableName;

}
