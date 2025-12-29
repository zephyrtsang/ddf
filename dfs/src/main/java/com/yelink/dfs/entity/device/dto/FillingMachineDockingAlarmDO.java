package com.yelink.dfs.entity.device.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuang
 * @description 用于灌装机Sqlserver设备对接的实体类
 * @Date 2021/7/14
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FillingMachineDockingAlarmDO {

    private String lastTime;
    private String alarmMsg;
    private String alarmTrigger;
    private String firstValue;
    private String alarmRelated;
    private String batchId;
    private String alarmLevelName;
    private String continuousTime;
    private String productName;
    private String firstTime;
    private String alarmLevelNum;
    private String alarmStatus;
    private String alarmComputer;
    private String endTime;
    private String alarmGroupName;
    private String currentValue;

}
