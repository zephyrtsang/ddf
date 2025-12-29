package com.yelink.dfs.entity.screen.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @description: 设备状态总览
 * @author: shuang
 * @time: 2022/6/24
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class DeviceDataStatisticsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     *总数
     */
    private Long count;

    /**
     * 运行中
     */
    private Long runningCount;

    /**
     * 待机/暂停
     */
    private Long suspendCount;

    /**
     * 停机
     */
    private Long stopCount;

    /**
     * 维修/数
     */
    private Long faultCount;

    /**
     * 合格率
     */
    private String  passRate;

    /**
     * 开机率
     */
    private String powerOnRate;

    /**
     * 故障率
     */
    private String failureRate;

}
