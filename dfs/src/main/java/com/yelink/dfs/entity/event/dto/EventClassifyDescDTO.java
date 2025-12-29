package com.yelink.dfs.entity.event.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author huangxiaocheng
 * @Date 2021/11/3 10:19
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class EventClassifyDescDTO {

    /**
     * 事件分类详细字段
     */
    private String model;
    private String ename;
    private String name;

}
