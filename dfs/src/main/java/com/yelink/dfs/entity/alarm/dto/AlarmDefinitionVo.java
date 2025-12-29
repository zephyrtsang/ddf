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
public class AlarmDefinitionVo {
    /**
     * 告警定义编号
     */
    private String alarmDefinitionCode;
    /**
     * 告警定义编号
     */
    private String code;
    /**
     * 告警定义名称
     */
    private String name;

    /**
     * 默认处理人
     */
    private String defaultDealName;

    /**
     * 改善措施：默认模板
     */
    private String improvementMeasure;
}
