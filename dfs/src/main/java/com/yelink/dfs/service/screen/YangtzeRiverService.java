package com.yelink.dfs.service.screen;

import com.yelink.dfs.entity.alarm.dto.ScreenDeviceAlarmVo;
import com.yelink.dfs.entity.device.vo.ScreenRecordDeviceOeeVo;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.screen.ConfigYzjScreenEntity;
import com.yelink.dfs.entity.screen.dto.ScreenDeviceDTO;
import com.yelink.dfs.entity.user.SysUserEntity;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author Shawn
 * @description: 处理1.6扬子江大屏逻辑
 * @time 2021/6/3 11:24
 */
public interface YangtzeRiverService {
    /**
     * 指标图表信息
     *
     * @param deviceId
     * @param targetName
     * @return
     */
    Object getIndicatorChart(Integer deviceId, String targetName);

    /**
     * 获取多指标图表
     *
     * @param deviceId
     * @param targetNames
     * @return
     */
     Object getIndicatorCharts(Integer deviceId, String targetNames);

    /**
     * 获取OEE
     *
     * @param
     * @return
     */
    Map<String, ScreenRecordDeviceOeeVo> getOEE(Integer deviceId);

    /**
     * 获取设备指标信息
     *
     * @param
     * @return
     */
    List<ScreenDeviceDTO> getTarget(ConfigYzjScreenEntity configYzjScreenEntity, Date time);

    /**
     * 获取设备告警信息
     *
     * @param
     * @return
     */
    ScreenDeviceAlarmVo getAlarm(Integer deviceId);


    /**
     * 获取人员信息列表
     *
     * @return
     */
    List<SysUserEntity> getUserList(String userNames);

    /**
     * 获取监控大屏的tab列表（产线列表、车间温湿度）
     *
     * @param
     * @return
     */
    List<ModelEntity> getMonitorScreenList();

    /**
     * 获取实时oee
     *
     * @param deviceId
     * @param date
     * @return
     */
    Double getLastOeeByDeviceId(Integer deviceId, Date date);
}
