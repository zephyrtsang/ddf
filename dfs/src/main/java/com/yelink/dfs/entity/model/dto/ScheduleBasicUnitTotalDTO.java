package com.yelink.dfs.entity.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description: 工作中心可选产线实体
 * @Author: zhuang
 * @Date: 2022/3/3
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleBasicUnitTotalDTO {

    /**
     * 基本生产单元类型
     */
    @Schema(description = "基本生产单元类型")
    private String type;


    /**
     * 任务数
     */
    @Schema(description = "任务数")
    private Integer count;

    List<ScheduleBasicUnitDTO> basicUnitList;
}
