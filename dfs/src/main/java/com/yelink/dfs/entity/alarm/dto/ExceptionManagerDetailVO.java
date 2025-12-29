package com.yelink.dfs.entity.alarm.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.AppendixEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * 异常管理: 明细
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ExceptionManagerDetailVO {
    /**
     * 告警id
     */
    @Schema(description = "告警id")
    private Integer id ;
    /**
     * 处理人姓名
     */
    @Schema(description = "处理人姓名")
    private String dealName;
    /**
     * 处理人中文姓名
     */
    @Schema(description = "处理人中文姓名")
    private String dealNickName;
    /**
     * 处理状态：0-未处理 1-处理中 2-已处理
     */
    @Schema(description = "处理状态：0-未处理 1-处理中 2-已处理")
    private Integer dealState;
    /**
     * 处理状态名称
     */
    @Schema(description = "处理状态名称")
    private String dealStateName;
    /**
     * 处理时间
     */
    @Schema(description = "处理时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date dealTime;

    /**
     * 告警定义编码（异常名称里获取）
     */
    @Schema(description = "告警定义编码（异常名称里获取）")
    private String definitionCode;

    /**
     * 异常名称
     */
    @Schema(description = "异常名称")
    private String definitionName;
    /**
     * 告警分类名称
     */
    @Schema(description = "告警分类名称")
    private String classifyName;

    /**
     * 告警分类id
     */
    @Schema(description = "告警分类id")
    private Integer classifyId;

    /**
     * 影响工时(unit: h)
     */
    @Schema(description = "影响工时(unit: h)")
    private Double influenceWorkHour;

    /**
     * 描述说明
     */
    @Schema(description = "描述说明")
    private String explain;

    /**
     * 计入停线时长
     */
    @Schema(description = "计入停线时长")
    private Boolean isStopLine;

    /**
     * 工单号
     */
    @Schema(description = "工单号")
    private String workOrderNumber;

    /**
     * 告警时间
     */
    @Schema(description = "告警时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date reportTime;

    /**
     * 上传附件
     */
    @Schema(description = "上传附件")
    private List<AppendixEntity> appendixList;

    /**
     * 类型： alarm | event
     */
    @Schema(description = "类型：alarm、event")
    private String type;

    /**
     * 告警上报人员
     */
    @Schema(description = "告警上报人员")
    private String alarmReportPersonnel;
    /**
     * 告警上报人员名称
     */
    @Schema(description = "告警上报人员名称")
    private String alarmReportPersonnelNickName;

    /**
     * 处理措施
     */
    @Schema(description = "处理措施")
    private String improvementMeasure;
    /**
     * 负责人
     */
    @Schema(description = "负责人")
    private String principal;
    /**
     * 设备id
     */
    @Schema(description = "设备id")
    private Integer deviceId;
    /**
     * 设备编号
     */
    @Schema(description = "设备编号")
    private String deviceCode;
    /**
     * 设备名称
     */
    @Schema(description = "设备名称")
    private String deviceName;

    /**
     * 生产订单
     */
    @Schema(description = "生产订单")
    private String productOrderNumber;

}
