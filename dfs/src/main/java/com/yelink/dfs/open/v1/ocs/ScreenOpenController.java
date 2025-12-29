package com.yelink.dfs.open.v1.ocs;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.CycleEnum;
import com.yelink.dfs.entity.common.CommonState;
import com.yelink.dfs.entity.screen.dto.UnqualifiedSummaryDTO;
import com.yelink.dfs.entity.screen.vo.LineDirectAccessHourlyVO;
import com.yelink.dfs.entity.screen.vo.LineProductionVO;
import com.yelink.dfs.entity.screen.vo.MaterialDefectSummaryVO;
import com.yelink.dfs.entity.screen.vo.UnqualifiedVO;
import com.yelink.dfs.entity.screen.vo.WorkOrderDeviceVO;
import com.yelink.dfs.entity.screen.vo.WorkOrderProductionPlanVO;
import com.yelink.dfs.entity.target.TargetDictEntity;
import com.yelink.dfs.entity.target.TargetMethodEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.dto.BatchAndTargetValDTO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsSaleOrderMaterialMonthDTO;
import com.yelink.dfs.open.v1.ocs.constant.DeviceProductionEnum;
import com.yelink.dfs.open.v1.ocs.dto.LineProductionDTO;
import com.yelink.dfs.open.v1.ocs.dto.LineProductionSelectDTO;
import com.yelink.dfs.open.v1.ocs.dto.LineUnqualifiedSelectDTO;
import com.yelink.dfs.open.v1.ocs.dto.MaintainCountSelectDTO;
import com.yelink.dfs.open.v1.ocs.dto.TodayIndicatorsDTO;
import com.yelink.dfs.open.v1.ocs.dto.WorkOrderScreenListDTO;
import com.yelink.dfs.open.v1.ocs.dto.WorkOrderScreenPageDTO;
import com.yelink.dfs.open.v1.ocs.dto.WorkOrderScreenSelectDTO;
import com.yelink.dfs.open.v1.ocs.impl.WorkOrderScreenService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.energy.manage.DeviceCarbonConsumptionService;
import com.yelink.dfs.service.impl.target.metrics.MetricsSaleOrderMaterialDailyExtendService;
import com.yelink.dfs.service.target.TargetDictService;
import com.yelink.dfs.service.target.TargetMethodService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfscommon.constant.EnumDTO;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Description: ocs车间管理大屏
 * @Author:
 * @Date: 2022/1/26 15:36
 * @Version:1.0
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/ocs/screen")
@Tag(name = "指标中心/V1/ocs大屏接口")
public class ScreenOpenController extends BaseController {

    private WorkOrderScreenService workOrderScreenService;
    private MetricsSaleOrderMaterialDailyExtendService metricsSaleOrderMaterialDailyExtendService;
    private DeviceService deviceService;
    private TargetDictService targetDictService;
    private TargetModelService targetModelService;
    private TargetMethodService targetMethodService;
    private DeviceCarbonConsumptionService deviceCarbonConsumptionService;

    /**
     * 查询工单任务列表
     *
     * @param selectDTO
     * @return
     */
    @PostMapping("/work/order/today/task/list")
    @Operation(summary = "查询工单任务列表", description = "查询工单任务列表")
    public Result<WorkOrderScreenListDTO> workOrderTaskList(@RequestBody WorkOrderScreenSelectDTO selectDTO) {
        WorkOrderScreenListDTO dto = workOrderScreenService.getWorkOrderList(selectDTO);
        return Result.success(dto);
    }

    /**
     * 当天达成率
     * @param lineIds      产线id多个用逗号隔开
     * @param lineCodes    产线编码多个用逗号隔开           如果两个参数都要取交集
     * @return
     */
    @PostMapping("/work/order/today/complete/rate")
    @Operation(summary = "当天达成率", description = "当天达成率")
    public Result<WorkOrderScreenPageDTO> completeRate(@RequestParam(required = false) String lineIds,
                                                       @RequestParam(required = false) String lineCodes) {
        WorkOrderScreenPageDTO dto = workOrderScreenService.todayCompleteRate(lineIds,lineCodes);
        return Result.success(dto);
    }

