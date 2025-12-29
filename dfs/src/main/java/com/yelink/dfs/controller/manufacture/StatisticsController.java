package com.yelink.dfs.controller.manufacture;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.model.ManageInstanceDTO;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.statistics.StatisticsService;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * @Description: 统计接口
 * @Author: zhengfu
 * @Date: 2020/6/19
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/statistics")
public class StatisticsController extends BaseController {

    /*private AreaService areaService;
    private WorkOrderService workOrderService;
    private ProductionLineService productionLineService;
    private WorkPropertise workPropertise;*/
    private StatisticsService statisticsService;
    private ModelService modelService;
    private FacilitiesService facilitiesService;

    /**
     * 月度累计告警分布情况
     *
     * @return
     */
   /* @GetMapping("/alarm/trend")
    public ResponseData alarmTrendSummary() {
        List<SummaryDTO> list = statisticsService.alarmTrendSummary();
        return success(list);
    }*/

   /* @GetMapping("/zero")
    public ResponseData alarmTrenddSummary() throws InterruptedException {
        //scheduleTask.emptyCounter();
        return success();
    }*/

    /**
     * 产线看板--订单 工单信息
     *
     * @param eui 产线看板设备号
     * @return
     */
    /*@GetMapping("/line/board/order/{eui}")
    public ResponseData lineOrder(@PathVariable("eui") String eui) {
        List<WorkOrderOverall> result = statisticsService.lineOrder(eui);
        return success(result);
    }*/

    /**
     * 产线看板--时间利用率、性能利用率、良品率、OEE
     *
     * @param eui 产线看板设备号
     * @return
     */
    /*@GetMapping("/line/board/rate/{eui}")
    public ResponseData lineRate(@PathVariable("eui") String eui) {
        LineRateDTO result = statisticsService.lineRate(eui);
        return success(result);
    }*/

    /**
     * 产线看板--产线工位状态统计
     *
     * @param eui 产线看板设备号
     * @return
     */
    /*@GetMapping("/line/board/cubicle/{eui}")
    public ResponseData cubicleStateSummary(@PathVariable("eui") String eui) {
        CubicleStateDTO result = statisticsService.cubicleStateSummary(eui);
        return success(result);
    }*/

    /**
     * 产线看板--告警列表
     *
     * @param eui 产线看板设备号
     * @return
     */
//    @GetMapping("/line/board/alarm/list/{eui}")
//    public ResponseData lineAlarmList(@PathVariable("eui") String eui,
//                                      @RequestParam(value = "current", defaultValue = "1") Integer current,
//                                      @RequestParam(value = "size", defaultValue = "10") Integer size) {
//        Page<AlarmEntity> result = statisticsService.lineAlarmList(eui, current, size);
//        return success(result);
//    }

    /**
     * 产线看板--趋势图
     *
     * @param eui 产线看板设备号
     * @return
     */
    /*@GetMapping("/line/board/trend/{eui}")
    public ResponseData lineTrend(@PathVariable("eui") String eui) {
        TrendDTO result = statisticsService.lineTrend(eui);
        return success(result);
    }*/


    /**
     * 工位看板--计划总数量、已加工数量、不合格数量、工作效率、合格率、完成进度、暂停时长、工作时长
     *
     * @param fid 工位id
     * @return
     */
    /*@GetMapping("/fac/board/rate/{fid}")
    public ResponseData facRate(@PathVariable("fid") Integer fid, @RequestParam(value = "workOrder", required = false) String workOrder) {
        FacRateDTO result = statisticsService.facRate(fid, workOrder);
        return success(result);
    }*/

    /**
     * 工位看板--设备状态
     *
     * @param eui 工位看板设备号
     * @return
     */
    /*@GetMapping("/fac/board/device/{eui}")
    public ResponseData deviceStateSummary(@PathVariable("eui") String eui) {
        DeviceStateDTO result = statisticsService.deviceStateSummary(eui);
        return success(result);
    }*/

    /**
     * 工位看板--设备告警列表
     *
     * @param eui 工位看板设备号
     * @return
     */
    /*@GetMapping("/fac/board/alarm/list/{eui}")
    public ResponseData deviceAlarmList(@PathVariable("eui") String eui,
                                        @RequestParam(value = "current", defaultValue = "1") Integer current,
                                        @RequestParam(value = "size", defaultValue = "10") Integer size) {
        Page<AlarmEntity> result = statisticsService.deviceAlarmList(eui, current, size);
        return success(result);
    }*/

    /**
     * 工位看板--工艺指导书
     *
     * @param fid 工位id
     * @return
     */
    /*@GetMapping("/fac/board/sop/{fid}")
    public ResponseData sop(@PathVariable("fid") Integer fid, @RequestParam(value = "workOrder", required = false) String workOrder) {
        if (StringUtils.isBlank(workOrder)) {
            return null;
        }
        List<ProcedureEntity> result = statisticsService.sop(fid, workOrder);
        return success(result);
    }*/

    /**
     * 工位看板--根据用户名查询用户负责的工厂实例
     *
     * @param
     * @return
     */
    @GetMapping("/mag/{username}")
    public ResponseData getManageInstance(@PathVariable(value = "username") String username) {
        List<ManageInstanceDTO> result = modelService.getManageInstance(username);
        return ResponseData.success(result);
    }


    /**
     * 工位看板--查询车间、产线下所有工位
     *
     * @param
     * @return
     */
    /*@GetMapping("/fac/type/{type}/{id}")
    public ResponseData getFacilities(@PathVariable(value = "type") String type, @PathVariable(value = "id") String id) {
        List<ProductionLineEntity> result = facilitiesService.getFacilities(type, id);
        return ResponseData.success(result);
    }*/


