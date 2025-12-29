package com.yelink.dfs.service.alarm;


import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.alarm.AlarmEntity;
import com.yelink.dfs.entity.alarm.AlarmNoticeEntity;
import com.yelink.dfs.entity.alarm.dto.AlarmCycleDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmLevelTimeDTO;
import com.yelink.dfs.entity.model.ModelSnapshot;

import java.util.List;

/**
 * @description: 告警通知服务，当添加告警规则的时候如果一个类的逻辑太多
 * 可以考虑定义一个通知的接口，然后分别实现不同类型告警不同的通知逻辑
 * @author: shuang
 * @time: 2020/6/23
 */
public interface AlarmNoticeService extends IService<AlarmNoticeEntity> {

    /**
     * 重复告警推送通知
     * 该告警已经重复上报
     *
     * @param aggregateAlarm 聚合告警
     * @param modelSnapshot  基础模型数据
     */
    void pushReAlarmAlarmNotice(AlarmEntity aggregateAlarm, ModelSnapshot modelSnapshot);

    /**
     * 火灾告警通知
     *
     * @param alarmEntity
     * @param modelSnapshot 基础模型数据
     */
    void pushFireAlarmNotice(AlarmEntity alarmEntity, ModelSnapshot modelSnapshot);

    /**
     * r
     * 普通告警通知
     *
     * @param alarmEntity
     * @param modelSnapshot 基础模型数据
     */
    void pushNormalAlarmNotice(AlarmEntity alarmEntity, ModelSnapshot modelSnapshot);

    /**
     * 故障告警通知 离线告警通知
     *
     * @param alarmEntity
     * @param modelSnapshot 基础模型数据
     */
    void pushFaultOfflineAlarmNotice(AlarmEntity alarmEntity, ModelSnapshot modelSnapshot);


    /**
     * 告警通知设置
     *
     * @param entity
     * @return
     */
    AlarmNoticeEntity editNotice(AlarmNoticeEntity entity);

    /**
     * 获取告警设置列表
     *
     * @param alarmLevel
     * @param userId
     * @param type
     * @return
     */
    List<AlarmNoticeEntity> list(Integer alarmLevel, String userId, String type);


    /**
     * 通过告警等级查询通知对象
     *
     * @param alarmEntity
     */
    void pushNotice(AlarmEntity alarmEntity);

    /**
     * 发送系统告警
     *
     * @param alarmEntity
     */
    void pushSystemNotice(AlarmEntity alarmEntity);

    /**
     * 设置告警等级的升级时长
     *
     * @param alarmLevelTimeDTO
     * @param username
     * @return
     */
    AlarmNoticeEntity editLevelTime(AlarmLevelTimeDTO alarmLevelTimeDTO, String username);

    /**
     * 获取某个告警等级升级时长
     *
     * @param levelCode
     * @return
     */
    int getUpgradeDurationByLevelCode(String levelCode);

    /**
     * 获取所有的告警等级时长
     *
     * @return
     */
    List<AlarmLevelTimeDTO> getLevelTime();

    /**
     * 告警周期设置
     *
     * @param alarmCycleDTO
     * @param username
     * @return
     */
    Boolean editAlarmCycle(AlarmCycleDTO alarmCycleDTO, String username);

    /**
     * 查询通过告警类型告警周期
     * @param alarmType
     * @return
     */
    AlarmCycleDTO getAlarmCycle(String alarmType);

    /**
     * 获取智能恢复告警周期
     * @return 周期
     */
    AlarmCycleDTO getSmartRecoverAlarm();

    /**
     * 更新智能恢复告警周期
     * @param durationMin 时长（分钟）
     */
    void updateSmartRecoverAlarm(Integer durationMin);
}
