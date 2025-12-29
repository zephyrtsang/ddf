package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.WorkOrderFileEntity;

import java.util.List;


/**
 * Service
 *
 * @author xiong
 * @Date 2022-01-05 09:52
 */
public interface WorkOrderFileService extends IService<WorkOrderFileEntity> {
    /**
     * 通过工单id找到所有关联的附件
     *
     * @param workOrderId
     * @return
     */
    List<WorkOrderFileEntity> getEntityByWorkOrderId(Integer workOrderId);
}
