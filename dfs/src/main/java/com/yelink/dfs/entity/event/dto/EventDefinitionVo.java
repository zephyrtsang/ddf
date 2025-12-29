package com.yelink.dfs.entity.event.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 事件定义
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class EventDefinitionVo {

    private String eventDefinitionCode;
    /**
     * 事件定义编号
     */
    private String code;
    /**
     * 事件定义名称
     */
    private String name;

    private String remark;
}