    /**
     * 产线监控
     *
     * @param
     * @return
     */
    /*@GetMapping("/line/overall")
    public ResponseData lineOverall(@RequestParam(value = "current", required = false) Integer current,
                                    @RequestParam(value = "size", required = false) Integer size) {
        List<LineOverDTO> result = statisticsService.lineOverall(current, size);
        return success(result);
    }*/

    /**
     * web系统首页--产量区趋势图
     *
     * @param
     * @return
     */
    /*@GetMapping("/line/output")
    public ResponseData output() {
        OutputDTO result = statisticsService.output();
        return success(result);
    }*/

    /**
     * app--产量区趋势图
     *
     * @param
     * @return
     */
//    @GetMapping("/line/output/app")
//    public ResponseData outputForApp() {
//        OutputDTO result = statisticsService.outputForApp();
//        return success(result);
//    }

    /**
     * 获取厂区的总产量(web首页)
     *
     * @return
     */
    /*@GetMapping("/area/output")
    public ResponseData getAreaTotalCount() {

        List<AreaRateDTO> list = areaService.getAreaTotalCount();
        AreaRateDTO areaRateEntity = new AreaRateDTO();
        if (!CollectionUtils.isEmpty(list)) {
            List<AreaRateDTO> areas = list.stream()
                    .filter(areaRateDTO -> areaRateDTO.getType().equals(ModelEnum.AREA.getType()))
                    .collect(Collectors.toList());
            areaRateEntity = areas.get(0);
        }
        return success(areaRateEntity);
    }*/

    /**
     * 获取车间的总产量(web首页)
     *
     * @return
     */
    /*@GetMapping("/grid/output")
    public ResponseData getGridTotalCount() {
        List<AreaRateDTO> list = areaService.getAreaTotalCount();
        List<AreaRateDTO> grids = new ArrayList<>();
        if (!CollectionUtils.isEmpty(list)) {
            grids = list.stream()
                    .filter(areaRateDTO -> areaRateDTO.getType().equals(ModelEnum.CENTER.getType()))
                    .collect(Collectors.toList());
            for (AreaRateDTO grid : grids) {
                String lineCodes = grid.getLineCodes();
                List<WorkOrderStateDTO> orders = workOrderService.getAllWorkOrderByLine(lineCodes);
                grid.setOrders(orders);
            }
        }
        return success(grids);
    }*/

    /**
     * 获取车间的总产量(app)
     *
     * @return
     */
    /*@GetMapping("/grid/output/app")
    public ResponseData getGridTotalCountForApp() {
        List<AreaRateDTO> grids = statisticsService.getGridTotalCountForApp();
        return success(grids);
    }*/

    /**
     * 看板--产线工单概览
     *
     * @param type 车间：grid，产线：line
     * @param id
     * @return
     */
/*    @GetMapping("/order/list")
    public ResponseData getWorkOrderList(@RequestParam(value = "type") String type,
                                         @RequestParam(value = "id", required = false) Integer id) {
        ArrayList<WorkOrderOfLineDTO> list = productionLineService.getWorkOrderList(type, id);
        return success(list);
    }*/

    /**
     * 工位看板--查询工单
     *
     * @param
     * @return
     */
    /*@GetMapping("/fac/order/list/{fid}")
    public ResponseData getFacWorkOrderList(@PathVariable(value = "fid") Integer fid) {
        List<WorkOrderEntity> list = statisticsService.getFacWorkOrderList(fid);
        return success(list);
    }*/


    /**
     * 工位看板--点击订单完成
     *
     * @param
     * @return
     */
    /*@GetMapping("/fac/order/finish/{fid}")
    public ResponseData finishOrderList(@PathVariable(value = "fid") Integer fid, @RequestParam("workOrder") String workOrder) {
        statisticsService.finishOrder(fid, workOrder);
        return success();
    }*/

    /**
     * 工位看板--切换工单
     *
     * @param
     * @return
     */
    /*@GetMapping("/fac/shift/order/{fid}")
    public ResponseData shiftOrder(@PathVariable(value = "fid") Integer fid, @RequestParam("workOrder") String workOrder) {
        statisticsService.shiftOrder(fid, workOrder);
        return success();
    }*/

//    @GetMapping("/work/order/kanban")
//    public ResponseData getWorkOrderKanBan(@RequestParam(value = "current", required = false) Integer current,
//                                           @RequestParam(value = "size", required = false) Integer size
//    ) {
//        Page result = statisticsService.getWorkOrderKanBan(current, size);
//        return success(result);
//    }

    /**
     * 获取不合格数量的原因前五条
     *
     * @return
     */
    /*@GetMapping("/unqualified/rank")
    public ResponseData getUnqualifiedRank() {
        return success(statisticsService.getUnqualifiedRank());
    }*/

    /**
     * 获取工位下员工及状态
     *
     * @return
     */
    @GetMapping("/fac/user")
    public ResponseData getFacUser(@RequestParam(value = "lineId") Integer lineId, @RequestParam(value = "workOrder") String workOrder) {
        return success(statisticsService.getFacUser(lineId, workOrder));
    }

    /**
     * 上报员工状态
     *
     * @return
     */
    @GetMapping("/fac/user/report")
    public ResponseData reportFacUser(@RequestParam(value = "username") String username,
                                      @RequestParam(value = "fid") Integer fid,
                                      @RequestParam(value = "workOrder") String workOrder,
                                      @RequestParam(value = "state") Integer state) {
        statisticsService.reportFacUser(username, fid, workOrder, state);
        return success();
    }
}
