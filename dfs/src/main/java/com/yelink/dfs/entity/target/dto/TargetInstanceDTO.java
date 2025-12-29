package com.yelink.dfs.entity.target.dto;

import com.yelink.dfs.constant.target.TargetThresholdTriggerTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuangweiqin
 * @date 2021/5/24 15:06
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class TargetInstanceDTO {
    private Integer instanceId;
    private String instanceName;
    private Double upperLimit;
    private Double lowerLimit;
    private Double referenceValue;
    private Integer isInstanceSetting;
    /**
     * 告警定义id
     */
    private String alarmDefinitionCode;



    private TargetThresholdTriggerTypeEnum triggerType;
    /**
     * 附加接口地址
     */
    private String extraInterfaceUrl;

    private String remark;
}
