package com.yelink.dfscommon.dto.tpm;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuangweiqin
 * @Date 2022-04-12 10:12
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceDetectionTaskDTO {


    /**
     * id
     */
    private String id;

    /**
     * 点检计划名称
     */
    @Schema(description = "点检计划名称")
    private String detectionPlanName;
    private String detectionPlanId;

    /**
     * 点检任务单号
     */
    @Schema(description = "点检任务单号")
    private String taskNumber;


    /**
     * 检查方案名称
     */
    @Schema(description = "检查方案名称")
    private String deviceInspectionPlanName;


    /**
     * 设备编码
     */
    @Schema(description = "设备编码")
    private String deviceCode;

    /**
     * 设备名称
     */
    @Schema(description = "设备名称")
    private String deviceName;

    /**
     * 设备Ids
     */
    @Schema(description = "设备Ids")
    private String deviceIds;

    /**
     * 设备分类Ids
     */
    @Schema(description = "设备分类Ids")
    private String deviceModelIds;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private String states;

    /**
     * 任务监察人
     */
    @Schema(description = "任务监察人")
    private String inspectorName;

    /**
     * 维保班组
     */
    @Schema(description = "维保班组")
    private Integer groupId;


    /**
     * 计划开始时间--过滤开始
     */
    @Schema(description = "计划开始时间--过滤开始")
    private String planStartFilterStart;


    /**
     * 计划开始时间--过滤结束
     */
    @Schema(description = "计划开始时间--过滤结束")
    private String planStartFilterEnd;

    /**
     * 实际开始时间--过滤开始
     */
    @Schema(description = "实际开始时间--过滤开始")
    private String actualStartFilterStart;

    /**
     * 实际开始时间--过滤结束
     */
    @Schema(description = "实际开始时间--过滤结束")
    private String actualStartFilterEnd;

    /**
     * 实际结束时间--过滤开始
     */
    @Schema(description = "实际结束时间--过滤开始")
    private String actualEndFilterStart;

    /**
     * 实际结束时间--过滤结束
     */
    @Schema(description = "实际结束时间--过滤结束")
    private String actualEndFilterEnd;

    /**
     * 检查结论
     */
    @Schema(description = "检查结论")
    private String totalConclusion;

    /**
     * 创建人
     */
    @Schema(description = "创建人姓名")
    private String createByName;

    @Schema(description = "设备区域")
    private String place;

    @Schema(description = "检查方案类型： inspect-巡检, detection-点检, maintain-保养")
    private String keepTypeCode;

    /**
     * 分页参数
     */
    private Integer current;
    private Integer size;

    /**
     * 点检任务拓展字段1
     */
    private String detectionTaskExtendFieldOne;

    /**
     * 点检任务拓展字段2
     */
    private String detectionTaskExtendFieldTwo;

    /**
     * 点检任务拓展字段3
     */
    private String detectionTaskExtendFieldThree;

    /**
     * 点检任务拓展字段4
     */
    private String detectionTaskExtendFieldFour;

    /**
     * 点检任务拓展字段5
     */
    private String detectionTaskExtendFieldFive;

    /**
     * 拓展字段6
     */
    private String detectionTaskExtendFieldSix;
    /**
     * 拓展字段7
     */
    private String detectionTaskExtendFieldSeven;

    /**
     * 拓展字段8
     */
    private String detectionTaskExtendFieldEight;

    /**
     * 拓展字段9
     */
    private String detectionTaskExtendFieldNine;

    /**
     * 拓展字段10
     */
    private String detectionTaskExtendFieldTen;

}
