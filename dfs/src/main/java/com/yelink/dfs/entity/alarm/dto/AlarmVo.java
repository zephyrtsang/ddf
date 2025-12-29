package com.yelink.dfs.entity.alarm.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author yangyang
 * @Date 2021/11/2 14:14
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AlarmVo {
    /**
     * 产线名称
     */
    private String lineName;
    /**
     * 车间名称
     */
    private String gridName;
    /**
     * 处理人
     */
    private String dealNickName;
    /**
     * 告警名称
     */
    private String alarmName;
    /**
     * 告警时长
     */
    private String duration;
    /**
     * 告警上报时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date reportTime;
    /**
     * 告警等级
     */
    private Integer alarmLevel;
    /**
     * 告警等级名称
     */
    private String alarmLevelName;
    /**
     * 告警次数
     */
    private Integer alarmTimes;
    /**
     * 告警时长
     */
    private Double minutes;


}