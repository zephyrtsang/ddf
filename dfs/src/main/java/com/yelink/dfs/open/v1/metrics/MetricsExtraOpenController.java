package com.yelink.dfs.open.v1.metrics;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.capacity.vo.CapacityVO;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.reporter.dto.CodeReportAccessDTO;
import com.yelink.dfs.service.capacity.CapacityService;
import com.yelink.dfs.service.code.CodeReportService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;


@Slf4j
@RestController
@RequestMapping("/v1/open/metrics/extra")
@Tag(name = "指标中心/V1/指标补充接口")
public class MetricsExtraOpenController extends BaseController {

    @Resource
    private CodeReportService codeReportService;
    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private CapacityService capacityService;


    @Operation(summary = "批量查：扫码直通率")
    @PostMapping("/access_quantity_map")
    public Result<Map<String, Integer>> accessQuantityMap(@RequestBody CodeReportAccessDTO dto) {
        return Result.success(codeReportService.accessQuantityMap(dto));
    }

    @Operation(summary = "根据关联单据号批量查：扫码直通率")
    @PostMapping("/access_quantity_map/by_relationNumbers")
    public Result<Map<String, Integer>> accessQuantityMap(@RequestBody List<String> relationNumbers) {
        return Result.success(codeReportService.accessQuantityMap(relationNumbers));
    }

    @Operation(summary = "批量查：工单的理论工时")
    @PostMapping("/work_order_theory_hour_map")
    public Result<Map<String, Double>> workOrderTheoryHourMap(@RequestBody List<String> workOrderNumbers) {
        return Result.success(workOrderService.workOrderNumberTheoryHourMap(workOrderNumbers));
    }

    @Operation(summary = "过滤出最后一道工序的工单", description = "如果元素不存在工序则默认存在最后一道工序")
    @PostMapping("/filter_last_procedure_work_orders")
    public Result<List<WorkOrderEntity>> filterLastProcedureWorkOrders(@RequestBody List<WorkOrderEntity> workOrders) {
        return Result.success(workOrderService.filterLastProcedureWorkOrders(workOrders));
    }

    @Operation(summary = "批量获取生产工单的产能", description = "如果找不到， 则向上找。 规则： 产线+物料 产能 -> 默认产线产能 -> 默认工厂产能")
    @PostMapping("/get_work_order_list_capacity")
    public Result<Map<String, CapacityVO>> getWorkOrderListCapacity(@RequestBody List<WorkOrderEntity> workOrders) {
        return Result.success(capacityService.getWorkOrderListCapacity(workOrders));
    }
}



