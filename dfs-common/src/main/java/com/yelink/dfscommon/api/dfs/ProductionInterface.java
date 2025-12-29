package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.ProductionReqDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zengzhengfu
 * @description: 调用dfs对内统一接口
 * @time 2021/3/6 17:35
 */
@FeignClient(value = "dfs", path = "/api")
public interface ProductionInterface {

    /**
     * 更新output表
     *
     * @param count
     * @param recordDate
     */
    @PutMapping("/inner/production/output/save")
    void saveOrUpdateRecordOutPut(@RequestParam(value = "count") Double count, @RequestParam(value = "recordDate") Long recordDate);


    /**
     * 获取正在生产工单
     *
     * @param lineId
     * @return
     */
    @GetMapping("/inner/production/work/one/in/work")
    ResponseData getLineCurrentWorkOrder(@RequestParam(value = "lineId") Integer lineId);


    /**
     * 获取工序节拍列表
     *
     * @param lineId
     * @return
     */
    @GetMapping("/inner/production/list/fac/beat")
    ResponseData listFacBeat(@RequestParam(value = "lineId") Integer lineId);

    /**
     * 获取产线今日数据
     *
     * @param lineId
     * @return
     */
    @GetMapping("/inner/production/line/today/data")
    ResponseData getLineTodayData(@RequestParam(value = "lineId", required = false) Integer lineId);

    /**
     * 获取车间今日数据
     *
     * @param gridId
     * @return
     */
    @GetMapping("/inner/production/grid/today/data")
    ResponseData getGridTodayData(@RequestParam(value = "gridId") Integer gridId);

    /**
     * 通过车间id获取产线计划完成率
     *
     * @param gridId
     * @return
     */
    @GetMapping("/inner/production/grid/plan/complete")
    ResponseData getGridCompletionRate(@RequestParam(value = "gridId") Integer gridId);

    /**
     * 通过车间id获取产线OEE、良率
     *
     * @param gridId
     * @return
     */
    @GetMapping("/inner/production/grid/oee")
    ResponseData getOeeListByGridId(@RequestParam(value = "gridId") Integer gridId);

    /**
     * 通过车间id获取产线停机次数、时长
     *
     * @param gridId
     * @return
     */
    @GetMapping("/inner/production/grid/stop/count")
    ResponseData getLineStopCountAndTime(@RequestParam(value = "gridId") Integer gridId);

    /**
     * 获取成品的产出,TOP5
     *
     * @param grid 产线组即车间,不传查全部
     * @return ResponseData
     */
    @GetMapping("/inner/production/output/top")
    ResponseData getOutputTop(@RequestParam(required = false) Integer grid);

    /**
     * 获取成品的产出,按物料分类,TOP5
     *
     * @param grid
     * @return
     */
    @GetMapping("/inner/production/output/type/top")
    ResponseData getOutputTypeTop(@RequestParam Integer grid);

    /**
     * 获取各个产线，当月的故障时长小时数
     *
     * @param grid 产线组即车间,不传查全部
     * @return ResponseData
     */
    @GetMapping("/inner/production/all/line/stop/time")
    ResponseData getAllLineStopTime(@RequestParam(required = false) Integer grid);

    /**
     * 所有产线当天的需完成数、已完成数、当天的完成率、当天的不良率
     *
     * @return
     */
    @GetMapping("/inner/production/all/line/today/data")
    ResponseData getAllLineTodayData();

    /**
     * 今日各产线产出
     *
     * @param grid 产线组即车间,不传查全部
     * @return ResponseData
     */
    @GetMapping("/inner/production/all/line/today/completed")
    ResponseData getAllLineTodayCompleted(@RequestParam(required = false) Integer grid);

    /**
     * 今日各产线的OEE、不良率、故障次数、故障时长
     *
     * @return
     */
    @GetMapping("/inner/production/all/line/today/oee")
    ResponseData getAllLineOee(@RequestParam(required = false) Integer grid);

