package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.ApproveBatchDTO;
import com.yelink.dfscommon.dto.ReportCountDTO;
import com.yelink.dfscommon.dto.WorkOrderReqDTO;
import com.yelink.dfscommon.dto.WorkOrderSelectCommonDTO;
import com.yelink.dfscommon.dto.dfs.ReportDTO;
import com.yelink.dfscommon.dto.dfs.WorkOrderSchedulingDTO;
import com.yelink.dfscommon.entity.DeleteRecordEntity;
import com.yelink.dfscommon.entity.dfs.OrderWorkOrderEntity;
import com.yelink.dfscommon.entity.dfs.WorkOrderEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author xiong
 * @description: 调用dfs工单统一接口
 * @time 2021/7/9 11:35
 */
@FeignClient(value = "dfs", path = "/api")
public interface WorkOrderInterface {

    /**
     * 获取简单的工单数据
     *
     * @param
     * @return
     */
    @GetMapping("/inner/simple/work_order")
    ResponseData getSimpleWorkOrderEntity(@RequestParam String workOrderNumber);

    /**
     * 根据工单id 查询简单的工单
     *
     * @param workOrderId
     * @return
     */
    @GetMapping("/inner/work/order/simple/one")
    ResponseData getWorkOrderDetailById(@RequestParam(value = "workOrderId") Integer workOrderId);

    /**
     * 根据工单id 查询工单列表
     *
     * @param workOrderIds
     * @return
     */
    @PostMapping("/inner/list/work/order")
    ResponseData listWorkOrderByIds(@RequestBody List<Integer> workOrderIds);

    /**
     * 根据工单ids,查询关联的订单
     *
     * @param workOrderIds 工单id, 多个逗号分割
     * @param typeCode     订单id对应订单类型, OrderNumTypeEnum
     * @return
     */
    @GetMapping("/inner/list/work/order/relation")
    ResponseData listWorkOrderRelationByWorkOrderId(@RequestParam String workOrderIds, @RequestParam String typeCode);

    /**
     * 查询订单关联的工单
     *
     * @param orderId  订单id
     * @param typeCode 订单id对应订单类型, OrderNumTypeEnum
     * @return
     */
    @GetMapping("/inner/list/work/order/by/id")
    ResponseData listWorkOrderByOrderId(@RequestParam Integer orderId, @RequestParam String typeCode);

    /**
     * 查询订单关联的工单(简化版)
     *
     * @param orderId  订单id
     * @param typeCode 订单id对应订单类型, OrderNumTypeEnum
     * @return
     */
    @GetMapping("/inner/list/simple/work/order")
    ResponseData listSimpleWorkOrderByOrderId(@RequestParam Integer orderId, @RequestParam String typeCode);


    /**
     * 查询订单关联的工单(简化版)
     *
     * @param orderIds 订单ids
     * @param typeCode 订单id对应订单类型, OrderNumTypeEnum
     * @return
     */
    @GetMapping("/inner/list/simple/work/orders")
    ResponseData listSimpleWorkOrderByOrderIds(@RequestParam List<Integer> orderIds, @RequestParam String typeCode);

    /**
     * 通过工单编号获取工单
     *
     * @param workOrderNumber
     * @return
     */
    @RequestMapping("/inner/workorders/by/number")
    ResponseData getWorkOrderByNumber(@RequestParam(value = "workOrderNumber") String workOrderNumber);

    /**
     * 通过工单编号获取工单
     *
     * @param workOrderNumbers
     * @param lineId
     * @param materialCode
     * @return
     */
    @RequestMapping("/inner/workorders/list/numbers")
    ResponseData getWorkOrderListByNumbers(@RequestParam String workOrderNumbers,
                                           @RequestParam(value = "lineId", required = false) Integer lineId,
                                           @RequestParam(value = "materialCode", required = false) String materialCode);

    /**
     * 通过设备编号获取工单
     *
     * @param deviceCode
     * @return
     */
    @RequestMapping("/workorders/deviceCode")
    ResponseData getWorkOrdersByDeviceCode(@RequestParam(value = "deviceCode") String deviceCode);

    /**
     * 查询生效、投产、挂起的工单，附带模糊查询物料编号、物料名称等条件
     *
     * @param dto
     * @return
     */
    @RequestMapping("/workorders/list/field")
    ResponseData getWorkOrdersByFieldValue(@RequestBody WorkOrderSelectCommonDTO dto);

