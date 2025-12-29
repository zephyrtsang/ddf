package com.yelink.dfs.open.v1.workOrder;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v1.workOrder.dto.WorkOrderPlanScheduleWriteBackDTO;
import com.yelink.dfs.service.order.WorkOrderPlanService;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * @author idea
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/work_orders/plan")
@Tag(name = "任务中心/V1/生产工单计划接口")
public class WorkOrderPlanOpenController extends BaseController {

    private WorkOrderPlanService workOrderPlanService;

    /**
     * 排程的回写
     *
     */
    @PostMapping("/schedule_write_back")
    @Operation(summary = "排程的回写工单计划")
    public Result<List<String>> scheduleWriteBack(@RequestBody @Validated WorkOrderPlanScheduleWriteBackDTO dto) {
        return Result.success(workOrderPlanService.scheduleWriteBack(dto));
    }


}
