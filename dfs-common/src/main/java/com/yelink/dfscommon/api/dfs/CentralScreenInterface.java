package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.screen.WorkOrderProcedureCountDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 中央大屏调用统一接口
 *
 * @author sunwu
 * @Date 2022/5/26 18:46
 */
@FeignClient(value = "dfs", path = "/api")
public interface CentralScreenInterface {

    /**
     * 计划与完成率
     * 订单计划数、订单完成数、计划完成率、累计不良率
     * 今日计划数、今日完成数、今日完成率、今日不良率
     *
     * @param gridId gridId
     * @return
     */
    @GetMapping("/inner/central/work/order/schedule/completion")
    ResponseData workOrderScheduleCompletionRate(@RequestParam(required = false) Integer gridId);

    /**
     * 计划与完成率
     * 订单计划数、订单完成数、计划完成率、累计不良率
     * 今日计划数、今日完成数、今日完成率、今日不良率
     * 订单入库数/今日入库数
     * 入库数：入库的数量
     *
     * @return ResponseData
     */
    @GetMapping("/inner/central/scheduleCompletionRate")
    ResponseData scheduleCompletionRate();

    /**
     * 状态总览
     * 订单完成率（生产订单）
     * 产量完成率，合格率
     * 今日产出数
     *
     * @return ResponseData
     */
    @GetMapping("/inner/central/statusOverview")
    ResponseData statusOverview();

    /**
     * 生产计划与进度 - 订单列表
     * 所有生效状态的生产订单和当前完成状态的生产订单列表
     *
     * @param current current
     * @param size    size
     *                filterErr表示是否展示异常订单，TURE是展示，false不展示
     * @return ResponseData
     */
    @GetMapping("/inner/central/listProductionOrder")
    ResponseData listProductionOrder(@RequestParam(value = "current") Integer current,
                                     @RequestParam(value = "size") Integer size,
                                     @RequestParam(required = false) String gridCode,
                                     @RequestParam(required = false,defaultValue = "true") Boolean filterErr);

    /**
     * 生产计划与进度 - 订单详情
     *
     * @param orderId orderId
     * @return
     */
    @GetMapping("/inner/central/productionOrderDetail")
    ResponseData productionOrderDetail(@RequestParam(value = "orderId") Integer orderId);

    /**
     * 检验不良top5
     *
     * @param timeRange 周期："day", "当日";"week", "本周";
     * @param inspectionSheetType 送检类型
     * @param gridIds 车间id,多个逗号分割
     * @return
     */
    @GetMapping("/inner/central/inspectSheetDefectTop5")
    ResponseData inspectSheetDefectTop5(@RequestParam String timeRange,
                                        @RequestParam(required = false) Integer inspectionSheetType,
                                        @RequestParam(required = false) String gridIds);


    /**
     * 工单统计数
     *
     * @param gridIds 车间id,多个逗号分割
     * @param maintainTypes 维修类型
     * @return
     */
    @GetMapping("/inner/central/workOrderStatistics")
    ResponseData workOrderStatistics(@RequestParam(required = false) String gridIds,
                                     @RequestParam(required = false) String maintainTypes);

    /**
     * 七天送检单合格率
     *
     * @param sheetTypes
     * @param gridId
     * @return
     */
    @GetMapping("/inner/central/inspect/sheet/pass/rate")
    ResponseData inspectSheetPassRate(@RequestParam(value = "sheetTypes") String sheetTypes,
                                      @RequestParam(value = "gridId", required = false) Integer gridId);

    /**
     * 产品工单计划与进度
     *
     * @param current
     * @param size
     * @param gridIds
     * @return
     */
    @GetMapping("/inner/central/workOrderPlanAndProgress")
    ResponseData workOrderPlanAndProgress(@RequestParam Integer current,
                                          @RequestParam Integer size,
                                          @RequestParam(required = false) String gridIds);
    /**
     * 产线工位生产情况
     *
     * @param gridIds
     * @return
     */
    @GetMapping("/inner/central/facProductionDetail")
    ResponseData facProductionDetail(@RequestParam(required = false) String gridIds);

