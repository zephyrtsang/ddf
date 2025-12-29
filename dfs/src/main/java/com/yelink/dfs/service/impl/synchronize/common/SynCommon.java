package com.yelink.dfs.service.impl.synchronize.common;

import com.yelink.dfs.entity.order.dto.WorkOrderSyncDTO;
import com.yelink.dfscommon.api.synchronize.SynchronizeInterface;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author huangxiaocheng
 * @description: 系统同步公共逻辑
 * @time 2021/8/27 12:21
 */
@AllArgsConstructor
@Component
@Slf4j
public class SynCommon {
    private SynchronizeInterface synchronizeInterface;


    /**
     * 插入工单数据
     *
     * @param workOrderEntity
     * @return
     */
    public ResponseData insertWorkOrder(WorkOrderSyncDTO workOrderEntity) {
        return synchronizeInterface.insertWorkOrder(workOrderEntity);
    }


}
