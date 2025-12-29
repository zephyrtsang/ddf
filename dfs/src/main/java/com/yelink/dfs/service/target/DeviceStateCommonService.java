package com.yelink.dfs.service.target;

import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;

import java.util.Date;

/**
 * @author zhuang
 * @date 2021/7/6 12:00
 */

public interface DeviceStateCommonService {

    /**
     * 处理设备指标公共方法
     *
     * @param targetModel
     * @param recordDateStr
     * @param outputBeginTime
     * @param now
     * @param state
     * @param entity
     */
    void dealDeviceStateAndDuration(TargetModelEntity targetModel, String recordDateStr, Date outputBeginTime, Date now, Integer state, DeviceEntity entity);

}
