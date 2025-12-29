package com.yelink.dfscommon.api.assignment;

import com.yelink.dfscommon.annotation.ExceptionCatch;
import com.yelink.dfscommon.dto.DateRangeReq;
import com.yelink.dfscommon.dto.DeviceOrderDTO;
import com.yelink.dfscommon.dto.OperationDayCountDTO;
import com.yelink.dfscommon.dto.OperationOrderDTO;
import com.yelink.dfscommon.entity.dfs.FacCalEuiEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author Chen
 * @description: 调用作业工单统一接口
 * @time 2022/03/05
 */
@FeignClient(value = "dfs-assignment", path = "/assignment")
public interface AssignmentInterface {

    /**
     * 通过工单编号获取作业工单
     *
     * @param workOrderNumber
     * @return
     */
    /*@RequestMapping("/detail")
    @ExceptionCatch
    ResponseData getOperationOrder(@RequestParam String workOrderNumber);*/

    /**
     * 通过多个工单编号获取多个作业工单
     *
     * @param workOrderNumbers
     * @return
     */
    /*@RequestMapping("/list")
    @ExceptionCatch
    ResponseData getOperationOrderList(@RequestBody List<String> workOrderNumbers);*/

    /**
     * 查询指定时间段内的作业工单
     *
     * @param req req
     * @return
     */
    /*@RequestMapping("/listOperationOrder")
    @ExceptionCatch
    ResponseData listOperationOrder(@RequestBody DateRangeReq req);*/

    /**
     * 查询指定时间段内作业报工工单
     *
     * @param req
     * @return
     */
    /*@RequestMapping("/listOperationOrderReport")
    @ExceptionCatch
    ResponseData listOperationOrderReport(@RequestBody DateRangeReq req);*/

    /**
     * 获取作业工单当日计划量
     *
     * @param workOrderNumber
     * @return
     */
   /* @RequestMapping("/get/day/plan/count")
    @ExceptionCatch
    ResponseData getDayPlanCount(@RequestParam String workOrderNumber);*/

    /**
     * 获取作业工单当日完成量
     *
     * @param workOrderNumber
     * @return
     */
    /*@RequestMapping("/get/day/finish/count")
    @ExceptionCatch
    ResponseData getDayFinishCount(@RequestParam String workOrderNumber);*/

    /**
     * 获取作业工单每天的上报记录
     *
     * @param workOrderNumber
     * @return
     */
    /*@RequestMapping("/get/day/report/list")
    @ExceptionCatch
    ResponseData getReportList(@RequestParam("workOrderNumber") String workOrderNumber);*/

    /**
     * 工单产量内存计算
     *
     * @param eui
     * @param count
     * @param countId
     * @param entity
     */
    /*@RequestMapping("/report/line/memory/cal")
    @ExceptionCatch
    void reportLineMemoryCal(@RequestParam("eui") String eui,
                             @RequestParam(value = "countId", required = false) Integer countId,
                             @RequestParam("count") Double count,
                             @RequestBody FacCalEuiEntity entity);*/

    /**
     * 工单投入数内存计算
     *
     * @param eui
     * @param countId
     * @param count
     * @param lineId
     */
    /*@RequestMapping("/input/record/memory/cal")
    @ExceptionCatch
    void inputRecordMemoryCal(@RequestParam("eui") String eui,
                              @RequestParam("countId") Integer countId,
                              @RequestParam("count") Double count,
                              @RequestParam("lineId") Integer lineId);*/


    /**
     * 通过产线id和集合查询作业工单
     *
     * @param deviceOrderDTO
     * @return
     */
    /*@RequestMapping("/operation_orders/line/collect")
    @ExceptionCatch
    ResponseData selectByLineIdAndCollect(@RequestBody DeviceOrderDTO deviceOrderDTO);*/

    /**
     * 通过产线id查询作业工单(生效、投产、挂起、今日完成)
     *
     * @param lineId 产线ID
     * @param state  状态
     * @return
     */
    /*@RequestMapping("/operation_orders/list")
    @ExceptionCatch
    ResponseData selectListByLineId(@RequestParam("lineId") Integer lineId, @RequestParam(value = "state", required = false) String state);*/

    /**
     * 记录作业工单实时状态
     */
    /*@RequestMapping("/operation_orders/record/state")
    @ExceptionCatch
    void dealOperationOrderConstantState();*/

