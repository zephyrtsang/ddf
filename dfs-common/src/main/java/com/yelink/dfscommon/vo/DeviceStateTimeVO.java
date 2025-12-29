package com.yelink.dfscommon.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhenghengqiu
 * @date 2022/7/13 16:42
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceStateTimeVO {

    /**
     * 停机时长，分钟
     */
    private Integer stopTime;
    /**
     * 运行时长，分钟
     */
    private Integer runTime;
    /**
     * 待机时长，分钟
     */
    private Integer pauseTime;
    /**
     * 维修时长，分钟
     */
    private Integer maintainTime;

    /**
     * 状态时长列表
     */
    private List<DeviceStateTimeDetailsVO> stateList;
    /**
     * 维修时长列表
     */
    private List<DeviceStateTimeDetailsVO> maintenanceStateList;

}