    /**
     * 当天达成率：精简字段
     * @param lineIds      产线id多个用逗号隔开
     * @param lineCodes    产线编码多个用逗号隔开           如果两个参数都要取交集
     * @return
     */
    @PostMapping("/work/order/today/complete/rate/reduce")
    @Operation(summary = "当天达成率", description = "当天达成率")
    public Result<TodayIndicatorsDTO> completeRateReduce(@RequestParam(required = false) String lineIds,
                                                         @RequestParam(required = false) String lineCodes) {
        WorkOrderScreenPageDTO dto = workOrderScreenService.todayCompleteRate(lineIds, lineCodes);
        if (Objects.nonNull(dto)) {
            TodayIndicatorsDTO build = TodayIndicatorsDTO.builder()
                    .numerator(dto.getProduceQuantity())
                    .denominator(dto.getPlanQuantity())
                    .percentage(dto.getCompleteRate())
                    .build();
            return Result.success(build);
        }
        return Result.success(TodayIndicatorsDTO.builder().build());
    }

    /**
     * 当天直通率:精简字段
     * @param lineIds      产线id多个用逗号隔开
     * @param lineCodes    产线编码多个用逗号隔开           如果两个参数都要取交集
     * @return
     */
    @PostMapping("/work/order/today/through/rate/reduce")
    @Operation(summary = "当天直通率", description = "当天直通率")
    public Result<TodayIndicatorsDTO> todayThroughRateReduce(@RequestParam(required = false) String lineIds,
                                                             @RequestParam(required = false) String lineCodes) {
        WorkOrderScreenPageDTO dto = workOrderScreenService.todayThroughRate(lineIds, lineCodes);
        if (Objects.nonNull(dto)) {
            TodayIndicatorsDTO build = TodayIndicatorsDTO.builder()
                    .numerator( dto.getDirectAccessQuantity())
                    .denominator(dto.getProduceQuantity()+(dto.getUnqualifiedQuantity() == null ?0:dto.getUnqualifiedQuantity()))
                    .percentage(dto.getThroughRate())
                    .unqualifiedQuantity(dto.getUnqualifiedQuantity())
                    .build();
            return Result.success(build);
        }
        return Result.success(TodayIndicatorsDTO.builder().build());
    }

    /**
     * 当天直通率
     * @param lineIds      产线id多个用逗号隔开
     * @param lineCodes    产线编码多个用逗号隔开           如果两个参数都要取交集
     * @return
     */
    @PostMapping("/work/order/today/through/rate")
    @Operation(summary = "当天直通率", description = "当天直通率")
    public Result<WorkOrderScreenPageDTO> todayThroughRate(@RequestParam(required = false) String lineIds,
                                                           @RequestParam(required = false) String lineCodes) {
        WorkOrderScreenPageDTO dto = workOrderScreenService.todayThroughRate(lineIds, lineCodes);
        return Result.success(dto);
    }

    /**
     * 七日产量&直通率
     *
     * @return
     */
    @PostMapping("/work/order/seven/days/production/through/rate")
    @Operation(summary = "七日产量&直通率", description = "七日产量&直通率")
    public Result<List<WorkOrderScreenPageDTO>> sevenDaysThroughRate(@RequestParam(required = false) String lineIds) {
        List<WorkOrderScreenPageDTO> dtos = workOrderScreenService.sevenDaysThroughRate(lineIds);
        return Result.success(dtos);
    }

    /**
     * 今日各产线产出
     *
     * @return
     */
    @PostMapping("/work/order/today/line/production")
    @Operation(summary = "今日/本月各产线产出", description = "今日/本月各产线产出")
    public Result<PageResult<LineProductionDTO>> todayLineProduction(@RequestBody LineProductionSelectDTO selectDTO) {
        Page<LineProductionDTO> dtoPage = workOrderScreenService.todayLineProduction(selectDTO);
        return Result.success(dtoPage);
    }

    @PostMapping("/work/order/product/production")
    @Operation(summary = "今日/本月各产品产出", description = "今日/本月各产品产出")
    public Result<PageResult<LineProductionDTO>> productProduction(@RequestBody LineProductionSelectDTO selectDTO) {
        Page<LineProductionDTO> dtoPage = workOrderScreenService.productProduction(selectDTO);
        return Result.success(dtoPage);
    }

