package com.yelink.dfs.entity.target.wrapper;

import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.target.TargetThresholdTriggerTypeEnum;
import com.yelink.dfs.entity.alarm.AlarmDefinitionEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.TargetThresholdEntity;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.ParserSensorDataUtil;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 虚拟的指标类
 *
 * @author shiqidi
 */
@Getter
@ToString
public class VmTargetWrapper {

    public VmTargetWrapper(TargetModelEntity targetModel, TargetThresholdEntity targetThreshold, ModelEntity model, Object value, Integer instanceId, String instanceCode) {
        if (targetModel == null || targetThreshold == null || model == null || value == null || instanceId == null) {
            throw new ResponseException("入参缺失");
        }
        this.targetModel = targetModel;
        this.targetThreshold = targetThreshold;
        this.model = model;
        this.value = value;
        this.instanceId = instanceId;
        this.instanceCode = instanceCode;
    }

    private final TargetModelEntity targetModel;

    private final TargetThresholdEntity targetThreshold;

    /**
     * 如：LineCapacityAlarmImpl 用来作为 产线下面的工单
     * 真正的实例模型
     */
    private final ModelEntity model;

    /**
     * 当前值，需要与targetThreshold比较
     */
    private final Object value;

    /**
     * 真正的实例id
     */
    private final Integer instanceId;

    /**
     * 真正的实例code
     */
    private final String instanceCode;

    /**
     * 自定义的异常信息
     */
    @Setter
    private String abnormalInformation;

    /**
     * 实际的告警定义id
     */
    @Setter
    private String actualAlarmDefinitionCode;
    @Setter
    private AlarmDefinitionEntity actualAlarmDefinition;


    /**
     * 警告聚合码
     * <p>
     * 如果为阈值模式, 则  = CONSTANT _ 实体id _ 指标模型id _ ELFHash(阈值告警定义)
     * </p>
     * <p>
     * 如果为接口模式, 则  = CONSTANT _ 实体id _ 指标模型id _ ELFHash(接口调用地址)
     * </p>
     */
    public String getAggregateCode() {
        if (targetModel.getId() == null) {
            return null;
        }
        TargetThresholdTriggerTypeEnum triggerType = targetThreshold.getTriggerType();
        if(triggerType == null) {
            return null;
        }
        if (triggerType != TargetThresholdTriggerTypeEnum.INTERFACE) {
            if (targetThreshold.getAlarmDefinitionCode() == null) {
                return null;
            }
            return formatAggregateCode(targetThreshold.getAlarmDefinitionCode());
        } else {
            String extraInterfaceUrl = targetThreshold.getExtraInterfaceUrl();
            if (extraInterfaceUrl == null) {
                return null;
            }
            return formatAggregateCode(extraInterfaceUrl);
        }
    }

    private String formatAggregateCode(String code) {
        return Constant.TARGET_ALARM
                + Constant.UNDERLINE + instanceId
                + Constant.UNDERLINE + targetModel.getId()
                + Constant.UNDERLINE + ParserSensorDataUtil.ELFHash(code);
    }
}
