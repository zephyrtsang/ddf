package com.yelink.inner.service;

import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.inner.data.access.SensorIotSetInfo;

/**
 * @description:
 * @author: shuang
 * @time: 2020/8/12
 */
public interface CommandService {


    /**
     * 处理数据并
     * 下发命令到aep平台
     *
     * @param sensorIotSetInfo
     * @return
     */
    ResponseData sendCommand(SensorIotSetInfo sensorIotSetInfo);
}
