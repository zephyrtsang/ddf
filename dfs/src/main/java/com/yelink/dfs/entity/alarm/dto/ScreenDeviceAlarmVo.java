package com.yelink.dfs.entity.alarm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuang
 * @Date 2021/11/15 14:14
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ScreenDeviceAlarmVo {
    /**
     * 设备名称
     */
    private String deviceName;
    /**
     * 设备状态
     */
    private String deviceStateName;
    /**
     * 告警对象
     */
    private List<AlarmVo> vos;

}
