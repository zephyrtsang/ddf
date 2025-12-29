package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author huangxiaocheng
 * @description: 调用大屏统一接口
 * @time 2021/7/13 10:48
 */
@FeignClient(value = "dfs", path = "/api")
public interface HomeScreenInterface {
    /**
     * 根据状态获取非父工单
     *
     * @return
     * @author
     */
    @RequestMapping("/home/workerOrder/list")
    ResponseData listWorkOrderByState();

    /**
     * 根据物料编码拿到物料数据
     *
     * @param code
     * @return
     */
    @RequestMapping("/home/material/get")
    ResponseData getMaterialBycode(@RequestParam String code);

    /**
     * 获取deviceId不为空的告警信息
     *
     * @return
     */
    @RequestMapping("/home/alarm/not/null/list")
    ResponseData listAlarmDeviceNotNUll();

    /**
     * @param code
     * @return
     */
    @RequestMapping("/home/device/get")
    ResponseData getDeviceByCode(@RequestParam String code);

    /**
     * @param workOrderNum
     * @return
     */
    @RequestMapping("/home/work/order/get")
    ResponseData getWorkOrederByNum(@RequestParam String workOrderNum);

    /**
     * 根据最后一台设备，获取今年数据
     *
     * @param instanceIdList
     * @return
     */
    @RequestMapping("/home/finish/count/year")
    ResponseData getFinishCountInThisYear(@RequestBody List<Integer> instanceIdList);

    /**
     * 获取所有设备
     *
     * @return
     */
    @RequestMapping("/home/device/list")
    ResponseData deviceList();

    /**
     * 获取设备手动采集指标的当天数据
     *
     * @param dateString
     * @param instanceIdList
     * @return
     */
    @RequestMapping("/home/device/finish/count/day")
    ResponseData getManualCollectionOnDay(@RequestParam String dateString, @RequestParam List<Integer> instanceIdList);

    /**
     * 根据model中文名拿到model
     *
     * @param modelName
     * @return
     */
    @RequestMapping("/home/model/get")
    ResponseData getModelByName(@RequestParam String modelName);

    /**
     * 根据modelId拿到产线
     *
     * @param modelId
     * @return
     */
    @RequestMapping("/home/line/get")
    ResponseData listLineByModelId(@RequestParam Integer modelId);


    /**
     * 获取产线下所有设备信息
     *
     * @param productionLineId 产线id
     * @return
     */
    @RequestMapping("/home/device/listByLine")
    ResponseData deviceByLineId(@RequestParam Integer productionLineId);

    /**
     * 查询所有父工单
     *
     * @return
     * @author
     */
    @RequestMapping("/home/parent/workerOrder/list")
    ResponseData parentWorkOrderList();

    /**
     * 获取父工单+独立工单的当天数据
     *
     * @param
     * @return
     */
    @RequestMapping("/home/work/order/finish/count/day")
    ResponseData getParentWorkOrderOnDay(@RequestParam String dateString, @RequestParam List<Integer> instanceIdList);

    /**
     * 通过设备获取车间
     *
     * @param
     * @return
     */
    @RequestMapping("/home/grid/device")
    ResponseData getGridByDeviceId(@RequestParam Integer deviceId);

    @RequestMapping("/home/grid/work/order")
    ResponseData getGridByWorkOrderNum(@RequestParam String workOrderNum);

    @RequestMapping("/home/grid/oee")
    ResponseData getGridOee();

    @RequestMapping("/home/grid/beat")
    ResponseData getGridBeat(@RequestParam String timeType);

    /**
     * 获取车间的指标信息
     *
     * @param
     * @return
     */
    @RequestMapping("/home/grid/target")
    ResponseData getGridTargetData();

    /**
     * 获取各个车间近几天的产量
     */
    @RequestMapping("/home/grid/day/count")
    ResponseData getGridDayCountByLine(@RequestParam String dateStr);


    /**
     * 获取当天每小时的投入量产出量信息
     *
     * @param lineIds 多个产线逗号分割
     * @return
     */
    @RequestMapping("/home/input/output")
    ResponseData getInputOutputToday(@RequestParam(required = false) String lineIds);

    /**
     * 工单备注信息
     *
     * @return
     */
    @RequestMapping("/home/work/order/remarks")
    ResponseData getWorkOrderRemarks(@RequestParam(value = "lineId", required = false) Integer lineId,
                                     @RequestParam(value = "current", required = false) Integer current,
                                     @RequestParam(value = "size", required = false) Integer size);

    /**
     * 获取维修项目top
     *
     * @param lineId
     * @param type
     * @return
     */
    @RequestMapping("/home/product/maintenance")
    ResponseData getProductMaintenance(@RequestParam(value = "lineId", required = false) Integer lineId, @RequestParam String type);


    /**
     * 工位不良数据
     *
     * @param lineId
     * @return
     */
    @RequestMapping("/home/poor/station")
    ResponseData getPoorStationData(@RequestParam(value = "lineId", required = false) Integer lineId);

    /**
     * 产量产率柱状图
     *
     * @param lineId
     * @param showDay 显示多少天的数据(包括今天)
     * @return
     */
    @RequestMapping("/home/yield")
    ResponseData getYieldRecord(@RequestParam(required = false) Integer lineId,
                                @RequestParam(required = false) Integer showDay);

    /**
     * 状态总览
     *
     * @param lineId
     * @return
     */
    @RequestMapping("/home/information")
    ResponseData workOrderInformation(@RequestParam Integer lineId);

    /**
     * 生产计划与进度
     *
     * @param lineId
     * @return
     */
    @RequestMapping("/home/workOrder/list")
    ResponseData listWorkOrder(@RequestParam(value = "lineId", required = false) Integer lineId,
                               @RequestParam(value = "current", required = false) Integer current,
                               @RequestParam(value = "size", required = false) Integer size);

    /**
     * 告警汇总
     *
     * @param lineIds 多个产线逗号分割
     * @param alarmTypes 告警类型-AlarmClassifyEnum
     * @return
     */
    @RequestMapping("/home/alarm/list")
    ResponseData getAlarmList(@RequestParam String lineIds,
                              @RequestParam(required = false) String alarmTypes);

    /**
     * 产线详情
     *
     * @param lineId
     * @return
     */
    @RequestMapping("/home/line/detail")
    ResponseData getLineDetail(@RequestParam(value = "lineId", required = false) Integer lineId);

    /**
     * 产线列表
     *
     * @return
     */
    @RequestMapping("/home/line/list")
    ResponseData getLineList();

    /**
     * 车间列表
     *
     * @return
     */
    @RequestMapping("/home/grid/list")
    ResponseData getGridList();

    /**
     * 获取制造运营中心（原工艺产线大屏）的2D布局图
     *
     * @param
     * @return
     */
    @RequestMapping("/home/layout/url")
    ResponseData getLayoutUrl();
    /**
     * 车间每小时产出组件（车间内的部分产线）
     *
     * @param lineIds
     * @param gId
     * @return
     */
    @RequestMapping("/home/input/output/by/lines")
    ResponseData getInputOutputTodayByLines(@RequestParam String lineIds, @RequestParam Integer gId);
}
