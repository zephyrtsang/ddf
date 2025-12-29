package com.yelink.dfs.entity.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

/**
 * @author xiong
 * @Date 2021/8/25 11:09
 * 产能负荷工时（传给前端）
 */
@Data
@Builder
@ToString
@AllArgsConstructor
public class WorkingHoursDTO {
    /**
     * 已用工时
     */
    private Double useHours;
    /**
     * 可用工时
     */
    private Double availableHours;
}
