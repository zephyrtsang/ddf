package com.yelink.dfs.service.impl.target.limit;

import com.yelink.dfs.constant.target.TargetLimitActionEnum;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.event.LimitWorkOrderDayCountDeleteEvent;
import com.yelink.dfs.event.LimitWorkOrderDayCountUpdateEvent;
import com.yelink.dfs.event.listener.LimitWorkOrderDayCountListener;
import com.yelink.dfs.service.datax.DataxProductOrderMaterialService;
import com.yelink.dfs.service.datax.DataxSaleOrderMaterialService;
import com.yelink.dfs.service.datax.DataxSaleOrderService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 工单指标限制器
 * @author idea
 */
@Service
@Slf4j
public class SaleOrderTargetLimitHandler extends AbstractTargetLimitHandler implements LimitWorkOrderDayCountListener {

    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private DataxSaleOrderService dataxSaleOrderService;
    @Resource
    private DataxSaleOrderMaterialService dataxSaleOrderMaterialService;

    @Override
    protected String uniName() {
        return "SA";
    }

    @Override
    public void dayCountUpdateListener(LimitWorkOrderDayCountUpdateEvent event) {
        // 工单更新的时候， 刷新他的上层订单的更新时间
        if(event.getOldEntity() == null) {
            return;
        }
        WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(event.getOldEntity().getWorkOrderNumber());
        if(workOrder != null && !StringUtils.isEmpty(workOrder.getSaleOrderNumber())) {
            redisTemplate.opsForValue().set(
                    buildRedisPrefix(TargetLimitActionEnum.UPDATE, workOrder.getSaleOrderNumber()),
                    DateUtil.dateTimeStr(new Date())
            );
        }
    }

    @Override
    public void dayCountDeleteListener(LimitWorkOrderDayCountDeleteEvent event) {
        // 什么都不做了，因为没啥影响
    }

    @Override
    protected Collection<OriginData> buildLatestData() {
        Map<String, OriginData> collect = Stream.concat(
                        dataxSaleOrderService.list().stream().map(e -> OriginData.builder().code(e.getSaleOrderNumber()).updateTime(e.getUpdateTime()).build()),
                        dataxSaleOrderMaterialService.list().stream().map(e -> OriginData.builder().code(e.getSaleOrderNumber()).updateTime(e.getUpdateTime()).build())
                ).filter(e -> e.getUpdateTime() != null)
                .collect(Collectors.toMap(OriginData::getCode, Function.identity(), (v1, v2) -> v1.getUpdateTime().after(v2.getUpdateTime())? v1 : v2));
        return collect.values();
    }
}
