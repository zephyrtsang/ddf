package com.yelink.dfs.service.alarm;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.alarm.AlarmNotificationContactEntity;

import java.util.List;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-03 11:00
 */
public interface AlarmNotificationContactService extends IService<AlarmNotificationContactEntity> {

    /**
     * 通过告警通知规则获取通知人
     *
     * @param alarmNoticeId
     * @return
     */
    List<AlarmNotificationContactEntity> getContactsByNoticeId(Integer alarmNoticeId);
}
