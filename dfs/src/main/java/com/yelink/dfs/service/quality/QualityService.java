package com.yelink.dfs.service.quality;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.quality.QualityEntity;

import java.util.List;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-10 17:00
 */
public interface QualityService extends IService<QualityEntity> {

    /**
     * 获取工单列表(远程调用)
     *
     * @param
     * @return
     */
    List<WorkOrderEntity> getWorkOrderList();

    /**
     * 获取
     *
     * @param current
     * @param size
     * @param workOrder
     * @return
     */
    Page<QualityEntity> selectList(Integer current, Integer size, String workOrder);

    /**
     * 获取详细信息
     *
     * @param id
     * @return
     */
    QualityEntity getEntityById(Integer id);
}