    /**
     * 工厂所有产线产线的当月产出数
     *
     * @param grid 产线组即车间,不传查全部
     * @return ResponseData
     */
    @GetMapping("/inner/production/all/line/month/completed")
    ResponseData getAllLineMonthCompleted(@RequestParam(required = false) Integer grid);

    /**
     * 工厂所有产线的当月故障次数占比
     *
     * @param grid 产线组即车间,不传查全部
     * @return ResponseData
     */
    @GetMapping("/inner/production/all/line/month/stop/count")
    ResponseData getAllLineMonthStopCount(@RequestParam(required = false) Integer grid);

    /**
     * 今日各不良项的占比,top5
     *
     * @param grid 不传查全部
     * @return
     */
    @GetMapping("/inner/production/unqualified/top")
    ResponseData getUnqualifiedTop(@RequestParam(required = false) Integer grid,@RequestParam(required = false, value = "1") Integer countDay);


    /**
     * 统计七天内产量
     *
     * @return
     */
    @GetMapping("/inner/production/days/output")
    ResponseData getDaysOutput();

    /**
     * 获取充气达标率
     *
     * @param lineId
     * @param targetName
     * @return
     */
    @GetMapping("/inner/compliance/rate")
    ResponseData getInflationComplianceRate(@RequestParam(required = false) Integer lineId, @RequestParam(required = false)  String targetName);


    /**
     * 通过车间id和时间范围获取获取产线产出
     *
     * @param gridId
     * @return
     */
    @GetMapping("/inner/production/grid/line/output")
    ResponseData getLineOutputByGrid(@RequestParam(value = "gridId") Integer gridId,
                                     @RequestParam(value = "timeRange") String timeRange);

    /**
     * 通过产线id和时间范围获取获取产线设备故障
     *
     * @param lineId
     * @param timeRange
     * @return
     */
    @GetMapping("/inner/production/line/device/fault")
    ResponseData getLineDeviceFaults(@RequestParam(value = "lineId") Integer lineId,
                                     @RequestParam(value = "timeRange") String timeRange);

    /**
     * 获取工单每日产出列表
     *
     * @param dto
     * @return
     */
    @GetMapping("/inner/production/workOrder/day/count/list")
    ResponseData getWorkOrderDayCountList(@RequestBody ProductionReqDTO dto);

    /**
     * 获取计划数
     *
     * @param dto
     * @return
     */
    @GetMapping("/inner/production/workOrder/planQuantity")
    ResponseData getPlanQuantity(@RequestBody ProductionReqDTO dto);

    /**
     * 获取某天产出数
     *
     * @param dto
     * @return
     */
    @RequestMapping("/inner/production/day/count")
    ResponseData getCompletedByDate(@RequestBody ProductionReqDTO dto);

    /**
     * 获取指定日期之后的产出记录
     *
     * @param gridId
     * @param dateAfter
     * @return
     */
    @GetMapping("/inner/production/grid/output")
    ResponseData getGridOutputAfterDate(@RequestParam(value = "gridId", required = false) Integer gridId,
                                        @RequestParam(value = "dateAfterStr") Long dateAfter);

    /**
     * 获取指定日期之后的OEE记录
     *
     * @param gridId
     * @param dateAfter
     * @return
     */
    @GetMapping("/inner/production/grid/day/oee")
    ResponseData getGridOeeAfterDate(@RequestParam(value = "gridId", required = false) Integer gridId,
                                     @RequestParam(value = "dateAfterStr") Long dateAfter);

    /**
     * 车间七日良率数据
     *
     * @param gridId
     * @return
     */
    @GetMapping("/inner/production/grid/yield")
    ResponseData getYield(@RequestParam Integer gridId);

    /**
     * 车间产线当日数据
     *
     * @param gridId
     * @param lineIds
     * @return
     */
    @GetMapping("/inner/production/grid/line/today/data")
    ResponseData gridLineTodayData(@RequestParam Integer gridId,
                                   @RequestParam String lineIds);
}
