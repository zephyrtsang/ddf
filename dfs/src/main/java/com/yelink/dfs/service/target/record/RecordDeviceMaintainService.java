package com.yelink.dfs.service.target.record;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.target.record.RecordDeviceMaintainEntity;

import java.util.Date;

/**
 * Service
 *
 * @author zhenghengqiu
 * @Date 2022-07-06 14:33
 */
public interface RecordDeviceMaintainService extends IService<RecordDeviceMaintainEntity> {

    /**
     * 获取设备最新的维修时长
     *
     * @param deviceId
     * @param outputBeginTime
     * @return
     */
    RecordDeviceMaintainEntity getLatestEntity(Integer deviceId, Date outputBeginTime);

    /**
     * 获取设备对应的最新时间的对象（兼容新旧数据）
     *
     * @param deviceId
     * @param outputBeginTime
     * @param date
     * @return
     */
    RecordDeviceMaintainEntity getByDate(Integer deviceId, Date outputBeginTime, Date date);

    RecordDeviceMaintainEntity getByDeviceIdAndDate(Integer deviceId, Date recordDate);
}
