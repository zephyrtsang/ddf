package com.yelink.dfs.service.work.calendar;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.work.calendar.WorkCalendarDownEntity;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-09-24 10:49
 */
public interface WorkCalendarDownService extends IService<WorkCalendarDownEntity> {

    /**
     * 获取列表
     *
     * @param modelType
     * @param instanceId
     * @param current
     * @param size
     * @return
     */
    Page<WorkCalendarDownEntity> getList(String modelType, Integer instanceId, Integer current, Integer size);

    /**
     * 通过实例编码和类型获取列表
     *
     * @param modelType
     * @param instanceCode
     * @param current
     * @param size
     * @return
     */
    Page<WorkCalendarDownEntity> getListByTypeAndCode(String modelType, String instanceCode, Integer current, Integer size);

    /**
     * 详情
     *
     * @param downId
     * @return
     */
    WorkCalendarDownEntity getDetailById(Integer downId);

    /**
     * 新增
     *
     * @param entity
     */
    void addCalendarDown(WorkCalendarDownEntity entity);

    /**
     * 编辑
     *
     * @param entity
     */
    void updateCalendarDown(WorkCalendarDownEntity entity);

    /**
     * 删除
     *
     * @param downId
     */
    void remove(Integer downId);

}
