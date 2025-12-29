package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.EuiOccupyEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;

import java.util.Date;


/**
 * Service
 *
 * @author zhuang
 * @Date 2022-01-07 11:20
 */
public interface EuiOccupyService extends IService<EuiOccupyEntity> {

    /**
     * 插入计数器占用时间段
     *
     * @param entity
     * @param now
     */
    void insertEuiOccupy(WorkOrderEntity entity, Date now);

    /**
     * 填充结束时间
     *
     * @param entity
     * @param now
     */
    void updateEuiOccupy(WorkOrderEntity entity, Date now);

    /**
     * 开工时更新开工时间，更新自动计数及每日工单数
     *
     * @param workOrderEntity
     */
    void updateInvestTimeWhenReport(WorkOrderEntity workOrderEntity);

}

