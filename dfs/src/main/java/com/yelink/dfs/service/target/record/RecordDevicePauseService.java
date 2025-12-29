package com.yelink.dfs.service.target.record;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.target.record.RecordDevicePauseEntity;

import java.util.Date;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-13 16:24
 */
public interface RecordDevicePauseService extends IService<RecordDevicePauseEntity> {

    /**
     * 获取设备最新的暂停时长
     *
     * @param deviceId
     * @param dayOutputBeginTime
     * @return
     */
    RecordDevicePauseEntity getLatestEntity(Integer deviceId, Date dayOutputBeginTime);

    /**
     * 获取设备对应的最新时间的对象（兼容新旧数据）
     *
     * @param deviceId
     * @param outputBeginTime
     * @param date
     * @return
     */
    RecordDevicePauseEntity getByDate(Integer deviceId, Date outputBeginTime, Date date);

    /**
     * 通过设备id和日期查询
     *
     * @param deviceId
     * @param recordDate
     * @return
     */
    RecordDevicePauseEntity getByDeviceIdAndDate(Integer deviceId, Date recordDate);
}
