package com.yelink.dfs.entity.code.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Description 批次的查询条件
 * @Date 2022/4/1 10:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceInformationDTO {

    /**
     * 设备编号
     */
    private String deviceCode;
    /**
     * 设施名称
     */
    private String deviceName;
    /**
     * 设备参数名
     */
    private String targetName;
    /**
     * 设备参数英文名
     */
    private String targetEname;

    /**
     * 平均值
     */
    private Double averageValue;

    /**
     * 最大值
     */
    private Double maxValue;

    /**
     * 最小值
     */
    private Double minValue;

}
