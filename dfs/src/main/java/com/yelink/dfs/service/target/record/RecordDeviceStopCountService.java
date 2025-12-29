package com.yelink.dfs.service.target.record;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.target.record.RecordDeviceStopCountEntity;

import java.util.Date;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-07-06 11:48
 */
public interface RecordDeviceStopCountService extends IService<RecordDeviceStopCountEntity> {


    /**
     * 停机次数+1
     *
     * @param deviceId
     * @param typeCode
     * @param date
     */
    void addStopCount(Integer deviceId, Integer typeCode, Date date);

}
