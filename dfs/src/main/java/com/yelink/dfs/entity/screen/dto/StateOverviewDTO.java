package com.yelink.dfs.entity.screen.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author huangxiaocheng
 * @description: 状态总览
 * @time 2021/7/20 11:00
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class StateOverviewDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 工单达成率实体
     */
    @Schema(description = "工单达成率实体")
    private CapacityDTO orderAchieveDTO;
    /**
     * 产量实体
     */
    @Schema(description = "产量实体")
    private CapacityDTO dayReachDTO;

    /**
     * 合格率实体
     */
    @Schema(description = "合格率实体")
    private CapacityDTO yieldDTO;
}
