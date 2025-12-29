package com.yelink.dfs.service.alarm;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.alarm.AlarmDefinitionEntity;
import com.yelink.dfs.entity.alarm.AlarmEntity;
import com.yelink.dfs.entity.alarm.AlarmNotificationEntity;
import com.yelink.dfs.entity.alarm.dto.AlarmNotificationSelectDTO;
import com.yelink.dfs.entity.alarm.dto.UserVo;
import com.yelink.dfs.entity.device.DeviceEntity;

import java.util.List;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-03 11:00
 */
public interface AlarmNotificationService extends IService<AlarmNotificationEntity> {

    /**
     * 获取告警通知设置列表
     *
     * @param dto 入参
     * @return 通知设置列表
     */
    Page<AlarmNotificationEntity> getList(AlarmNotificationSelectDTO dto);

    /**
     * 获取告警通知设置详情
     *
     * @param id
     * @return
     */
    AlarmNotificationEntity getNotificationById(Integer id);

    /**
     * 添加告警设置
     *
     * @param entity
     */
    void addNotification(AlarmNotificationEntity entity);

    /**
     * 修改告警通知设置
     *
     * @param entity
     */
    void updateNotification(AlarmNotificationEntity entity);

    /**
     * 删除告警通知设置
     *
     * @param id
     */
    void removeNotificationById(Integer id);


    void pushNoticeAsync(AlarmEntity alarm);

    /**
     * 推送告警通知
     *
     * @param alarmEntity
     */
    void pushNotice(AlarmEntity alarmEntity);

    List<AlarmNotificationEntity> testNoticeList(Integer alarmId);

    /**
     * 告警转工单发送消息
     *
     * @param alarmEntity
     * @param responsiblePerson
     */
    void maintainSendMessage(AlarmEntity alarmEntity, String responsiblePerson);

    /**
     * 恢复告警发送消息
     *
     * @param alarmEntity
     */
    void recoveryAlarmSendMessage(AlarmEntity alarmEntity);

    /**
     * 通知获取设备列表
     *
     * @return
     */
    List<DeviceEntity> getDevices(Integer deviceModelId);

    /**
     * 通知获取设备列表
     *
     * @return
     */
    List<AlarmDefinitionEntity> geAlarmDefinitions();

    /**
     * 获取用户列表
     *
     * @return
     */
    List<UserVo> getUserList();

    /**
     * 批量恢复告警发送消息(异步发送消息)
     *
     * @param
     * @return
     */
    void batchRecoveryAlarmSendMessage(List<AlarmEntity> list, String dealName);
}
