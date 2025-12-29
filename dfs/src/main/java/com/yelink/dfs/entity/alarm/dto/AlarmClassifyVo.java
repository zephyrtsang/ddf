package com.yelink.dfs.entity.alarm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Date 2021/11/5 12:27
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AlarmClassifyVo {
    /**
     * 告警分类名称
     */
    private Integer alarmClassifyId;
    private Integer classifyId;
    private String alarmClassifyName;
    private String classifyName;
    private String alarmClassifyCode;
    private String classifyCode;
}
