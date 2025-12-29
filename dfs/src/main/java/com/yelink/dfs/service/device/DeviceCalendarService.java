package com.yelink.dfs.service.device;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.device.DeviceCalendarEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;

import java.text.ParseException;
import java.util.List;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-05-22 11:46
 */
public interface DeviceCalendarService extends IService<DeviceCalendarEntity> {


    /**
     * 工单发放后，添加设备生产计划
     *
     * @param workOrderEntity
     */
    void addDevicePlan(WorkOrderEntity workOrderEntity);

    /**
     * @param start
     * @param end
     * @return
     */
    List<DeviceCalendarEntity> getList(Integer deviceId, String start, String end);

    /**
     * 修改设备日历
     *
     * @param entity
     */
    void updateDeviceCalendar(DeviceCalendarEntity entity);

    /**
     * 获取日历详情
     *
     * @param id
     * @return
     * @throws ParseException
     */
    DeviceCalendarEntity getDetail(Integer id);

    /**
     * 修改理论生产速度
     *
     * @param deviceId
     * @param orderNumber
     * @param speed
     */
    void changeTheoreticalSpeed(Integer deviceId, String orderNumber, Double speed);
}
