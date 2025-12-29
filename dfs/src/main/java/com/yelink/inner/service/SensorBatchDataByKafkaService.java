package com.yelink.inner.service;

import com.yelink.inner.data.access.JsonObjectEntity;

import java.text.ParseException;
import java.util.List;

/**
 * @description: 设备数据批量处理标准接口
 * @author: xiong
 * @time: 2020/6/8
 */
public interface SensorBatchDataByKafkaService {

    /**
     * 采集器数据处理
     * 新版ito用kafka对接
     *
     * @param jsonDataEntity
     * @throws ParseException
     * @throws IllegalAccessException
     */
    void converterData(List<JsonObjectEntity> jsonDataEntity);

    /**
     * 上报告警
     *
     * @param jsonDataEntity
     */
    void converterAlarm(List<JsonObjectEntity> jsonDataEntity);
}