    /**
     * 获取生效、投产、挂起的工单状态
     *
     * @return
     */
    @RequestMapping("/workorders/part/states")
    ResponseData getPartWorkOrderStates();

    /**
     * 修改工单产前状态
     *
     * @param workOrderNumber
     * @param prenatalStatus
     * @param username
     * @return
     */
    @RequestMapping("/update/prenatal/status")
    ResponseData updatePrenatalStatus(@RequestParam(value = "workOrderNumber") String workOrderNumber,
                                      @RequestParam(value = "prenatalStatus") Boolean prenatalStatus,
                                      @RequestParam(value = "username") String username);


    /**
     * 刷新作业工单相关数量
     *
     * @param workOrderNumber
     * @return
     */
    @RequestMapping("/inner/refresh/procedure/count")
    void refreshProcedureCount(@RequestParam(value = "workOrderNumber") String workOrderNumber);

    /**
     * 刷新作业工单投入量
     *
     * @param workOrderNumber
     * @return
     */
    @RequestMapping("/inner/refresh/input/count")
    void refreshInputCount(@RequestParam String workOrderNumber);

    /**
     * 更新工单产量、不合格量、有效工时
     *
     * @param workOrderEntity
     * @return
     */
    @RequestMapping("/inner/workorders/update")
    ResponseData innerUpdateWorkOrderReport(@RequestBody String workOrderEntity);

    /**
     * 获取工单的工艺绑定的方案
     *
     * @param workOrderNumber 工单号
     * @param inspectSheetType 检验类型
     * @return
     */
    @RequestMapping("/inner/workorders/craft/scheme")
    ResponseData getWorkOrderCraftScheme(@RequestParam(value = "workOrderNumber") String workOrderNumber, @RequestParam(value = "inspectSheetType") Integer inspectSheetType);

    /**
     * 更新工单状态
     *
     * @param workOrderNumber
     * @param state
     * @return
     */
    @RequestMapping("/inner/workorders/update/state")
    void innerUpdateWorkOrderState(@RequestParam(value = "workOrderNumber") String workOrderNumber, @RequestParam(value = "state") Integer state);


    /**
     * 更新工单当日产量
     *
     * @param workOrderNum
     * @param dayCount
     * @param dayUnqualified
     * @param time
     */
    @RequestMapping("/inner/workorders/day/count/update")
    void innerUpdateWorkOrderDayCount(@RequestParam(value = "workOrderNum") String workOrderNum,
                                      @RequestParam(value = "dayCount") Double dayCount,
                                      @RequestParam(value = "dayUnqualified") Double dayUnqualified,
                                      @RequestParam(value = "time") Long time);

    /**
     * 工单列表
     *
     * @param workOrderSelectCommonDTO
     * @return
     */
    @RequestMapping("/inner/workorders/list")
    ResponseData innerWorkOrderList(@RequestBody WorkOrderSelectCommonDTO workOrderSelectCommonDTO);

    /**
     * 工单详情
     *
     * @param workOrderId
     * @return
     */
    @GetMapping("/inner/workorders/select/{workOrderId}")
    ResponseData innerSelectById(@PathVariable("workOrderId") Integer workOrderId);

    /**
     * 产线看板--选择工单开始停止
     *
     * @param workOrder
     * @param action    0-投产  1-完成 2-挂起
     * @return
     */
    @PostMapping("/inner/input/report")
    ResponseData reportAction(@RequestParam(value = "workOrder") String workOrder, @RequestParam(value = "action") Integer action);

    @PostMapping("/inner/input/report2")
    ResponseData reportAction(@RequestBody ReportDTO dto);

    /**
     * 产线报工--输入工单产量
     *
     * @param entity
     * @return
     */
    @PostMapping("/inner/input/count")
    ResponseData countOutput(@RequestBody ReportCountDTO entity);

    /**
     * 插入状态
     *
     * @param operationNumber
     * @param state
     * @param time
     */
    @PostMapping("/inner/insert/state")
    void insertState(@RequestParam String operationNumber, @RequestParam Integer state, @RequestParam long time);

