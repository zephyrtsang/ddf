package com.yelink.dfs.service.screen;

/**
 * @author zhuang
 * @description 工段大屏的业务处理对象
 * @Date 2022/1/25
 */
/*@Service
@AllArgsConstructor
public class SectionScreenService {

    private YangtzeRiverService yangtzeRiverService;
    private DeviceService deviceService;
    private AlarmService alarmService;

    public Object targetDetail(ConfigYzjScreenEntity configYzjScreenEntity) {
        //工段大屏拿的是十五分钟内最新的一条数据
        Date date = DateUtil.addMin(new Date(),-5);
        return yangtzeRiverService.getTarget(configYzjScreenEntity, date);
    }

    public Object targetChart(ConfigYzjScreenEntity configYzjScreenEntity) {
        //获取图表
        if (Constant.OEE.equals(configYzjScreenEntity.getTargetName())) {
            configYzjScreenEntity.setType(ScreenShowTypeEnum.OEE.getCode());
            // 获取OEE图表
            return yangtzeRiverService.getOEE(configYzjScreenEntity.getDeviceId());
        } else {
            //获取指标图表信息
            return yangtzeRiverService.getIndicatorChart(configYzjScreenEntity.getDeviceId(),
                    configYzjScreenEntity.getTargetName());
        }
    }

    public Object targetAlarm(ConfigYzjScreenEntity configYzjScreenEntity) {
        return yangtzeRiverService.getAlarm(configYzjScreenEntity.getDeviceId());
    }

    public Object targetUser(ConfigYzjScreenEntity configYzjScreenEntity) {
        return yangtzeRiverService.getUserList(configYzjScreenEntity.getTargetName());
    }

    public Object targetLampOne(ConfigYzjScreenEntity configYzjScreenEntity) {
        return deviceService.getLampTvOneToTvNineDataAboutTime(configYzjScreenEntity.getDeviceId());
    }

    public Object targetLampTwo(ConfigYzjScreenEntity configYzjScreenEntity) {
        return deviceService.getLampTvOneToTvNineDataAboutWorkOrder(configYzjScreenEntity.getDeviceId());
    }

    public Object targetDayAlarmTopEight(ConfigYzjScreenEntity configYzjScreenEntity) {
        return alarmService.getAlarmTopEight(ScreenShowTypeEnum.DAY_ALARM_TOP_EIGHT.getCode(), configYzjScreenEntity.getDeviceId());
    }

    public Object targetMonthAlarmTopEight(ConfigYzjScreenEntity configYzjScreenEntity) {
        return alarmService.getAlarmTopEight(ScreenShowTypeEnum.MONTH_ALARM_TOP_EIGHT.getCode(), configYzjScreenEntity.getDeviceId());
    }

    public Object targetWeekAlarmTopEight(ConfigYzjScreenEntity configYzjScreenEntity) {
        return alarmService.getAlarmTopEight(ScreenShowTypeEnum.WEEK_ALARM_TOP_EIGHT.getCode(), configYzjScreenEntity.getDeviceId());
    }

    public Object targetChats(ConfigYzjScreenEntity configYzjScreenEntity) {
        return yangtzeRiverService.getIndicatorCharts(configYzjScreenEntity.getDeviceId(), configYzjScreenEntity.getTargetName());
    }

}*/
