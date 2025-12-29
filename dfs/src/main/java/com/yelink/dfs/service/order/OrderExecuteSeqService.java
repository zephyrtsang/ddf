package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.OrderExecuteSeqEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;

import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/11/4
 */
public interface OrderExecuteSeqService extends IService<OrderExecuteSeqEntity> {

    /**
     * 更新工单排序
     *
     * @param workOrderEntity
     */
    void updateOrderExecuteSeq(WorkOrderEntity workOrderEntity);

    List<String> getCalOrder(Integer deviceId, Integer lineId, Boolean limitOne);

    String getCalOrderByLineId( Integer lineId);
    String getCalOrderByDeviceId(Integer deviceId);

    /**
     * 通过产线获取占有计数器的工单
     *
     * @param lineId
     * @return
     */
    String getOccupyOrderByLineId(Integer lineId);

    /**
     * 通过设备获取占有计数器的工单
     * @param deviceId
     * @return
     */
    String getOccupyOrderByDeviceId(Integer deviceId);
}