    /**
     * 通过产线id获取指定日期产量
     *
     * @param entity
     * @return
     */
    /*@RequestMapping("/operation_orders/day/count")
    @ExceptionCatch
    ResponseData getOperationOrderDayCount(OperationDayCountDTO entity);*/

    /**
     * 批量更新作业工单数据
     *
     * @param dtos 需要批量更新的数据
     * @return
     */
    @RequestMapping("/operation_orders/batch/update")
    @ExceptionCatch
    ResponseData batchUpdateOperationOrder(@RequestBody List<OperationOrderDTO> dtos);

    /**
     * 投产（开工）、挂起、完成接口
     *
     * @param operationNumber 作业工单单号
     * @param action          0-投产  1-完成 2-挂起
     * @return
     */
    @RequestMapping("/operation_orders/input/report")
    @ExceptionCatch
    ResponseData dealReportCountRecord(@RequestParam("operationNumber") String operationNumber, @RequestParam("action") Integer action);

    /**
     * 获取作业工单完工数量和手动报工数
     *
     * @param operationNumbers 作业工单号
     * @return
     */
    @RequestMapping("/operation_orders/finish/report/count")
    @ExceptionCatch
    ResponseData getFinishAndReportCount(@RequestParam("operationNumber") List<String> operationNumbers);

    /**
     * 获取当天报工数，并以工单汇总返回
     *
     * @param recordDate
     * @return
     */
    /*@RequestMapping("/finish/count/order")
    @ExceptionCatch
    ResponseData getDayFinishCountOfWorkOrder(@RequestParam("recordDate") Long recordDate);*/

    /**
     * 获取当天完成单据
     *
     * @param recordDate
     * @return
     */
    /*@RequestMapping("/finish/order/count")
    @ExceptionCatch
    ResponseData getDayFinishOrderCount(@RequestParam("recordDate") Long recordDate);*/

    /**
     * 获取作业工单
     * 待生产单数：该产线类型下，状态为生效，工单的排产状态为已排产，并且有作业工单(或有产线名称)，这些工单(作业工单)的个数
     * （工单状态：生效，投产，挂起；已排产的工单个数；工单/作业工单分开计算）
     *
     * @param modelId
     * @return
     */
    /*@RequestMapping("/plan/order/count")
    @ExceptionCatch
    ResponseData getPlanOrderCount(@RequestParam("gid") Integer modelId);*/

    /**
     * 获取生效、投产、挂起状态的作业工单
     *
     * @param modelId
     * @return
     */
    /*@RequestMapping("/states/orders")
    @ExceptionCatch
    ResponseData getStatesOrder(@RequestParam("gid") Integer modelId);*/

    /**
     * 按人员统计产出
     *
     * @param modelId
     * @param recordDate
     * @return
     */
    /*@RequestMapping("/finish/users")
    @ExceptionCatch
    ResponseData getFinishCountGroupByUser(@RequestParam("gid") Integer modelId, @RequestParam("recordDate") Long recordDate);*/

    /**
     * 作业工单完成数
     *
     * @param modelId
     * @param recordDate
     * @return
     */
    /*@RequestMapping("/finish/count/line")
    @ExceptionCatch
    ResponseData getDayFinishCountOfLine(@RequestParam("gid") Integer modelId, @RequestParam("recordDate") Long recordDate);*/

    /**
     * 作业工单完成个数
     *
     * @param modelId
     * @param recordDate
     * @return
     */
    /*@RequestMapping("/finish/order/count/line")
    @ExceptionCatch
    ResponseData getDayFinishOrderCountOfLine(@RequestParam("gid") Integer modelId, @RequestParam("recordDate") Long recordDate);*/

    /**
     * 获取作业工单投产班组成员
     *
     * @param operationNumber
     * @return
     */
    /*@RequestMapping("/get/team/members")
    @ExceptionCatch
    ResponseData getOperationOrderTeamMembers(@RequestParam String operationNumber);*/

    /**
     * 获取reportCount表里指定产线占用计数器的作业工单
     *
     * @param lineId
     * @return
     */
    /*@RequestMapping("/occupy/order/line")
    @ExceptionCatch
    ResponseData getOccupyOrderByLine(@RequestParam("lineId") Integer lineId);*/

}

