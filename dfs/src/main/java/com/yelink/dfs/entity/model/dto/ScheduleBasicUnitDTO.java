package com.yelink.dfs.entity.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description: 工作中心可选产线实体
 * @Author: zhuang
 * @Date: 2022/3/3
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleBasicUnitDTO {

    /**
     * 基本生产单元类型
     */
    @Schema(description = "基本生产单元类型")
    private String type;

    /**
     * 基本生产单元id
     */
    @Schema(description = "基本生产单元id")
    private Integer id;

    /**
     * 工作中心id
     */
    @Schema(description = "工作中心id")
    private Integer workCenterId;

    /**
     * 基本生产单元编码
     */
    @Schema(description = "基本生产单元编码")
    private String code;

    /**
     * 基本生产单元名称
     */
    @Schema(description = "基本生产单元名称")
    private String name;

    /**
     * 任务数
     */
    @Schema(description = "任务数")
    private Integer count;
    
}
