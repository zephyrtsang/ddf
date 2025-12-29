package com.yelink.dfs.entity.target.dto;

import lombok.Data;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2023/12/25
 */
@Data
@ToString
public class CallJudgeAlarmDTO {

    /**
     * 模型ID
     */
    private Integer modelId;

    /**
     * 模型类型
     */
    private String modelType;

    /**
     * 实例ID
     */
    private Integer instanceId;

    /**
     * 实例编码
     */
    private String instanceCode;

    /**
     * 指标模型ID
     */
    private Integer targetModelId;

    /**
     * 指标名称
     */
    private String targetName;

    /**
     * 指标值
     */
    private Object value;

    /**
     * 阈值上限
     */
    private Double upperLimit;

    /**
     * 阈值下限
     */
    private Double lowerLimit;

    /**
     * 参考值
     */
    private Double referenceValue;

    /**
     * 告警定义id
     */
    private String alarmDefinitionCode;

    /**
     * 备注
     */
    private String remark;
}
