package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.order.WorkOrderHourlySumEntity;
import com.yelink.dfs.mapper.order.WorkOrderHourlySumMapper;
import com.yelink.dfs.service.order.WorkOrderHourlySumService;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author shiqidi
 */
@Service
@AllArgsConstructor
public class WorkOrderHourlySumServiceImpl extends ServiceImpl<WorkOrderHourlySumMapper, WorkOrderHourlySumEntity> implements WorkOrderHourlySumService {

    @Override
    public List<WorkOrderHourlySumEntity> getLast2(String workOrderNumber, Date recordTime) {
        return lambdaQuery()
                .eq(WorkOrderHourlySumEntity::getWorkOrderNumber, workOrderNumber)
                .le(recordTime != null, WorkOrderHourlySumEntity::getRecordTime, recordTime)
                .orderByDesc(WorkOrderHourlySumEntity::getRecordTime)
                .orderByDesc(WorkOrderHourlySumEntity::getId)
                .last("limit 2 ")
                .list();
    }
}
