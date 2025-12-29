package com.yelink.dfs.service.target.record;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.device.dto.DeviceRunDateVo;
import com.yelink.dfs.entity.target.record.RecordDeviceDayRunEntity;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-05-22 11:47
 */
public interface RecordDeviceDayRunService extends IService<RecordDeviceDayRunEntity> {

    /**
     * 获取设备运行时间记录列表
     *
     * @param start
     * @param end
     * @param current
     * @param size
     * @return
     */
    Page<RecordDeviceDayRunEntity> getList(Integer deviceId, String start, String end, Integer current, Integer size);

    /**
     * 添加设备运行记录
     *
     * @param entity
     */
    void addRunRecord(RecordDeviceDayRunEntity entity);

    /**
     * 修改设备运行记录
     *
     * @param entity
     */
    void updateRunRecord(RecordDeviceDayRunEntity entity);

    /**
     * 删除运行记录
     *
     * @param id
     * @return
     */
    RecordDeviceDayRunEntity deleteRunRecord(Integer id);

    /**
     * 获取运行记录详情
     *
     * @param id
     * @return
     */
    RecordDeviceDayRunEntity getDetail(Integer id);

    /**
     * 合并数据的列表
     *
     * @param deviceId
     * @param orderName
     * @param start
     * @param end
     * @param current
     * @param size
     * @return
     */
    Page<DeviceRunDateVo> getRunAndFinishList(Integer deviceId, String orderName, String start, String end, Integer current, Integer size);
}
