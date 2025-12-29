package com.yelink.dfs.entity.event.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 告警分页查询入参
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class EventPageDTO {
    private Integer pageSize;

    private Integer currentPage;

    private String eventDefinitionCode;

    private String eventDefinitionName;

    private String eventClassifyId;

    private String eventReportPerson;

    private String startTime;

    private String endTime;

    @Schema(description = "生产订单号")
    private String productOrderNumber;

    @Schema(description = "生产工单号")
    private String workOrderNumber;

    /**
     * 工作中心id(多个逗号分割)
     */
    @Schema(description = "工作中心id(多个逗号分割)")
    private String workCenterIds;

    /**
     * 工序id(多个逗号分割)
     */
    @Schema(description = "工序id(多个逗号分割)")
    private String procedureIds;

    /**
     * 班组id(多个逗号分割)
     */
    @Schema(description = "班组id(多个逗号分割)")
    private String teamIds;

    /**
     * 产线id(多个逗号分割)
     */
    @Schema(description = "产线id(多个逗号分割)")
    private String lineIds;

    /**
     * 设备id(多个逗号分割)
     */
    @Schema(description = "设备id(多个逗号分割)")
    private String deviceIds;
}
