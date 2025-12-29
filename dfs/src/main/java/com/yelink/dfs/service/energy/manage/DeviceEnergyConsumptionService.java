package com.yelink.dfs.service.energy.manage;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.energy.manage.DeviceEnergyConsumptionEntity;
import com.yelink.dfs.entity.energy.manage.dto.DeviceDTO;
import com.yelink.dfs.open.v1.device.dto.DeviceConsumptionDTO;
import com.yelink.dfs.open.v1.device.dto.DeviceConsumptionRangeDTO;

import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-08-26 21:44
 */
public interface DeviceEnergyConsumptionService extends BaseDeviceConsumptionService<DeviceEnergyConsumptionEntity> {

    /**
     * 获取列表
     *
     * @param deviceNames
     * @param deviceCodes
     * @param start
     * @param end
     * @param current
     * @param size
     * @return
     */
    Page<DeviceEnergyConsumptionEntity> getList(String deviceIds, String deviceNames, String deviceCodes, String start, String end, Integer current, Integer size);


    /**
     * 获取数据表中所有的设备
     *
     * @return
     */
    List<DeviceDTO> getDevices();

    /**
     * 获取历史记录
     *
     * @param deviceId
     * @param startDate
     * @param endDate
     * @param current
     * @param size
     * @return
     */
    Page<IndicatorEntityDTO> getHistoryList(Integer deviceId, Date startDate, Date endDate, Integer current, Integer size);

    /**
     * 根据设备类型分类获取数据表中所有的设备
     *
     * @return
     */
    Map<String, List<DeviceDTO>> getListDeviceByType();

    /**
     * 设备能耗曲线
     *
     * @param deviceNames
     * @param deviceCodes
     * @param start
     * @param end
     * @return
     */
    Map<String, List<DeviceEnergyConsumptionEntity>> getLines(String deviceNames, String deviceCodes, String start, String end);

    /**
     * 按设备号、日期查询能耗
     *
     * @param dto
     * @return
     */
    DeviceEnergyConsumptionEntity getByDeviceCodeAndName(DeviceConsumptionDTO dto);

    /**
     * 按设备号、时间段查询能耗
     *
     * @param dto
     * @return
     */
    DeviceEnergyConsumptionEntity getByDeviceCodeByTimeRange(DeviceConsumptionRangeDTO dto);
}
