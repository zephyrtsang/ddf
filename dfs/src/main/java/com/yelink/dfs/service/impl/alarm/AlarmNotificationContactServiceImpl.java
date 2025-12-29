package com.yelink.dfs.service.impl.alarm;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.alarm.AlarmNotificationContactEntity;
import com.yelink.dfs.mapper.alarm.AlarmNotificationContactMapper;
import com.yelink.dfs.service.alarm.AlarmNotificationContactService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-03 11:00
 */
@Service
public class AlarmNotificationContactServiceImpl extends ServiceImpl<AlarmNotificationContactMapper, AlarmNotificationContactEntity> implements AlarmNotificationContactService {

    /**
     * 通过告警通知规则获取通知人
     *
     * @param alarmNoticeId
     * @return
     */
    @Override
    public List<AlarmNotificationContactEntity> getContactsByNoticeId(Integer alarmNoticeId) {
        LambdaQueryWrapper<AlarmNotificationContactEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AlarmNotificationContactEntity::getAlarmNoticeId, alarmNoticeId);
        return this.list(wrapper);
    }
}
