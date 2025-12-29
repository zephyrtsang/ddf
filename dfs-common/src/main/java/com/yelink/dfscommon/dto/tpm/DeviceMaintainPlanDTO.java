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
public class DeviceMaintainPlanDTO {


    /**
     * 保养计划id
     */
    private String id;

    /**
     * 巡检计划名称
     */
    private String maintainPlanName;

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

    private String place;

    private String keepTypeCode;

    /**
     * 保养计划拓展字段1
     */
    private String maintainPlanExtendFieldOne;

    /**
     * 保养计划拓展字段2
     */
    private String maintainPlanExtendFieldTwo;

    /**
     * 保养计划拓展字段3
     */
    private String maintainPlanExtendFieldThree;

    /**
     * 保养计划拓展字段4
     */
    private String maintainPlanExtendFieldFour;

    /**
     * 保养计划拓展字段5
     */
    private String maintainPlanExtendFieldFive;

    /**
     * 拓展字段6
     */
    private String maintainPlanExtendFieldSix;
    /**
     * 拓展字段7
     */
    private String maintainPlanExtendFieldSeven;

    /**
     * 拓展字段8
     */
    private String maintainPlanExtendFieldEight;

    /**
     * 拓展字段9
     */
    private String maintainPlanExtendFieldNine;

    /**
     * 拓展字段10
     */
    private String maintainPlanExtendFieldTen;

    /**
     * 当前页大小
     */
    private Integer size;
    /**
     * 当前页
     */
    private Integer current;


}
