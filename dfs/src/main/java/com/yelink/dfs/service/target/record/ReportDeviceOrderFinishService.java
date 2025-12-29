package com.yelink.dfs.service.target.record;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.target.record.ReportDeviceOrderFinishEntity;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-05-22 11:47
 */
public interface ReportDeviceOrderFinishService extends IService<ReportDeviceOrderFinishEntity> {

    /**
     * 获取完成时间记录列表
     *
     * @param start
     * @param end
     * @param current
     * @param size
     * @return
     */
    Page<ReportDeviceOrderFinishEntity> getList(Integer deviceId, String start, String end, Integer current, Integer size);

    /**
     * 添加完成时间记录
     *
     * @param entity
     */
    void addFinishRecord(ReportDeviceOrderFinishEntity entity);

    /**
     * 修改完成时间记录
     *
     * @param entity
     */
    void updateFinishRecord(ReportDeviceOrderFinishEntity entity);
}
