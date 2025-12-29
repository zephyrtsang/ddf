package com.yelink.dfs.entity.alarm.dto;

import com.yelink.dfscommon.entity.AppendixInsertDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 * 异常管理: 告警小程序上报
 * @author idea
 */
@Data
@ToString
public class AlarmInsertDTO {
    /**
     * 处理人
     */
    @Schema(description = "处理人", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String dealName;

    /**
     * 告警定义编码（异常名称里获取）
     */
    @Schema(description = "告警定义编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String definitionCode;

    /**
     * 影响工时(unit: h)
     */
    @Schema(description = "影响工时(unit: h)")
    private Double influenceWorkHour;

    /**
     * 描述说明
     */
    @Schema(description = "描述说明", requiredMode = Schema.RequiredMode.REQUIRED)
    private String explain;

    /**
     * 计入停线时长
     */
    @Schema(description = "计入停线时长")
    private Boolean isStopLine;

    /**
     * 工单号
     */
    @Schema(description = "工单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String workOrderNumber;


    /**
     * 设备id
     */
    @Schema(description = "设备id")
    private Integer deviceId ;

    /**
     * 上传附件
     */
    @Schema(description = "上传附件")
    private List<AppendixInsertDTO> appendixList;

    /**
     * 改善措施
     */
    @Schema(description = "改善措施")
    private String improvementMeasure;
}