    /**
     * 今日不良类型分布
     *
     * @return
     */
    @GetMapping("/work/order/today/unqualified/types/sort")
    @Operation(summary = "今日不良类型分布", description = "今日不良类型分布")
    public Result<List<UnqualifiedVO>> todayUnqualifiedTypes(@RequestParam(required = false) String lineIds,
                                                             @RequestParam(required = false) Integer showCount,
                                                             @RequestParam(required = false) Integer countDay,
                                                             @RequestParam(required = false) String workOrderNumber) {
        List<UnqualifiedVO> vos = workOrderScreenService.todayUnqualifiedTypes(lineIds,showCount, countDay,workOrderNumber);
        return Result.success(vos);
    }

    /**
     * 查询销售订单月度生产进度
     *
     * @param selectDTO
     * @return
     */
    @PostMapping("/work/order/month/production/progress")
    @Operation(summary = "查询销售订单月度生产进度", description = "查询销售订单月度生产进度")
    public Result<PageResult<MetricsSaleOrderMaterialMonthDTO>> getSaleMonthProductionProgress(@RequestBody WorkOrderScreenSelectDTO selectDTO) {
        Page<MetricsSaleOrderMaterialMonthDTO> dto = metricsSaleOrderMaterialDailyExtendService.getSaleMonthProductionProgress(selectDTO);
        return Result.success(dto);
    }


    /**
     * 设备生产状态组件：
     *  关联设备的工单
     */
    @PostMapping("/work/order/device/production")
    @Operation(summary = "查询销售订单月度生产进度", description = "查询销售订单月度生产进度")
    public Result<PageResult<WorkOrderDeviceVO>> workOrderDeviceProduction(@RequestBody WorkOrderScreenSelectDTO selectDTO) {
        Page<WorkOrderDeviceVO> pageData = workOrderScreenService.workOrderDeviceProduction(selectDTO);
        return Result.success(pageData);
    }

    /**
     * 设备生产状态组件类型枚举
     */
    @GetMapping("/work/order/device/production/type")
    @Operation(summary = "设备生产状态组件类型枚举", description = "设备生产状态组件类型枚举")
    public Result<List<EnumDTO>> deviceProductionType() {
        return Result.success(DeviceProductionEnum.toList());
    }


    /**
     * 生产计划与进度
     */
    @PostMapping("/work/order/production/plan")
    @Operation(summary = "生产计划与进度", description = "生产计划与进度")
    public Result<Page<WorkOrderProductionPlanVO.WorkOrderInfoVO>> workOrderProductionPlan(@RequestBody WorkOrderScreenSelectDTO selectDTO) {
        Page<WorkOrderProductionPlanVO.WorkOrderInfoVO> pageData = workOrderScreenService.workOrderProductionPlan(selectDTO);
        Result<Page<WorkOrderProductionPlanVO.WorkOrderInfoVO>> success = Result.success();
        success.setData(pageData);
        return success;
    }

    /**
     * 生产产量:产线在时间段内每天的产出数
     */
    @PostMapping("/line/production")
    @Operation(summary = "生产产量", description = "生产产量")
    public Result<List<LineProductionVO>> lineProduction(@RequestBody LineProductionSelectDTO selectDTO) {
        List<LineProductionVO> list = workOrderScreenService.lineProduction(selectDTO);
        return Result.success(list);
    }

    /**
     * 不良分布:产线在时间段内 不良的数量
     */
    @PostMapping("/line/unqualified")
    @Operation(summary = "不良分布", description = "不良分布")
    public Result<List<UnqualifiedVO>> unqualified(@RequestBody LineUnqualifiedSelectDTO selectDTO) {
        List<UnqualifiedVO> list = workOrderScreenService.lineUnqualified(selectDTO);
        return Result.success(list);
    }

    /**
     * 查询设备指标列表
     * @return
     */
    @Operation(summary = "设备指标列表", description = "设备指标列表")
    @GetMapping("/device/target/list")
    public Result<BatchAndTargetValDTO> getTargetDetailsList(@RequestParam Integer deviceId,
                                                             @RequestParam String targetName,
                                                             @RequestParam Integer cycle,
                                                             @RequestParam(value = "startDate", required = false) String startDate,
                                                             @RequestParam(value = "endDate", required = false) String endDate) {
        BatchAndTargetValDTO dto = deviceService.getTargetDetailsList(deviceId, targetName, startDate, endDate, cycle);
        return Result.success(dto);
    }

