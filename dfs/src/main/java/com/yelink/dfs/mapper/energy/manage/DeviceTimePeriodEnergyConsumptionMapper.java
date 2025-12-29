package com.yelink.dfs.mapper.energy.manage;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.energy.manage.DeviceTimePeriodEnergyConsumptionEntity;
import com.yelink.dfs.entity.statement.dto.ProductionDailyResultDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 设备每天按时段能耗表(DfsDeviceTimePeriodEnergyConsumption)表数据库访问层
 *
 * @author makejava
 * @since 2022-07-07 13:00:24
 */
@Mapper
public interface DeviceTimePeriodEnergyConsumptionMapper extends BaseMapper<DeviceTimePeriodEnergyConsumptionEntity> {

    /**
     * 当天 对应的尖、峰、平、谷类型的记录已存在,就在此基础上累加, 如果不存在就插入一条新记录
     *
     * @param record
     */
    void saveOrUpdateRecord(@Param("record") DeviceTimePeriodEnergyConsumptionEntity record);

    List<ProductionDailyResultDTO.DeviceUseElectricityRecord> selectDeviceTimePeriodEnergyConsumptionInfo(@Param("startTime") Date startTime,
                                                                                                          @Param("endTime") Date endTime);

}

