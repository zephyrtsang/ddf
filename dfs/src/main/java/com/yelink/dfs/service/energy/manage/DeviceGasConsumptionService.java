package com.yelink.dfs.service.energy.manage;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.energy.manage.DeviceGasConsumptionEntity;

import java.util.Date;
import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-08-26 21:44
 */
public interface DeviceGasConsumptionService extends BaseDeviceConsumptionService<DeviceGasConsumptionEntity> {


    /**
     * 获取全量列表
     *
     * @param deviceIds
     * @param startDate
     * @param endDate
     * @return
     */
    List<DeviceGasConsumptionEntity> listByDate(String deviceIds, String startDate, String endDate);

    /**
     * 查询历史数据
     *
     * @param deviceId
     * @param current
     * @param size
     * @return
     */
    Page<IndicatorEntityDTO> getHistoryList(Integer deviceId, Date startDate, Date endDate, Integer current, Integer size);

    /**
     * 获取指标的某个时间的最新值
     *
     * @param deviceId
     * @param timeDate
     * @return
     */
    IndicatorEntityDTO getLatestValByTime(Integer deviceId, Date timeDate);
}
