package com.yelink.dfs.inner;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.order.OrderExecuteSeqEntity;
import com.yelink.dfs.entity.order.OrderWorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.WorkOrderSelectDTO;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.entity.product.BomRawMaterialEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.dto.MaterialEntitySelectDTO;
import com.yelink.dfs.entity.target.record.ReportLineEntity;
import com.yelink.dfs.mapper.order.WorkOrderMapper;
import com.yelink.dfs.open.v1.aksk.ams.ExtSaleOrderInterface;
import com.yelink.dfs.open.v1.workOrder.dto.WorkOrderDetailDTO;
import com.yelink.dfs.service.common.DeleteRecordService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.order.OrderExecuteSeqService;
import com.yelink.dfs.service.order.OrderWorkOrderService;
import com.yelink.dfs.service.order.RecordWorkOrderDayCountService;
import com.yelink.dfs.service.order.WorkOrderProcedureRelationService;
import com.yelink.dfs.service.order.WorkOrderScheduleService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.BomService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.product.SkuService;
import com.yelink.dfs.service.target.OrderProcedureProcessService;
import com.yelink.dfs.service.target.record.RecordWorkOrderStateService;
import com.yelink.dfs.service.target.record.ReportCountService;
import com.yelink.dfs.service.user.SysTeamService;
import com.yelink.dfscommon.api.dfs.WorkOrderInterface;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.OrderNumTypeEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.ams.AmsEventTypeEnum;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.dto.ApproveBatchDTO;
import com.yelink.dfscommon.dto.ReportCountDTO;
import com.yelink.dfscommon.dto.StateEnumDTO;
import com.yelink.dfscommon.dto.WorkOrderReqDTO;
import com.yelink.dfscommon.dto.WorkOrderSelectCommonDTO;
import com.yelink.dfscommon.dto.dfs.ReportDTO;
import com.yelink.dfscommon.dto.dfs.WorkOrderSchedulingDTO;
import com.yelink.dfscommon.entity.DeleteRecordEntity;
import com.yelink.dfscommon.entity.ams.ProductOrderEntity;
import com.yelink.dfscommon.entity.ams.SaleOrderEntity;
import com.yelink.dfscommon.entity.dfs.SkuEntity;
import com.yelink.dfscommon.entity.dfs.SysTeamEntity;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.MathUtil;
import com.yelink.dfscommon.utils.Rational;
import com.yelink.dfscommon.vo.WorkOrderVO;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author xiong
 * @Date 2022/1/6 10:17
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerWorkOrderController extends BaseController implements WorkOrderInterface {
    private WorkOrderService workOrderService;
    private DeviceService deviceService;
    private SysTeamService sysTeamService;
    private RecordWorkOrderDayCountService recordWorkOrderDayCountService;
    private ProductionLineService productionLineService;
    protected WorkOrderProcedureRelationService workOrderProcedureRelationService;
    private RecordWorkOrderStateService recordWorkOrderStateService;
    private OrderWorkOrderService orderWorkOrderService;
    private OrderProcedureProcessService orderProcedureProcessService;
    private DictService dictService;
    private ReportCountService reportCountService;
    private WorkOrderMapper workOrderMapper;
    private MaterialService materialService;
    private final WorkCenterService workCenterService;
    private BomService bomService;
    private MessagePushToKafkaService messagePushToKafkaService;
    private SkuService skuService;
    private OrderExecuteSeqService orderExecuteSeqService;
    private ExtSaleOrderInterface extSaleOrderInterface;
    private DeleteRecordService deleteRecordService;
    private WorkOrderScheduleService workOrderScheduleService;
    @Override
    public ResponseData getWorkOrderCraftScheme(String workOrderNumber, Integer inspectSheetType) {
        return ResponseData.success(workOrderService.getWorkOrderCraftScheme(workOrderNumber, inspectSheetType));
    }

    @Override
    public ResponseData getSimpleWorkOrderEntity(String workOrderNumber) {
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
        return ResponseData.success(workOrderEntity);
    }

    @Override
    public ResponseData getWorkOrderDetailById(Integer workOrderId) {
        WorkOrderEntity workOrderEntity = workOrderService.lambdaQuery().eq(WorkOrderEntity::getWorkOrderId, workOrderId).one();
        if (Objects.isNull(workOrderEntity)) {
            throw new ResponseException(RespCodeEnum.WORK_ORDER_ID_SELECT_FAIL.fmtDes(workOrderId));
        }
        return ResponseData.success(workOrderEntity);
    }

    @Override
    public ResponseData listWorkOrderByIds(List<Integer> workOrderIds) {
        List<WorkOrderEntity> workOrderEntityList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(workOrderIds)) {
            workOrderEntityList = workOrderService.lambdaQuery()
                    .in(WorkOrderEntity::getWorkOrderId, workOrderIds)
                    .list();
        }
        return ResponseData.success(workOrderEntityList);
    }

    @Override
    public ResponseData listWorkOrderRelationByWorkOrderId(String workOrderIds, String typeCode) {
        if (StringUtils.isEmpty(workOrderIds)) {
            return ResponseData.success();
        }
        List<Integer> workOrderIdList = Arrays.stream(workOrderIds.split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
        List<OrderWorkOrderEntity> workOrderRelations = orderWorkOrderService.getByWorkOrderIdsAndOrderType(workOrderIdList, OrderNumTypeEnum.PRODUCT_ORDER.getTypeCode());
        return ResponseData.success(workOrderRelations);
    }

    @Override
    public ResponseData listWorkOrderByOrderId(Integer orderId, String typeCode) {
        List<OrderWorkOrderEntity> orderWorkOrderEntities = orderWorkOrderService.listOrderWorkOrderRelation(orderId, typeCode);
        List<Integer> workOrderIds = orderWorkOrderEntities.stream().map(OrderWorkOrderEntity::getWorkOrderId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(workOrderIds)) {
            return ResponseData.success(new ArrayList<>());
        }

//        List<WorkOrderEntity> workOrderList = new ArrayList<>();
        // TODO 优化：如果销售订单关联多个生产工单, 这些查询的很慢
        List<WorkOrderEntity> workOrderEntities = workOrderService.lambdaQuery().in(WorkOrderEntity::getWorkOrderId, workOrderIds).list();
        // 注释原因： ams解耦，ams不需要用到该方法了
//        workOrderIds.forEach(workOrderId -> {
//            WorkOrderEntity entity = workOrderService.getWorkOrderById(workOrderId);
//            workOrderList.add(entity);
//        });
        return ResponseData.success(workOrderEntities);
    }

    @Override
    public ResponseData listSimpleWorkOrderByOrderId(Integer orderId, String typeCode) {
        List<OrderWorkOrderEntity> workOrderRelations = orderWorkOrderService.listOrderWorkOrderRelation(orderId, typeCode);
        List<WorkOrderEntity> workOrderList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(workOrderRelations)) {
            List<Integer> workOrderIds = workOrderRelations.stream().map(OrderWorkOrderEntity::getWorkOrderId).collect(Collectors.toList());
            workOrderList = workOrderService.lambdaQuery()
                    .in(WorkOrderEntity::getWorkOrderId, workOrderIds)
                    .list();
        }
        //if (!CollectionUtils.isEmpty(workOrderList)) {
        //    // 设置展示物料相关字段
        //    workOrderList.forEach(workOrderEntity -> {
        //        workOrderService.setMaterialFieldsForWorkOrderEntity(workOrderEntity);
        //        // 查询工艺工序
        //        List<CraftProcedureEntity> craftProcedureEntities = workOrderProcedureRelationService.getCraftProcedureListByWorkOrderNumber(workOrderEntity.getWorkOrderNumber());
        //        if (!CollectionUtils.isEmpty(craftProcedureEntities)) {
        //            String procedures = craftProcedureEntities.stream().map(CraftProcedureEntity::getProcedureName).collect(Collectors.joining(Constant.SEP));
        //            workOrderEntity.setProcedureName(procedures);
        //            workOrderEntity.setCraftProcedureEntities(craftProcedureEntities);
        //        }
        //    });
        //}

        return ResponseData.success(workOrderList);
    }

    @Override
    public ResponseData listSimpleWorkOrderByOrderIds(List<Integer> orderIds, String typeCode) {
        List<OrderWorkOrderEntity> workOrderRelations = orderWorkOrderService.listOrderWorkOrderRelations(orderIds, typeCode);
        List<WorkOrderEntity> workOrderList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(workOrderRelations)) {
            List<Integer> workOrderIds = workOrderRelations.stream().map(OrderWorkOrderEntity::getWorkOrderId).collect(Collectors.toList());
            workOrderList = workOrderService.lambdaQuery()
                    .in(WorkOrderEntity::getWorkOrderId, workOrderIds)
                    .list();
        }
        return ResponseData.success(workOrderList);
    }

    @Override
    public ResponseData getWorkOrderByNumber(String workOrderNumber) {
        WorkOrderEntity entity = workOrderService.getWorkOrderByNumber(workOrderNumber);
        return ResponseData.success(entity);
    }

    @Override
    public ResponseData getWorkOrderListByNumbers(String workOrderNumbers, Integer lineId, String materialCode) {
        if (StringUtils.isBlank(workOrderNumbers)) {
            return ResponseData.success(new ArrayList<WorkOrderEntity>());
        }
        List<String> collect = Arrays.stream(workOrderNumbers.split(Constants.SEP)).collect(Collectors.toList());
        List<WorkOrderEntity> list = workOrderService.selectByNumbersAndOther(collect, lineId, materialCode);
        return ResponseData.success(list);
    }

    @Override
    public ResponseData getWorkOrdersByDeviceCode(String deviceCode) {
        List<WorkOrderEntity> list = deviceService.getWorkOrdersByDeviceCode(deviceCode);
        return ResponseData.success(list);
    }

    /**
     * 查询生效、投产、挂起的工单，附带模糊查询物料编号、物料名称等条件
     *
     * @param dto
     * @return
     */
    @Override
    public ResponseData getWorkOrdersByFieldValue(WorkOrderSelectCommonDTO dto) {
        WorkOrderSelectDTO workOrderSelectDTO = getWorkOrderSelectDTO(dto);
        List<WorkOrderEntity> list = workOrderService.getStateList(workOrderSelectDTO);
        setMaterialForList(list);
        return ResponseData.success(list);
    }

    /**
     * 获取生效、投产、挂起工单状态
     *
     * @return
     */
    @Override
    public ResponseData getPartWorkOrderStates() {
        List<StateEnumDTO> dtos = workOrderService.getPartOfStates();
        return ResponseData.success(dtos);
    }

    @Override
    public ResponseData updatePrenatalStatus(String workOrderNumber, Boolean prenatalStatus, String username) {
        Boolean b = workOrderService.updatePrenatalStatus(workOrderNumber, prenatalStatus, username);
        return ResponseData.success(b);
    }


    /**
     * 刷新作业工单相关数量
     *
     * @param workOrderNumber
     */
    @Override
    public void refreshProcedureCount(String workOrderNumber) {
//        workOrderService.refreshProcedureCount(workOrderNumber);
    }

    /**
     * 刷新作业工单投入量
     *
     * @param workOrderNumber
     */
    @Override
    public void refreshInputCount(String workOrderNumber) {
//        workOrderService.refreshInputCount(workOrderNumber);
    }

    @Override
    public ResponseData innerUpdateWorkOrderReport(String workOrderEntityStr) {
        WorkOrderEntity entity = JSON.parseObject(workOrderEntityStr, WorkOrderEntity.class);
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(entity.getWorkOrderNumber());
        //计算进度
        Double progress;
        if (entity.getFinishCount() != null) {
            progress = MathUtil.divideDouble(entity.getFinishCount(), workOrderEntity.getPlanQuantity(), 4);
        } else {
            progress = 0.0;
        }
        workOrderEntity.setProgress(progress);
        workOrderEntity.setFinishCount(entity.getFinishCount());
        workOrderEntity.setUnqualified(entity.getUnqualified());
        workOrderEntity.setEffectiveHours(entity.getEffectiveHours());
        workOrderService.updateByWorkOrderNumber(workOrderEntity);
        // 刷新关联的生产订单完成数及完成率
        updateOrderProgress(workOrderEntity);
        //更新订单的工序进度
        orderProcedureProcessService.setProgressByWorkOrderNumber(workOrderEntity.getWorkOrderId());
        return ResponseData.success();
    }

    /**
     * 刷新关联的生产订单完成数及完成率
     */
    private void updateOrderProgress(WorkOrderEntity workOrder) {
        //更新订单的进度
        List<ProductOrderEntity> orderEntities = orderWorkOrderService.productOrderListByWorkId(workOrder);
        // 只有为工单关联一个生产订单才更新订单进度
        if (!CollectionUtils.isEmpty(orderEntities) && orderEntities.size() == 1) {
            messagePushToKafkaService.pushNewMessage(orderEntities.get(0), Constants.KAFKA_VALUE_CHAIN_TOPIC, AmsEventTypeEnum.PRODUCT_ORDER_PROCESS_CAL);
        }
    }

    @Override
    public void innerUpdateWorkOrderState(String workOrderNumber, Integer state) {
        // 必须通过getWorkOrderById才能获取最详细的工单信息进行更新
        WorkOrderDetailDTO detailDTO = new WorkOrderDetailDTO(workOrderNumber);
        WorkOrderEntity entity = workOrderService.getWorkOrderById(detailDTO);
        entity.setState(state);
        workOrderService.updateByWorkId(entity, null);
    }

    @Override
    public void innerUpdateWorkOrderDayCount(String workOrderNum, Double dayCount, Double dayUnqualified, Long time) {
        Date date = new Date(time);
        WorkOrderEntity entity = workOrderService.getSimpleWorkOrderByNumber(workOrderNum);
        recordWorkOrderDayCountService.saveOrUpdateWorkOrderDayCount(entity, dayCount, dayUnqualified, date);
    }

    @Override
    public ResponseData innerWorkOrderList(WorkOrderSelectCommonDTO dto) {
        WorkOrderSelectDTO workOrderSelectDTO = getWorkOrderSelectDTO(dto);
        Page<WorkOrderEntity> page = workOrderService.getList(workOrderSelectDTO, null);
        return success(page);
    }

    private WorkOrderSelectDTO getWorkOrderSelectDTO(WorkOrderSelectCommonDTO dto) {
        WorkOrderSelectDTO workOrderSelectDTO = JSON.parseObject(JSON.toJSONString(dto), WorkOrderSelectDTO.class);
        MaterialEntitySelectDTO materialField = workOrderSelectDTO.getMaterialFields() != null ? workOrderSelectDTO.getMaterialFields() : new MaterialEntitySelectDTO();
        materialField.setCode(dto.getMaterialCode());
        materialField.setName(dto.getMaterialName());
        materialField.setType(dto.getMaterialType());
        materialField.setStandard(dto.getMaterialStandard());
        workOrderSelectDTO.setMaterialFields(materialField);
        return workOrderSelectDTO;
    }

    @Override
    public ResponseData innerSelectById(Integer workOrderId) {
        WorkOrderEntity workOrderEntity = workOrderService.getById(workOrderId);
        WorkOrderDetailDTO detailDTO = new WorkOrderDetailDTO(workOrderEntity.getWorkOrderNumber());
        WorkOrderEntity entity = workOrderService.getWorkOrderById(detailDTO);
        return success(entity);
    }

    @Override
    public ResponseData reportAction(String workOrder, Integer action) {
        ReportDTO build = ReportDTO.builder().workOrder(workOrder).action(action).build();
        return success(productionLineService.reportAction(build));
    }

    @Override
    public ResponseData reportAction(ReportDTO dto) {
        return success(productionLineService.reportAction(dto));
    }

    @Override
    public ResponseData countOutput(@RequestBody ReportCountDTO entity) {
        ReportLineEntity reportLineEntity = JSON.parseObject(JSON.toJSONString(entity), ReportLineEntity.class);
        reportCountService.countOutput(reportLineEntity);
        return success();
    }

    @Override
    public void insertState(String operationNumber, Integer state, long time) {
        recordWorkOrderStateService.insertState(operationNumber, state, new Date(time));
    }

    @Override
    public ResponseData getWorkOrderPageBySelect(List<String> workOrderNumbers, Integer lineId, String materialCode, Integer current, Integer size) {
        LambdaQueryWrapper<WorkOrderEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StringUtils.isNotBlank(materialCode), WorkOrderEntity::getMaterialCode, materialCode);
        queryWrapper.eq(lineId != null, WorkOrderEntity::getLineId, lineId);
        queryWrapper.in(!CollectionUtils.isEmpty(workOrderNumbers), WorkOrderEntity::getWorkOrderNumber, workOrderNumbers);
        Page<WorkOrderEntity> page = new Page<>();
        if (current == null || size == null) {
            List<WorkOrderEntity> list = workOrderService.list(queryWrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = workOrderService.page(new Page<>(current, size), queryWrapper);
        }
        List<WorkOrderEntity> records = page.getRecords();
        setMaterialForList(records);
        return success(page);
    }

    private void setMaterialForList(List<WorkOrderEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        //处理物料名称单位
        List<String> materialCodes = list.stream().map(WorkOrderEntity::getMaterialCode).distinct().collect(Collectors.toList());
        Map<String, MaterialEntity> materialMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(materialCodes)) {
            List<MaterialEntity> materialEntities = materialService.lambdaQuery()
                    .in(MaterialEntity::getCode, materialCodes)
                    .list();
            materialMap = materialEntities.stream().collect(Collectors.toMap(MaterialEntity::getCode, o -> o));
        }
        // 查询sku信息
        Set<Integer> skuIds = list.stream().map(WorkOrderEntity::getSkuId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Integer, SkuEntity> skuMap = skuService.getSkusByIds(skuIds).stream().collect(Collectors.toMap(SkuEntity::getSkuId, v -> v));
        for (WorkOrderEntity entity : list) {
            MaterialEntity materialEntity = JacksonUtil.convertObject(materialMap.get(entity.getMaterialCode()), MaterialEntity.class);
            if (materialEntity != null) {
                materialEntity.setSkuEntity(skuMap.get(entity.getSkuId()));
            }
            entity.setMaterialFields(materialEntity);
        }
    }

    /*@Override
    public ResponseData dealConstantState(Map param) {
        Date now = new Date();
        recordWorkOrderStateMapper.insertConstantRecord(
                (String) param.get(ColumnUtil.getField(OperationOrderDTO::getOperationNumber)),
                (Integer) param.get(ColumnUtil.getField(OperationOrderDTO::getState)), now);

        return ResponseData.success();
    }*/

    @Override
    public ResponseData updateProductLineRelation(Integer operationId, Integer lineId, String workOrderNum) {
        workOrderService.updateProductLineRelation(operationId, lineId, workOrderNum);
        return ResponseData.success();
    }

    /**
     * 查询工单计划数，完成数，不良数
     *
     * @param states
     * @param createDateAfter
     * @return
     */
    @Override
    public ResponseData getQuantityOfWorkOrders(String states, String createDateAfter) {

        SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATETIME_FORMAT);
        Date date = null;
        try {
            date = format.parse(createDateAfter);
        } catch (ParseException e) {
            log.error("日期转换错误", e);
        }
        // 所有产线
        List<Integer> lineIds = productionLineService.lambdaQuery()
                .select(ProductionLineEntity::getProductionLineId)
                .list().stream().map(ProductionLineEntity::getProductionLineId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(lineIds)) {
            return ResponseData.success(new ArrayList<>());
        }
        //获取当月 非创建、取消 和 非子订单 的工单
        LambdaQueryWrapper<WorkOrderEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkOrderEntity::getIsPid, false);
        wrapper.in(WorkOrderEntity::getLineId, lineIds);
        wrapper.in(StringUtils.isNotBlank(states), WorkOrderEntity::getState, Arrays.asList(states.split(Constant.SEP)));
        //处理首班时间
        wrapper.ge(date != null, WorkOrderEntity::getCreateDate, dictService.getDayOutputBeginTime(date));
        List<WorkOrderEntity> list = workOrderService.list(wrapper);
        return ResponseData.success(list);
    }

    @Override
    public ResponseData getWorkOrderList(WorkOrderReqDTO dto) {
        List<WorkOrderEntity> list = workOrderService.lambdaQuery()
                .eq(Objects.nonNull(dto.getLineId()), WorkOrderEntity::getLineId, dto.getLineId())
                .eq(Objects.nonNull(dto.getDeviceId()), WorkOrderEntity::getDeviceId, dto.getDeviceId())
                .eq(Objects.nonNull(dto.getState()), WorkOrderEntity::getState, dto.getState())
                .eq(Objects.nonNull(dto.getWorkCenterId()), WorkOrderEntity::getWorkCenterId, dto.getWorkCenterId())
                .in(!CollectionUtils.isEmpty(dto.getWorkCenterIds()), WorkOrderEntity::getWorkCenterId, dto.getWorkCenterIds())
                .in(!CollectionUtils.isEmpty(dto.getStates()), WorkOrderEntity::getState, dto.getStates())
                .list();
        // 设置展示物料相关字段
        list.forEach(entity -> workOrderService.setMaterialFieldsForWorkOrderEntity(entity));
        return ResponseData.success(list);
    }

    @Override
    public ResponseData getWorkOrderIdList(WorkOrderReqDTO dto) {
        List<WorkOrderEntity> list = workOrderService.lambdaQuery()
                .eq(Objects.nonNull(dto.getLineId()), WorkOrderEntity::getLineId, dto.getLineId())
                .eq(Objects.nonNull(dto.getDeviceId()), WorkOrderEntity::getDeviceId, dto.getDeviceId())
                .eq(Objects.nonNull(dto.getState()), WorkOrderEntity::getState, dto.getState())
                .eq(Objects.nonNull(dto.getWorkCenterId()), WorkOrderEntity::getWorkCenterId, dto.getWorkCenterId())
                .in(!CollectionUtils.isEmpty(dto.getWorkCenterIds()), WorkOrderEntity::getWorkCenterId, dto.getWorkCenterIds())
                .in(!CollectionUtils.isEmpty(dto.getStates()), WorkOrderEntity::getState, dto.getStates())
                .list();
        // 设置展示物料相关字段
        if (list.isEmpty()) {
            ResponseData.success(new ArrayList<>());
        }
        return ResponseData.success(list.stream().map(WorkOrderEntity::getWorkOrderId).collect(Collectors.toList()));
    }

    /**
     * 根据产线Code，将生效状态的工单取消(至美)
     *
     * @param lineCode
     * @return
     */
    @Override
    public ResponseData delWorkOrderListByLineCode(String lineCode) {
        LambdaUpdateWrapper<WorkOrderEntity> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.eq(WorkOrderEntity::getLineCode, lineCode)
                .eq(WorkOrderEntity::getState, WorkOrderStateEnum.RELEASED.getCode())
                .set(WorkOrderEntity::getState, WorkOrderStateEnum.CANCELED.getCode());
        workOrderService.update(lambdaUpdateWrapper);
        return success();
    }

    @Override
    public ResponseData getMonthNewRecord() {
        return success(workOrderMapper.getMonthNewRecord());
    }

    @Override
    public ResponseData approveBatch(ApproveBatchDTO dto) {
//        if (!CollectionUtils.isEmpty(createWorkIds)) {
//            workOrderService.lambdaUpdate()
//                    .in(WorkOrderEntity::getWorkOrderId, createWorkIds)
//                    .set(WorkOrderEntity::getState, WorkOrderStateEnum.RELEASED.getCode())
//                    .set(WorkOrderEntity::getActualApprover, username)
//                    .set(WorkOrderEntity::getApprovalStatus, ApprovalStatusEnum.APPROVED.getCode())
//                    .update();
//        }
        workOrderService.approveBatch(dto);
        return success();
    }

    @Override
    public ResponseData getOrderWorkOrderRelationByWorkOrderId(Integer workOrderId, String orderType) {
        return success(orderWorkOrderService.lambdaQuery()
                .eq(OrderWorkOrderEntity::getWorkOrderId, workOrderId)
                .eq(StringUtils.isNotBlank(orderType), OrderWorkOrderEntity::getOrderType, orderType)
                .list());
    }

    @Override
    public ResponseData getListByNumbers(List<String> workOrderNumbers) {
        if (CollectionUtils.isEmpty(workOrderNumbers)) {
            return null;
        }
        LambdaQueryWrapper<WorkOrderEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers);
        List<WorkOrderEntity> list = workOrderService.list(queryWrapper);
        return ResponseData.success(list);
    }

    @Override
    public ResponseData listWorkOrderRelationOrderByIds(List<Integer> workOrderIds) {
        List<WorkOrderEntity> workOrderEntityList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(workOrderIds)) {
            List<OrderWorkOrderEntity> list = orderWorkOrderService.lambdaQuery()
                    .in(OrderWorkOrderEntity::getWorkOrderId, workOrderIds)
                    .eq(OrderWorkOrderEntity::getOrderType, OrderNumTypeEnum.PRODUCT_ORDER.getTypeCode())
                    .list();
            if (CollectionUtils.isEmpty(list)) {
                return ResponseData.success(workOrderEntityList);
            }
            List<Integer> collect = list.stream().map(OrderWorkOrderEntity::getWorkOrderId).collect(Collectors.toList());
            workOrderEntityList = workOrderService.lambdaQuery()
                    .in(WorkOrderEntity::getWorkOrderId, collect)
                    .list();
            // 班组名称
            Set<Integer> teamIdSet = workOrderEntityList.stream().map(WorkOrderEntity::getTeamId).filter(Objects::nonNull).collect(Collectors.toSet());
            Map<Integer, String> teamIdNameMap = CollectionUtils.isEmpty(teamIdSet) ? new HashMap<>(2) : sysTeamService.listByIds(teamIdSet).stream().collect(Collectors.toMap(SysTeamEntity::getId, SysTeamEntity::getTeamName));
            Set<Integer> workCenterIdSet = workOrderEntityList.stream().map(WorkOrderEntity::getWorkCenterId).filter(Objects::nonNull).collect(Collectors.toSet());
            Map<Integer, String> workCenterIdTypeMap = CollectionUtils.isEmpty(workCenterIdSet) ? new HashMap<>(2) : workCenterService.listByIds(workCenterIdSet).stream().collect(Collectors.toMap(WorkCenterEntity::getId, WorkCenterEntity::getType));
            Set<Integer> deviceIdSet = workOrderEntityList.stream().map(WorkOrderEntity::getDeviceId).filter(Objects::nonNull).collect(Collectors.toSet());
            Map<Integer, String> deviceIdNameMap = CollectionUtils.isEmpty(deviceIdSet) ? new HashMap<>(2) : deviceService.listByIds(deviceIdSet).stream().collect(Collectors.toMap(DeviceEntity::getDeviceId, DeviceEntity::getDeviceName));

            //处理工单的不良描述及报工照片
            for (WorkOrderEntity entity : workOrderEntityList) {
                //String workOrderNumber = entity.getWorkOrderNumber();
                //ReportLineEntity defectAndPics = reportLineService.getReportDefectAndPicsByWorkOrder(workOrderNumber);
                //String defectDesc = defectAndPics.getDefectDesc();
                //List<String> pictureUrls = Arrays.asList(defectAndPics.getPicUrls());
                //entity.setDefectDesc(defectDesc);
                //entity.setPictureUrls(pictureUrls);
                //班组和设备名称
                entity.setDeviceName(deviceIdNameMap.get(entity.getDeviceId()));
                entity.setTeamName(teamIdNameMap.get(entity.getTeamId()));
                //拿到工作中心type
                entity.setWorkCenterType(workCenterIdTypeMap.get(entity.getWorkCenterId()));
            }
        }
        return ResponseData.success(workOrderEntityList);
    }

    @Override
    public ResponseData getMultiLevelBom(String materialCode, String workOrderNum) {
        BomEntity bom = workOrderService.getMultiLevelBom(materialCode, workOrderNum);
        return ResponseData.success(bom.getBomRawMaterialEntities());
    }

    @Override
    public ResponseData updateBatchById(List<com.yelink.dfscommon.entity.dfs.WorkOrderEntity> updateWorkOrders) {
        List<WorkOrderEntity> updates = new ArrayList();
        // 复制属性值
        for (com.yelink.dfscommon.entity.dfs.WorkOrderEntity updateWorkOrder : updateWorkOrders) {
            WorkOrderEntity build = WorkOrderEntity.builder().build();
            BeanUtils.copyProperties(updateWorkOrder, build);
            updates.add(build);
        }
        workOrderService.updateBatchById(updates);
        return ResponseData.success();
    }

    @Override
    public ResponseData saveOrUpdateBatch(List<com.yelink.dfscommon.entity.dfs.WorkOrderEntity> workOrders) {
        List<WorkOrderEntity> workOrderEntities = JacksonUtil.convertArray(workOrders, WorkOrderEntity.class);
        workOrderService.saveOrUpdateBatch(workOrderEntities);
        return ResponseData.success();
    }

    @Override
    public ResponseData setProductionBasicUnitIdAndIsolationId(com.yelink.dfscommon.entity.dfs.WorkOrderEntity workOrderEntity) {
        WorkOrderEntity entity = JacksonUtil.convertObject(workOrderEntity, WorkOrderEntity.class);
        workOrderService.setProductionBasicUnitIdAndIsolationId(entity);
        workOrderEntity.setProductionBasicUnitId(entity.getProductionBasicUnitId());
        workOrderEntity.setIsolationId(entity.getIsolationId());
        return ResponseData.success(workOrderEntity);
    }

    @Override
    public ResponseData saveOrderWorkOrderRelation(List<com.yelink.dfscommon.entity.dfs.OrderWorkOrderEntity> orderWorkOrderEntities) {
        orderWorkOrderService.saveBatch(JacksonUtil.convertArray(orderWorkOrderEntities, OrderWorkOrderEntity.class));
        return ResponseData.success();
    }

    @Override
    public ResponseData batchRemoveWorkOrder(List<String> workOrderNumbers) {
        if (!CollectionUtils.isEmpty(workOrderNumbers)) {
            List<WorkOrderEntity> workOrderEntities = workOrderService.lambdaQuery().in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers).list();
            for (WorkOrderEntity workOrderEntity : workOrderEntities) {
                workOrderService.deleteById(workOrderEntity.getWorkOrderId(), null);
            }
        }
        return ResponseData.success();
    }

    @Override
    public ResponseData schedulingUpdateWorkOrder(WorkOrderSchedulingDTO dto) {
        WorkOrderEntity workOrderEntity = workOrderService.getWorkOrderByNumber(dto.getWorkOrderNumber());
        workOrderEntity.setStartDate(dto.getStartDate());
        workOrderEntity.setEndDate(dto.getEndDate());
        workOrderEntity.setSchedulingCount(dto.getSchedulingCount());
        workOrderEntity.setSchedulingSequence(dto.getSchedulingSequence());
        workOrderService.updateByWorkId(workOrderEntity, null);
        return ResponseData.success();
    }

    @Override
    public ResponseData getMaterialListByWorkOrderNumber(String workOrderNumber) {
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
        BomEntity bomEntity = bomService.getLatestBomByCode(workOrderEntity.getMaterialCode(), workOrderEntity.getSkuId());
        if (bomEntity == null) {
            return ResponseData.success(new ArrayList<>());
        }
        for (BomRawMaterialEntity bomRawMaterialEntity : bomEntity.getBomRawMaterialEntities()) {
            // 算法： 计划数= （工单计划数量 * bom分子）/ bom分母）
            Rational planQuantityRational = new Rational(workOrderEntity.getPlanQuantity());
            Rational coefficientRational = new Rational(bomRawMaterialEntity.getNum().doubleValue(), bomRawMaterialEntity.getNumber().doubleValue());
            Rational planNum = planQuantityRational.mulitiply(coefficientRational);
            bomRawMaterialEntity.setPlanNum(planNum.doubleValue());
        }
        return ResponseData.success(bomEntity.getBomRawMaterialEntities());
    }

    @Override
    public ResponseData getWorkOrderByDeviceId(Integer deviceId) {
        List<WorkOrderEntity> workOrders = workOrderService.lambdaQuery()
                .eq(WorkOrderEntity::getDeviceId, deviceId)
                .list();
        Map<String, WorkOrderEntity> workOrderNumberMap = workOrders.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, Function.identity()));
        List<String> workOrderNumbers = workOrders.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(workOrderNumbers)) {
            // 没有工单， 返回空
            return ResponseData.success();
        }
        // 按照投产顺序来
        List<OrderExecuteSeqEntity> orderExecuteSeqEntities = orderExecuteSeqService.lambdaQuery()
                .in(OrderExecuteSeqEntity::getOrderNumber, workOrderNumbers)
                .orderByDesc(OrderExecuteSeqEntity::getId)
                .list();
        List<String> innerSortWorkOrderNumbers = orderExecuteSeqEntities.stream().map(OrderExecuteSeqEntity::getOrderNumber).collect(Collectors.toList());
        // 由于已经投产的工单，顺序表可能找不到。 这里将有顺序的放在前面，再合并去重
        String newestWorkOrderNumber = innerSortWorkOrderNumbers.stream().findFirst().orElse(null);
        WorkOrderEntity workOrder = workOrderNumberMap.get(newestWorkOrderNumber);
        return ResponseData.success(BeanUtil.copyProperties(workOrder, WorkOrderVO.class));
    }

    @Override
    public ResponseData getSaleOrderByWorkOrderId(String workOrderNumber) {
        SaleOrderEntity saleOrderEntity = null;
        WorkOrderEntity workOrderEntity = workOrderService.getWorkOrderByNumber(workOrderNumber);
        if (workOrderEntity == null) {
            return ResponseData.success();
        }
        List<OrderWorkOrderEntity> workOrderRelations = orderWorkOrderService.getByWorkOrderId(workOrderEntity.getWorkOrderId(), "saleOrder");
        if (!CollectionUtils.isEmpty(workOrderRelations)) {
            OrderWorkOrderEntity orderWorkOrderEntity = workOrderRelations.get(0);
            saleOrderEntity = extSaleOrderInterface.selectSaleOrderById(orderWorkOrderEntity.getOrderId());
        }
        return ResponseData.success(saleOrderEntity);
    }

    @Override
    public ResponseData recordDeleteRecord(List<DeleteRecordEntity> recordEntities) {
        if (CollectionUtils.isEmpty(recordEntities)) {
            return ResponseData.success();
        }
        List<com.yelink.dfs.entity.common.DeleteRecordEntity> deleteRecordEntities = JacksonUtil.convertArray(recordEntities, com.yelink.dfs.entity.common.DeleteRecordEntity.class);
        deleteRecordService.saveBatch(deleteRecordEntities);
        return ResponseData.success();
    }


    @Override
    public ResponseData updateByWorkId(com.yelink.dfscommon.entity.dfs.WorkOrderEntity workOrder) {
        WorkOrderEntity o = BeanUtil.toBean(workOrder, WorkOrderEntity.class);
        workOrderService.updateByWorkId(o, getUsername());
        return ResponseData.success();
    }

    @Override
    public ResponseData addReleasedWorkOrder(com.yelink.dfscommon.entity.dfs.WorkOrderEntity workOrder) {
        WorkOrderEntity o = BeanUtil.toBean(workOrder, WorkOrderEntity.class);
        return ResponseData.success(workOrderService.addReleasedWorkOrder(o, getUsername()));
    }

    @Override
    public ResponseData getWorkOrderByFidProcedure(String productOrderNumber, Integer fid) {
        List<WorkOrderEntity> list = workOrderService.getWorkOrderByFidProcedure(productOrderNumber, fid);
        return ResponseData.success(list);
    }


    @Override
    public ResponseData listForCapacityUtilizationRate(Integer workCenterId, Integer productionBasicUnitId, Long startTime, Long endTime) {
        List<WorkOrderEntity> list = workOrderScheduleService.listForCapacityUtilizationRate(workCenterId, productionBasicUnitId,new Date(startTime),new Date(endTime));
        return ResponseData.success(list);
    }

    @Override
    public ResponseData getWorkOrdersByProductOrder(String productOrderNumber) {
        List<WorkOrderEntity> workOrders = workOrderService.lambdaQuery().eq(WorkOrderEntity::getProductOrderNumber, productOrderNumber).list();
        return ResponseData.success(workOrders);
    }
}