    /**
     * 查询工单列表
     *
     * @param workOrderNumbers
     * @param lineId
     * @param materialCode
     * @param current
     * @param size
     * @return
     */
    @PostMapping("/inner/get/work/list")
    ResponseData getWorkOrderPageBySelect(@RequestBody List<String> workOrderNumbers,
                                          @RequestParam(value = "lineId", required = false) Integer lineId,
                                          @RequestParam(value = "materialCode", required = false) String materialCode,
                                          @RequestParam(value = "current", required = false) Integer current,
                                          @RequestParam(value = "size", required = false) Integer size);

    /**
     * 插入作业工单实时记录
     *
     * @param param key: operationOrder state
     */
    /*@PostMapping("/inner/deal/operation_order/state")
    ResponseData dealConstantState(@RequestBody Map param);*/

    /**
     * 更新生产工单与产线关联表
     *
     * @param operationId
     * @param lineId
     * @param workOrderNum
     */
    @PostMapping("/inner/operation_order/update/productLine/ration")
    ResponseData updateProductLineRelation(@RequestParam Integer operationId, @RequestParam Integer lineId, @RequestParam String workOrderNum);


    /**
     * 查询工单计划数，完成数，不良数
     *
     * @param states
     * @param createDateAfter
     * @return
     */
    @GetMapping("/inner/workorders/quantity")
    ResponseData getQuantityOfWorkOrders(@RequestParam(value = "states", required = false) String states,
                                         @RequestParam(value = "createDateAfter", required = false) String createDateAfter);

    /**
     * 根据产线ID，状态查询工单列表
     *
     * @param dto
     * @return
     */
    @RequestMapping("/inner/work/order/list")
    ResponseData getWorkOrderList(@RequestBody WorkOrderReqDTO dto);

    /**
     * 根据状态等条件查询工单ID列表
     *
     * @param dto
     * @return
     */
    @RequestMapping("/inner/work/order/id/list")
    ResponseData getWorkOrderIdList(@RequestBody WorkOrderReqDTO dto);

    /**
     * 据产线Code，将生效状态的工单取消(至美)
     *
     * @param lineCode
     * @return
     */
    @RequestMapping("/inner/work/order/del/by/line/code")
    ResponseData delWorkOrderListByLineCode(@RequestParam(value = "lineCode", required = false) String lineCode);

    /**
     * 获取当月最后一条工单
     *
     * @return
     */
    @RequestMapping("/inner/work_order/month/new/record")
    ResponseData getMonthNewRecord();

    /**
     * 批量审批工单, 将工单创建状态改为生效状态
     * 用于将下推生成的工单,立马审批装换成生效状态
     *
     * @return
     */
    @PostMapping("/inner/work_order/approve/batch")
    ResponseData approveBatch(@RequestBody ApproveBatchDTO dto);

    /**
     * 通过工单id找到订单工单关联表
     *
     * @param workOrderId 工单id
     * @param orderType   订单类型
     * @return
     */
    @GetMapping("/inner/order_work_order")
    ResponseData getOrderWorkOrderRelationByWorkOrderId(@RequestParam Integer workOrderId, @RequestParam(value = "orderType", required = false) String orderType);

    /**
     * 获取工单列表
     *
     * @param workOrderNumbers
     * @return
     */
    @RequestMapping("/inner/get/list/by/numbers")
    ResponseData getListByNumbers(@RequestBody List<String> workOrderNumbers);

    /**
     * 工单列表 过滤没有关联订单
     *
     * @param workOrderIds
     * @return
     */
    @RequestMapping("/inner/get/work/order/relation/order")
    ResponseData listWorkOrderRelationOrderByIds(@RequestBody List<Integer> workOrderIds);

    /**
     * 工单排程修改工单信息
     *
     * @param workOrderSchedulingDTO
     * @return
     */
    @RequestMapping("/inner/scheduling/update/work/order")
    ResponseData schedulingUpdateWorkOrder(@RequestBody WorkOrderSchedulingDTO workOrderSchedulingDTO);

    /**
     * 通过工单号获取 工单物料的用料清单 ( 物料找BOM )
     *
     * @param workOrderNumber 生产工单号
     * @return
     */
    @RequestMapping("/inner/material/list")
    ResponseData getMaterialListByWorkOrderNumber(@RequestParam(value = "workOrderNumber") String workOrderNumber);

