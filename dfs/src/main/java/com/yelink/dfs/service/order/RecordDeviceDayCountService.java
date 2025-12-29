package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.order.RecordDeviceDayCountEntity;

import java.util.Date;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021/4/6 21:25
 */
public interface RecordDeviceDayCountService extends IService<RecordDeviceDayCountEntity> {

    /**
     * 更新设备每日产量
     *
     * @param eui
     * @param deviceId
     * @param count
     * @param recordDate
     */
    void updateDeviceDayCountBySensor(String eui, Integer deviceId, Double count, Double unqualified, Date recordDate);

    /**
     * @param deviceCode
     * @param startDate
     * @param endDate
     * @param current
     * @param size
     * @return
     */
    Page<RecordDeviceDayCountEntity> getRecordListByDay(String deviceCode, String deviceName, String startDate, String endDate, Integer current, Integer size);

    /**
     * 设备产量月报
     *
     * @param deviceCode
     * @param startDate
     * @param endDate
     * @param current
     * @param size
     * @return
     */
    Page<RecordDeviceDayCountEntity> getRecordListByMonth(String deviceCode, String deviceName, String startDate, String endDate, Integer current, Integer size);

    /**
     * 设备台账查询历史记录
     * @param deviceId
     * @param current
     * @param size
     * @param queryFinishCount
     * @return
     */
    Page<IndicatorEntityDTO> getHistoryList(Integer deviceId, Date startDate, Date endDate, Integer current, Integer size, boolean queryFinishCount);
}
