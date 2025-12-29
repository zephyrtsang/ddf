package com.yelink.dfs.service.target.metrics;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.target.metrics.MetricsDeviceOeeEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceDayUnionEntity;

import java.util.Date;


/**
 * Service
 *
 * @author yejiarun
 * @Date 2021-06-03 20:08
 */
@DS(DsName.METRICS)
public interface MetricsDeviceOeeService extends IService<MetricsDeviceOeeEntity> {
    /**
     *
     * @param device
     * @param deviceDayUnion
     * @param dateStr
     * @param recordDate
     */
    void calculateDeviceDayOee(DeviceEntity device, RecordDeviceDayUnionEntity deviceDayUnion, String dateStr, Date recordDate);
}
