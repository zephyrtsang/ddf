package com.yelink.dfs.inner;

import com.yelink.dfs.entity.order.WorkOrderPlanEntity;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.order.WorkOrderPlanService;
import com.yelink.dfscommon.api.dfs.WorkOrderPlanInterface;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;

/**
 * @author Chen
 * @description: Shift接口
 * @time 2021/7/9 12:01
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerWorkOrderPlanController implements WorkOrderPlanInterface {

    private final WorkOrderPlanService workOrderPlanService;
    private final DictService dictService;

    /**
     * 获取
     * @param date
     * @return
     */
    @Override
    public ResponseData getPlanQuantityByDate(Long date) {
        if (date == null) {
            return ResponseData.success(null);
        }
        Date recordDate = dictService.getRecordDate(new Date(date));
        List<WorkOrderPlanEntity> workOrderPlans = workOrderPlanService.lambdaQuery()
                .select(WorkOrderPlanEntity::getWorkOrderNumber, WorkOrderPlanEntity::getPlanQuantity, WorkOrderPlanEntity::getTime)
                .eq(WorkOrderPlanEntity::getTime, recordDate)
                .list();
        double sum = workOrderPlans.stream().filter(o -> o.getPlanQuantity() != null).mapToDouble(WorkOrderPlanEntity::getPlanQuantity).sum();
        return ResponseData.success(sum);
    }
}
