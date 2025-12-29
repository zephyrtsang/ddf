package com.yelink.dfs.entity.device.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 采集设备列表查询入参
 *
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SensorSelectDTO {

    /**
     * 分页参数
     */
    private Integer pageSize;
    private Integer currentPage;

    /**
     * 采集设备编码
     */
    private String eui;

    /**
     * 采集设备名称
     */
    private String name;

    /**
     * 采集设备类型
     */
    private String sensorType;


}
