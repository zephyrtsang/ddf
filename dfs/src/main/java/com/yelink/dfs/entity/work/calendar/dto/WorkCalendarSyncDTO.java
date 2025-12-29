package com.yelink.dfs.entity.work.calendar.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuangweiqin
 * @Date 2021-09-24 10:49
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkCalendarSyncDTO {

    /**
     * 模型类型
     */
    private String modelType;

    /**
     * 实例编号
     */
    private String instanceCode;


    /**
     * 班次名称
     */
    private String name;

    /**
     * 班次时间
     */
    private String workCalendarTime;

    /**
     * 非工作时间
     */
    private String downTime;

}
