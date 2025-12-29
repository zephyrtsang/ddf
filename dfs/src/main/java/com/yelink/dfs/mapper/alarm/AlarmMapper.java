package com.yelink.dfs.mapper.alarm;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.alarm.AlarmEntity;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * AlarmMapper
 *
 * @author zengzhengfu
 * @Date 2020-12-03 10:59
 */
@Repository
public interface AlarmMapper extends BaseMapper<AlarmEntity> {

    List<AlarmEntity> getDayAlarmTopEight(Integer deviceId);

    List<AlarmEntity> getMonthAlarmTopEight(Integer deviceId);

    List<AlarmEntity> getWeekAlarmTopEight(Integer deviceId);

    Page<AlarmEntity> getList(String sql, Page<AlarmEntity> page);
}
