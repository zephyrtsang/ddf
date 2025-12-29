package com.yelink.dfs.entity.alarm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuang
 * @Date 2021/11/12 14:14
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ScreenAlarmVo {
    /**
     * 车间名称
     */
    private String gridName;
    /**
     * 告警对象
     */
    private List<AlarmVo> vos;

}