    /**
     * 获取多级BOM(如有多个，找状态生效，且创建时间最近的，可能会出现套娃现象，如果超过15层，默认认定为bom有误)
     *
     * @param
     * @return
     */
    @GetMapping("/inner/multi/level/bom")
    ResponseData getMultiLevelBom(@RequestParam(value = "materialCode") String materialCode, @RequestParam(value = "workOrderNum") String workOrderNum);

    /**
     * 根据id批量更新
     *
     * @param updateWorkOrders
     * @return
     */
    @PostMapping("/inner/update/batch/by/id")
    ResponseData updateBatchById(@RequestBody List<com.yelink.dfscommon.entity.dfs.WorkOrderEntity> updateWorkOrders);

    /**
     * 根据id保存或更新
     *
     * @param workOrders
     * @return
     */
    @RequestMapping("/inner/work/order/saveOrUpdateBatch")
    ResponseData saveOrUpdateBatch(@RequestBody List<com.yelink.dfscommon.entity.dfs.WorkOrderEntity> workOrders);

    /**
     * 设置生产基本单元id和隔离ID和隔离ID，方便后续过滤查询
     *
     * @param workOrderEntity
     */
    @RequestMapping("/inner/work_order/set/center")
    ResponseData setProductionBasicUnitIdAndIsolationId(@RequestBody WorkOrderEntity workOrderEntity);

    /**
     * 设置订单工单关联关系
     *
     * @param orderWorkOrderEntities
     * @return
     */
    @RequestMapping("/inner/work_order/order/relation")
    ResponseData saveOrderWorkOrderRelation(@RequestBody List<OrderWorkOrderEntity> orderWorkOrderEntities);

    /**
     * 批量删除工单
     *
     * @param
     * @return
     */
    @RequestMapping("/inner/work_order/batch/remove")
    ResponseData batchRemoveWorkOrder(@RequestBody List<String> workOrderNumbers) throws Exception;


    /**
     * 获取最新投产的工单 通过设备id
     *
     * @param deviceId 设备id
     * @return 最新投产的工单
     */
    @PostMapping("/inner/get/newestWorkOrder/by/deviceId")
    ResponseData getWorkOrderByDeviceId(@RequestBody Integer deviceId);


    /**
     * 获取工单关联的销售订单
     *
     * @param workOrderNumber
     * @return
     */
    @RequestMapping("/inner/get/saleOrder/by/workOrderNumber")
    ResponseData getSaleOrderByWorkOrderId(@RequestParam String workOrderNumber);

    /**
     * 记录删除工单时的关联单据记录
     *
     * @param recordEntities 关联数据的删除记录
     * @return
     */
    @RequestMapping("/v1/open/work_orders/record/delete/record")
    ResponseData recordDeleteRecord(@RequestBody List<DeleteRecordEntity> recordEntities);

    @RequestMapping("/inner/updateByWorkId")
    ResponseData updateByWorkId(@RequestBody WorkOrderEntity workOrder);
    @RequestMapping("/inner/work_orders/addReleasedWorkOrder")
    ResponseData addReleasedWorkOrder(@RequestBody WorkOrderEntity entity);

    /**
     * 通过订单和工位找工序再找投产工单
     *
     * @param fid
     * @return
     */
    @RequestMapping("/inner/work/order/fid/procedure")
    ResponseData getWorkOrderByFidProcedure(@RequestParam(value = "productOrderNumber") String productOrderNumber,
                                            @RequestParam(value = "fid") Integer fid);

    /**
     * 获取生产基本单元指定时间内的已排产列表
     *
     * @param workCenterId
     * @return
     */
    @RequestMapping("/inner/work/order/list/for/capacity/rate")
    ResponseData listForCapacityUtilizationRate(@RequestParam(value = "workCenterId") Integer workCenterId,
                                                @RequestParam(value = "productionBasicUnitId") Integer productionBasicUnitId,
                                                @RequestParam(value = "startTime") Long startTime,
                                                @RequestParam(value = "endTime") Long endTime);

    /**
     * 通过生产订单找到 工单列表
     * @param productOrderNumber 生产订单
     * @return 工单列表
     */
    @RequestMapping("/inner/work/order/list/productOrder")
    ResponseData getWorkOrdersByProductOrder(@RequestParam(value = "productOrderNumber") String productOrderNumber);
}