    /**
     * 获取出勤信息
     *
     * @return
     */
    @GetMapping("/inner/get/attendance/info")
    ResponseData getAttendanceInfo(@RequestParam(required = false) String lineIds,@RequestParam(required = false) String lineCodes);

    /**
     * 人员产出变化趋势组件
     * 产出工时 + 在岗人数
     *
     * @param lineIds
     * @return
     */
    @GetMapping("/inner/personnel/output/change/trend")
    ResponseData personnelOutputChangeTrend(@RequestParam(required = false) String lineIds);

    /**
     * 生产效率组件
     *
     * @param lineIds
     * @return
     */
    @GetMapping("/inner/list/work/production/efficiency")
    ResponseData listWorkProductionEfficiency(@RequestParam(required = false) String lineIds,
                                              @RequestParam(required = false) String workOrderStates);


    /**
     * 今日每小时检验不良和合格率
     *
     * @return
     */
    @GetMapping("/inner/central/today/unqualified/times")
    ResponseData todayUnqualifiedTimes(@RequestParam(required = false)String workOrderNumber);

    /**
     * 今日不良类型分布
     *
     * @return
     */
    @GetMapping("/inner/central/today/unqualified/types/sort")
    ResponseData todayUnqualifiedTypes(@RequestParam(required = false) String lineIds);

    /**
     * 今日不良产品分布
     *
     * @return
     */
    @GetMapping("/inner/central/today/unqualified/materials/sort")
    ResponseData todayUnqualifiedMaterials(@RequestParam(required = false) String lineIds);

    /**
     * 当日24小时每小时合格率
     *
     * @param workOrderNumbers
     * @return
     */
    @GetMapping("/inner/central/today/per/hour/pass/rate")
    ResponseData todayPerHourPassRate(@RequestParam(required = false) String lineIds,
                                      @RequestParam(required = false) String workOrderNumbers);

    /**
     * 每日不合格波动图
     *
     * @param lineIds
     * @return
     */
    @GetMapping("/inner/central/unqualified/per/day")
    ResponseData getUnqualifiedPerDay(@RequestParam(required = false) String lineIds);

    /**
     * 每日不合格波动图
     *
     * @param lineIds
     * @return
     */
    @GetMapping("/inner/central/month/unqualified/types")
    ResponseData monthUnqualifiedTypes(@RequestParam(required = false) String lineIds);

    /**
     * 告警统计(每自然月)： 设备
     * @param lineIds 产线id 列表
     * @return 出参
     */
    @GetMapping("/inner/central/month/alarm/device/statistics")
    ResponseData monthAlarmDeviceStatistics(@RequestParam(required = false) String lineIds);

    /**
     * 告警统计(每自然月)： 工位
     * @param lineIds 产线id 列表
     * @return 出参
     */
    @GetMapping("/inner/central/month/alarm/facility/statistics")
    ResponseData monthAlarmFacilityStatistics(@RequestParam(required = false) String lineIds);

    /**
     * 告警统计(7天)： 产线
     * @param lineIds 产线id 列表
     * @return 出参
     */
    @GetMapping("/inner/central/week/alarm/line/statistics")
    ResponseData weekAlarmLineStatistics(@RequestParam(required = false) String lineIds);

    /**
     * 工单工序过站统计
     *
     * @param gridIds
     * @return
     */
    @GetMapping("/inner/central/workOrder/fac/procedure/count")
    ResponseData workOrderProcedureCount(@RequestParam(required = false) String gridIds);

    /**
     *
     * @param gridIds
     * @return
     */
    @GetMapping("/inner/central/workOrder/fac/procedure/count/today")
    ResponseData workOrderProcedureCountToday(@RequestParam(required = false) String gridIds);

    /**
     * 工单工序过站统计
     * @param dto 入参
     * @return
     */
    @PostMapping("/inner/workOrder/procedure/count/today")
    ResponseData workOrderProcedureCountToday2(@RequestBody WorkOrderProcedureCountDTO dto);
}
