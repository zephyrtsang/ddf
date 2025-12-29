package com.yelink.dfs.open.v1.workOrder;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.model.dto.ScheduleDTO;
import com.yelink.dfs.entity.order.dto.WorkOrderScheduleDTO;
import com.yelink.dfs.entity.order.dto.WorkOrderScheduleSelectDTO;
import com.yelink.dfs.entity.order.dto.WorkOrderScheduleTotalDTO;
import com.yelink.dfs.service.order.WorkOrderScheduleService;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
@RequestMapping("/v1/open/work_orders/schedule")
@Tag(name = "任务中心/V1/工单排程接口")
public class WorkOrderScheduleOpenController extends BaseController {

    private WorkOrderScheduleService workOrderScheduleService;

    /**
     * 获取工作中心下待排产工单列表
     * @return
     */
    @PostMapping("/list/pending")
    public Result<List<WorkOrderScheduleDTO>> listWorkOrderPending(@RequestBody WorkOrderScheduleSelectDTO workOrderScheduleSelectDTO){
        return Result.success(workOrderScheduleService.listWorkOrderPending(workOrderScheduleSelectDTO));
    }

    /**
     * 获取生产基本单元下已排产工单列表
     *
     * @return
     */
    @PostMapping("/list/already")
    public Result<List<WorkOrderScheduleTotalDTO>> listWorkOrderAlready(@RequestBody ScheduleDTO scheduleBasicUnitDTOS) {
        return Result.success(workOrderScheduleService.listWorkOrderAlready(scheduleBasicUnitDTOS.getScheduleBasicUnitDTOS(), scheduleBasicUnitDTOS.getPlanStartTime(), scheduleBasicUnitDTOS.getPlanEndTime(), scheduleBasicUnitDTOS.getScheduleList()));
    }

}
