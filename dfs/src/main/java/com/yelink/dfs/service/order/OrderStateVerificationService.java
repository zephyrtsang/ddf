package com.yelink.dfs.service.order;


import com.yelink.dfs.entity.order.vo.WorkOrderBatchEditVO;
import com.yelink.dfscommon.entity.dfs.dto.OrderSelectReq;

import java.util.List;

/**
 * 订单状态验证服务
 * 
 * @author system
 * @date 2025/8/28
 */
public interface OrderStateVerificationService {
    
    /**
     * 批量编辑前状态校验
     * 
     * @param dto 查询条件
     * @return 验证通过的ID列表
     */
    List<WorkOrderBatchEditVO> orderStatesVerify(OrderSelectReq dto);
}
