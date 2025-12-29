package com.yelink.dfs.service.target.record;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.target.record.RecordDeviceStopEntity;

import java.util.Date;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-07-06 11:48
 */
public interface RecordDeviceStopService extends IService<RecordDeviceStopEntity> {

    /**
     * 获取设备最新的停止时长
     *
     * @param deviceId
     * @param dayOutputBeginTime
     * @return
     */
    RecordDeviceStopEntity getLatestEntity(Integer deviceId, Date dayOutputBeginTime);

    /**
     * 通过设备id和日期查询
     *
     * @param deviceId
     * @param recordDate
     * @return
     */
    RecordDeviceStopEntity getByDeviceIdAndDate(Integer deviceId, Date recordDate);

    /**
     * 获取设备对应的最新时间的对象（兼容新旧数据）
     *
     * @param deviceId
     * @param outputBeginTime
     * @param date
     * @return
     */
    RecordDeviceStopEntity getByDate(Integer deviceId, Date outputBeginTime, Date date);
}
