package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.WorkOrderHourlySumEntity;

import java.util.Date;
import java.util.List;


/**
 * Service
 *
 * @author shiqidi
 */
public interface WorkOrderHourlySumService extends IService<WorkOrderHourlySumEntity> {
    /**
     * 获取记录时间前（包含）的最近两条数据
     * @param workOrderNumber 工单号
     * @param recordTime 记录时间
     * @return 快照列表
     */
    List<WorkOrderHourlySumEntity> getLast2(String workOrderNumber, Date recordTime);
}
