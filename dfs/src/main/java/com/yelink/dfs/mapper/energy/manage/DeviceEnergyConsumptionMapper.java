package com.yelink.dfs.mapper.energy.manage;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.energy.manage.DeviceEnergyConsumptionEntity;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;

/**
 * DeviceEnergyConsumptionMapper
 *
 * @author zhuangweiqin
 * @Date 2021-08-26 21:44
 */
@Repository
public interface DeviceEnergyConsumptionMapper extends BaseMapper<DeviceEnergyConsumptionEntity> {

    /**
     * 按时间段查询设备能耗
     *
     * @param deviceCode
     * @param startTime
     * @param endTime
     * @return
     */
    DeviceEnergyConsumptionEntity getByDeviceCodeByTimeRange(@Param("deviceCode") String deviceCode, @Param("startTime") Date startTime, @Param("endTime") Date endTime);
}
