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
@Schema(description = "工单排程生产单元对象,用于工单排程筛选的生产单元对象")
public class ScheduleBasicUnitDTOV2 {
    
    /**
     * 基本生产单元类型
     */
    @Schema(description = "排产资源类型下的基本生产单元类型")
    private String type;

    /**
     * 基本生产单元id
     */
    @Schema(description = "基本生产单元id")
    private Integer id;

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
    
}
