
package com.yelink.dfs.config.unit;

import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfscommon.cache.RedisCache;
import com.yelink.dfscommon.common.unit.config.UnitCodeFormatter;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * 自定义单位格式化
 * @author idea
 */
@Component
public class WorkOrder2MaterialFormatter implements UnitCodeFormatter {

    @Resource
    private WorkOrderService workOrderService;

    @Override
    @RedisCache(prefix = "UNIT:WO2M", timeOut = 15, timeUnit = TimeUnit.MINUTES)
    public String format(String originCode) {
        WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(originCode);
        return Optional.ofNullable(workOrder).map(WorkOrderEntity::getMaterialCode).orElse(null);
    }
}
