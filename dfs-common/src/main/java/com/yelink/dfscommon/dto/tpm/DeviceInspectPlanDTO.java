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
public class DeviceInspectPlanDTO {


    /**
     * 巡检计划id
     */
    private String id;

    /**
     * 巡检计划名称
     */
    private String inspectPlanName;

    /**
     * 检查方案编码
     */
    private String deviceInspectionPlanCode;

    /**
     * 检查方案名称
     */
    private String deviceInspectionPlanName;

    /**
     * 设备类型名称
     */
    private String deviceModelName;

    /**
     * 设备分类Ids
     */
    private String deviceModelIds;

    /**
     * 设备编号
     */
    private String deviceCode;

    /**
     * 设备名称
     */
    private String deviceName;

    /**
     * 状态
     */
    private String states;

    /**
     * 维保班组
     */
    private Integer groupId;

    /**
     * 检查周期类型
     */
    private String cycleType;

    /**
     * 创建开始时间
     */
    private String createStartTime;

    /**
     * 创建结束时间
     */
    private String createEndTime;


    /**
     * 设备ids
     */
    String deviceIds;

    /**
     * 设备区域
     */
    private String place;

    private String keepTypeCode;

    /**
     * 巡检计划拓展字段1
     */
    private String inspectPlanExtendFieldOne;

    /**
     * 巡检计划拓展字段2
     */
    private String inspectPlanExtendFieldTwo;

    /**
     * 巡检计划拓展字段3
     */
    private String inspectPlanExtendFieldThree;

    /**
     * 巡检计划拓展字段4
     */
    private String inspectPlanExtendFieldFour;

    /**
     * 巡检计划拓展字段5
     */
    private String inspectPlanExtendFieldFive;

    /**
     * 拓展字段6
     */
    private String inspectPlanExtendFieldSix;
    /**
     * 拓展字段7
     */
    private String inspectPlanExtendFieldSeven;

    /**
     * 拓展字段8
     */
    private String inspectPlanExtendFieldEight;

    /**
     * 拓展字段9
     */
    private String inspectPlanExtendFieldNine;

    /**
     * 拓展字段10
     */
    private String inspectPlanExtendFieldTen;
    /**
     * 当前页大小
     */
    private Integer size;
    /**
     * 当前页
     */
    private Integer current;


}