    /**
     * 查询设备指标周期
     * @return
     */
    @Operation(summary = "查询设备指标周期", description = "查询设备指标周期")
    @GetMapping("/device/target/cycle")
    public Result<List<CommonState>> getCycleList() {
        CycleEnum[] values = CycleEnum.values();
        List<CommonState> cycleEnums = new ArrayList<>();
        for (CycleEnum cycleEnum : values) {
            cycleEnums.add(CommonState.builder().code(cycleEnum.getCode()).name(cycleEnum.getName()).build());
        }
        return Result.success(cycleEnums);
    }

    /**
     * 查询所有指标
     *
     * @return
     */
    @GetMapping("/target/list")
    public Result<List<TargetDictEntity>> getTargetList(@RequestParam(value = "modelType", required = false) String modelType,
                                                        @RequestParam(value = "modelId", required = false) Integer modelId) {
        List<String> methodCnames = new ArrayList<>();
        methodCnames.add("通过机器手环采集");
        methodCnames.add("自动采集");
        List<String> targetNames = targetModelService.lambdaQuery()
                .in(TargetModelEntity::getMethodCname, methodCnames)
                .eq(modelId != null, TargetModelEntity::getModelId, modelId)
                .list()
                .stream().map(TargetModelEntity::getTargetName).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(targetNames)) {
            return Result.success(new ArrayList<>());
        }
        List<TargetDictEntity> list = targetDictService.lambdaQuery()
                .in(TargetDictEntity::getTargetName, targetNames)
                .eq(StringUtils.isNotBlank(modelType), TargetDictEntity::getModelType, modelType)
                .list();
        return Result.success(list);
    }

    /**
     * 最近七天的趋势-每日维修数量
     */
    @PostMapping("/maintain/count")
    public Result<List<JSONObject>> maintainCount(@RequestBody MaintainCountSelectDTO selectDTO) {
        List<JSONObject> list = workOrderScreenService.maintainCount(selectDTO);
        return Result.success(list);
    }

    /**
     * 最近七天的趋势-每日维修合格数量
     */
    @PostMapping("/maintain/qualified/count")
    public Result<List<JSONObject>> maintainQualifiedCount(@RequestBody MaintainCountSelectDTO selectDTO) {
        List<JSONObject> list = workOrderScreenService.maintainQualifiedCount(selectDTO);
        return Result.success(list);
    }

    /**
     * 最近七天的趋势-每日维修报废数量
     */
    @PostMapping("/maintain/scrap/count")
    public Result<List<JSONObject>> maintainScrapCount(@RequestBody MaintainCountSelectDTO selectDTO) {
        List<JSONObject> list = workOrderScreenService.maintainScrapCount(selectDTO);
        return Result.success(list);
    }

    /**
     * 各个产品中 各不良项的TOP5统计
     */
    @PostMapping("/unqualified/summary/material-defect")
    public Result<MaterialDefectSummaryVO> unqualifiedSummary(@RequestBody UnqualifiedSummaryDTO dto) {
        MaterialDefectSummaryVO results = workOrderScreenService.unqualifiedSummary(dto);
        return Result.success(results);
    }

    @PostMapping("/line/direct-access/hourly")
    public Result<List<LineDirectAccessHourlyVO>> lineDirectAccessHourly(@RequestBody UnqualifiedSummaryDTO dto) {
        return Result.success(workOrderScreenService.lineDirectAccessHourly(dto));
    }

    @GetMapping("/device/target/carbon-list")
    public Result<BatchAndTargetValDTO> targetCarbonDayList(@RequestParam Integer deviceId,
                                                             @RequestParam(value = "startDate") String startDate,
                                                             @RequestParam(value = "endDate") String endDate) {
        BatchAndTargetValDTO dto = deviceCarbonConsumptionService.carbonDayList(String.valueOf(deviceId), startDate, endDate);
        return Result.success(dto);
    }
}
