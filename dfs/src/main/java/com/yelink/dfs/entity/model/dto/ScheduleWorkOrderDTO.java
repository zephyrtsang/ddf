package com.yelink.dfs.entity.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * ScheduleWorkOrderDTO.
 *
 * @author cwp
 * @date 2025/3/31 下午3:54
 */
@Data
@Schema(description = "工单排程查询对象,用于工单排程筛选的对象")
public class ScheduleWorkOrderDTO {
    
    /**
     * 工作中心id
     */
    @Schema(description = "工作中心id")
    private Integer workCenterId;
    
    /**
     * 排产资源是否是主资源
     */
    @Schema(description = "排产资源是否是主资源")
    private Boolean primary;
    
    /**
     * 工作中心排产资源类型
     */
    @Schema(description = "工作中心排产资源类型",allowableValues = "line,device,team")
    private String productionResourceType;
    
    /**
     * 排产基本单元列表
     */
    @Schema(description = "排产基本单元列表")
    private List<ScheduleBasicUnitDTOV2> productionResourceList;
    
}
