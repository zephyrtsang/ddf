package com.yelink.dfs.service.impl.sensor;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.DictTypeEnum;
import com.yelink.dfs.entity.sensor.SensorAlarmConfigEntity;
import com.yelink.dfs.mapper.sensor.SensorAlarmConfigMapper;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.sensor.SensorAlarmConfigService;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-02-22 17:29
 */
@Service
@AllArgsConstructor
public class SensorAlarmConfigServiceImpl extends ServiceImpl<SensorAlarmConfigMapper, SensorAlarmConfigEntity> implements SensorAlarmConfigService {

    DictService dictService;

    @Override
    public SensorAlarmConfigEntity getByEui(String eui) {
        QueryWrapper<SensorAlarmConfigEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SensorAlarmConfigEntity::getEui, eui);
        SensorAlarmConfigEntity one = this.getOne(queryWrapper);
        if (one == null) {
            return null;
        }
        List<DictEntity> list = dictService.getList();
        for (DictEntity entity : list) {
            if (entity.getType().equals(DictTypeEnum.ALARM_TYPE.getType()) && entity.getCode().equals(one.getAlarmType())) {
                one.setAlarmTypeName(entity.getName());
            }
            if (entity.getType().equals(DictTypeEnum.ALARM_LEVEL.getType()) && entity.getCode().equals(one.getAlarmLevel())) {
                one.setAlarmLevelName(entity.getName());
            }
            if (entity.getType().equals(DictTypeEnum.ALARM_ADVICE.getType()) && entity.getCode().equals(one.getAlarmAdvice())) {
                one.setAlarmAdviceDes(entity.getDes());
            }
        }
        return one;
    }

    @Override
    public SensorAlarmConfigEntity defaultConfig() {
        List<DictEntity> list = dictService.getList();
        Map<String, List<DictEntity>> collect = list.stream().collect(Collectors.groupingBy(DictEntity::getType));
        //告警级别、告警类型取第一个作为默认值
        return SensorAlarmConfigEntity.builder()
                .alarmType(collect.get(DictTypeEnum.ALARM_TYPE.getType()).get(0).getCode())
                .alarmTypeName(collect.get(DictTypeEnum.ALARM_TYPE.getType()).get(0).getName())
                .alarmLevel(collect.get(DictTypeEnum.ALARM_LEVEL.getType()).get(0).getCode())
                .alarmLevelName(collect.get(DictTypeEnum.ALARM_LEVEL.getType()).get(0).getName())
                .build();
    }

}
