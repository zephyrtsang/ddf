package com.yelink.dfs.service.common;


import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.wrapper.VmTargetWrapper;

/**
 * 公共方法
 *
 * @author zhuangweiqin
 * @Date 2021-05-27 19:47
 */
public interface TargetThresholdCommonService {

    /**
     * 阈值判断，超出阈值范围，则进行报警
     *
     * @param targetModelEntity 指标模型实体类
     * @param value             指标值
     * @param instanceId        实例ID
     * @param targetModelEntity
     * @param value
     * @param instanceId
     * @param instanceCode
     * @return
     */
    void judgeThreshold(TargetModelEntity targetModelEntity, Object value, Integer instanceId, String instanceCode);

    /**
     * 阈值判断，超出阈值范围，则进行报警
     *
     * @param vm 包装类
     */
    void judgeThreshold(VmTargetWrapper vm);

    /**
     * 调用对外接口判断告警
     *
     * @param vm
     * @return
     */
    boolean calExtraInterface(VmTargetWrapper vm);

    /**
     * 校验是否触发告警
     * @param aggregateCode 聚合码
     * @return ture则需要上报
     */
    boolean checkFaultAlarm(String aggregateCode);

    /**
     * 恢复告警
     * @param aggregateCode 聚合码
     */
    void delRecoveryAlarm(String aggregateCode);

}
