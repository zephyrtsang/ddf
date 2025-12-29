package com.yelink.dfscommon.dto.tpm;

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
public class DeviceInspectTaskDTO {

    /**
     * id
     */
    private String id;

    /**
     * 计划名称
     */
    private String inspectPlanName;
    private String inspectPlanId;

    /**
     * 任务单号
     */
    private String taskNumber;


    /**
     * 检查方案名称
     */
    private String deviceInspectionPlanName;


    /**
     * 设备编码
     */
    private String deviceCode;

    /**
     * 设备名称
     */
    private String deviceName;

    /**
     * 设备Ids
     */
    private String deviceIds;

    /**
     * 设备分类Ids
     */
    private String deviceModelIds;

    /**
     * 状态
     */
    private String states;

    /**
     * 任务监察人
     */
    private String inspectorName;
    /**
     * 维保班组
     */
    private Integer groupId;


    /**
     * 计划开始时间--过滤开始
     */
    private String planStartFilterStart;


    /**
     * 计划开始时间--过滤结束
     */
    private String planStartFilterEnd;

    /**
     * 实际开始时间--过滤开始
     */
    private String actualStartFilterStart;

    /**
     * 实际开始时间--过滤结束
     */
    private String actualStartFilterEnd;

    /**
     * 实际结束时间--过滤开始
     */
    private String actualEndFilterStart;

    /**
     * 实际结束时间--过滤结束
     */
    private String actualEndFilterEnd;

    /**
     * 检查结论
     */
    private String totalConclusion;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 状态
     */
    private String stateName;


    /**
     * 创建人
     */
    private String createByName;
    /**
     * 设备区域
     */
    private String place;
    private String keepTypeCode;

    /**
     * 巡检任务拓展字段1
     */
    private String inspectTaskExtendFieldOne;

    /**
     * 巡检任务拓展字段2
     */
    private String inspectTaskExtendFieldTwo;

    /**
     * 巡检任务拓展字段3
     */
    private String inspectTaskExtendFieldThree;

    /**
     * 巡检任务拓展字段4
     */
    private String inspectTaskExtendFieldFour;

    /**
     * 巡检任务拓展字段5
     */
    private String inspectTaskExtendFieldFive;

    /**
     * 拓展字段6
     */
    private String inspectTaskExtendFieldSix;
    /**
     * 拓展字段7
     */
    private String inspectTaskExtendFieldSeven;

    /**
     * 拓展字段8
     */
    private String inspectTaskExtendFieldEight;

    /**
     * 拓展字段9
     */
    private String inspectTaskExtendFieldNine;

    /**
     * 拓展字段10
     */
    private String inspectTaskExtendFieldTen;

    /**
     * 分页参数
     */
    private Integer current;
    private Integer size;


}
