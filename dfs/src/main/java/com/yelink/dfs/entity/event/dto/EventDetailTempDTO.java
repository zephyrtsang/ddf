package com.yelink.dfs.entity.event.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author xiong
 * @Date 2021/11/3 10:20
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class EventDetailTempDTO {

    /**
     * 事件分类详细字段
     */
    private String model;
    private String ename;
    private String name;
    /**
     * 前端用的值
     */
    private String value;
    private String type;

}
