package com.yelink.dfs.entity.event.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author huangxiaocheng
 * @Date 2021/11/5 12:27
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class EventClassifyVo {
    /**
     * 事件分类名称
     */
    private Integer eventClassifyId;
    private String eventClassifyCode;
    private String eventClassifyName;

    private Integer classifyId;
    private String classifyCode;
    private String classifyName;
}
