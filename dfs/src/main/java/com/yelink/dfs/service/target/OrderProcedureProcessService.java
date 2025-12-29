package com.yelink.dfs.service.target;

/**
 * @author zhuang
 * @date 2021/7/6 12:00
 */
public interface OrderProcedureProcessService {

    /**
     * 通过工单报工触发生产订单计算工序进度
     *
     * @param workOrderId
     */
    void setProgressByWorkOrderNumber(Integer workOrderId);
}
