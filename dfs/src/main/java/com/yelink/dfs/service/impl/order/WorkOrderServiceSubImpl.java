package com.yelink.dfs.service.impl.order;

import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.order.CustomerEntity;
import com.yelink.dfs.entity.order.CustomerMaterialListEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitRelationEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.WorkOrderSmartUpdateDTO;
import com.yelink.dfs.entity.product.CraftEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.ProcedureEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.open.v1.workOrder.dto.CraftProcedureEntityUpsertDTO;
import com.yelink.dfs.open.v1.workOrder.dto.WorkOrderUpdateInsertDTO;
import com.yelink.dfs.open.v2.common.constant.BatchOperationErrorType;
import com.yelink.dfs.open.v2.common.util.BatchOperationResultBuilder;
import com.yelink.dfs.open.v2.order.dto.WorkOrderBatchInsertDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderDeleteDTO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderBatchDeleteResultVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderBatchInsertResultVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderSyncResultVO;
import com.yelink.dfs.service.common.config.OrderTypeConfigService;
import com.yelink.dfs.service.order.CustomerMaterialListService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitRelationService;
import com.yelink.dfs.service.order.WorkOrderSubService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.constant.CategoryTypeEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.dto.ams.open.order.ProductOrderDetailDTO;
import com.yelink.dfscommon.dto.ams.open.order.SaleOrderDetailDTO;
import com.yelink.dfscommon.dto.common.config.OrderTypeInfoVO;
import com.yelink.dfscommon.entity.ams.ProductOrderEntity;
import com.yelink.dfscommon.entity.ams.SaleOrderEntity;
import com.yelink.dfscommon.entity.ams.SaleOrderMaterialEntity;
import com.yelink.dfscommon.entity.dfs.SysTeamEntity;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import com.yelink.dfscommon.exception.BatchOperationException;
import com.yelink.dfscommon.utils.FieldUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2024/7/31
 */
@Service
@Slf4j
public class WorkOrderServiceSubImpl extends WorkOrderServiceImpl implements WorkOrderSubService {

    @Resource
    @Lazy
    private WorkOrderBasicUnitRelationService basicUnitRelationService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void upsert(WorkOrderUpdateInsertDTO dto) throws ResponseException {
        WorkOrderEntity entity = JacksonUtil.convertObject(dto, WorkOrderEntity.class);
        entity.setOperateByApi(true);
        Date now = new Date();
        WorkOrderEntity one = this.lambdaQuery().eq(WorkOrderEntity::getWorkOrderNumber, dto.getWorkOrderNumber()).one();
        if (one != null) {
            //先把数据库值赋予入参，再完善字段
            FieldUtil.copyValueTo(one, entity);
        }
        //设置计划员信息
        if (StringUtils.isNotBlank(dto.getMagName())) {
            SysUserEntity user = userService.getUserByUsername(entity.getMagName());
            if (user == null) {
                throw ResponseException.buildByFields(RespCodeEnum.USER_NOT_EXIST, WorkOrderUpdateInsertDTO::getMagName);
            }
            entity.setMagNickname(user.getNickname());
            entity.setMagPhone(user.getMobile());
        }
        //设置客户信息
        if (StringUtils.isNotBlank(dto.getCustomerCode())) {
            CustomerEntity customer = customerService.lambdaQuery().eq(CustomerEntity::getCustomerCode, dto.getCustomerCode()).one();
            if (customer == null) {
                throw ResponseException.buildByFields(RespCodeEnum.CUSTOMER_IS_NOT_EXIST, WorkOrderUpdateInsertDTO::getCustomerCode);
            }
            entity.setCustomerName(customer.getCustomerName());
        }
        //设置生产订单信息，更新时需要isUpdateRelateOrder为true才更新，提高效率
        if ((one == null || dto.getIsUpdateRelateOrder()) && StringUtils.isNotBlank(dto.getProductOrderNumber())) {
            ProductOrderEntity productOrderEntity = extProductOrderInterface.selectProductOrderByNumber(ProductOrderDetailDTO.builder().productOrderNumber(entity.getProductOrderNumber()).build());
            if (productOrderEntity == null) {
                throw ResponseException.buildByFields(RespCodeEnum.PRODUCT_ORDER_NOT_FOUND, WorkOrderUpdateInsertDTO::getProductOrderNumber);
            }
            entity.setProductOrderList(Arrays.asList(productOrderEntity));
            entity.setRelatedProductOrderMaterialLineNumber(productOrderEntity.getProductOrderMaterial().getLineNumber());
        }
        //需要更新，但是不传，则为取消关联
        if (dto.getIsUpdateRelateOrder() && StringUtils.isBlank(dto.getProductOrderNumber())) {
            entity.setProductOrderNumber(null);
        }
        //设置销售订单信息，更新时需要isUpdateRelateOrder为true才更新，提高效率
        if ((one == null || dto.getIsUpdateRelateOrder()) && StringUtils.isNotBlank(dto.getSaleOrderNumber())) {
            SaleOrderEntity saleOrderEntity = extSaleOrderInterface.selectSaleOrderByNumber(SaleOrderDetailDTO.builder().saleOrderNumber(entity.getSaleOrderNumber()).build());
            if (saleOrderEntity == null) {
                throw ResponseException.buildByFields(RespCodeEnum.SALE_ORDER_NOT_FOUND, WorkOrderUpdateInsertDTO::getSaleOrderNumber);
            }
            entity.setSaleOrderList(Arrays.asList(saleOrderEntity));
            List<SaleOrderMaterialEntity> saleOrderMaterials = saleOrderEntity.getSaleOrderMaterials().stream().filter(o -> o.getLineNumber().equals(dto.getRelatedSaleOrderMaterialLineNumber())).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(saleOrderMaterials)) {
                //设置销售订单物料行id
                entity.setRelateOrderMaterialId(saleOrderMaterials.get(0).getId());
            }
        }
        //需要更新，但是不传，则为取消关联
        if (dto.getIsUpdateRelateOrder() && StringUtils.isBlank(dto.getSaleOrderNumber())) {
            entity.setSaleOrderNumber(null);
            entity.setRelateOrderMaterialId(null);
        }
        //设置工艺id
        if (StringUtils.isNotBlank(dto.getCraftCode())) {
            CraftEntity craft = craftService.getCraftByCode(entity.getCraftCode());
            if (craft == null) {
                throw ResponseException.buildByFields(RespCodeEnum.CRAFT_CODE_NOT_FOUNT, WorkOrderUpdateInsertDTO::getCraftCode);
            }
            entity.setCraftId(craft.getCraftId());
        }
        //设置工艺工序
        List<CraftProcedureEntityUpsertDTO> craftProcedureEntityDTO = dto.getCraftProcedureEntities();
        if (StringUtils.isNotBlank(dto.getCraftCode()) && !CollectionUtils.isEmpty(craftProcedureEntityDTO)) {
            CraftEntity craft = craftService.getCraftByCode(dto.getCraftCode());
            if (craft == null) {
                throw ResponseException.buildByFields(RespCodeEnum.CRAFT_CODE_NOT_FOUNT, WorkOrderUpdateInsertDTO::getCraftProcedureEntities);
            }
            List<CraftProcedureEntity> craftProcedureEntities = new ArrayList<>();
            CraftProcedureService craftProcedureService = SpringUtil.getBean(CraftProcedureService.class);

            for (CraftProcedureEntityUpsertDTO procedureEntityDTO : craftProcedureEntityDTO) {
                CraftProcedureEntity craftProcedure = null;

                // 优先使用工艺工序id进行查询
                if (procedureEntityDTO.getCraftProcedureId() != null) {
                    craftProcedure = craftProcedureService.lambdaQuery()
                            .eq(CraftProcedureEntity::getId, procedureEntityDTO.getCraftProcedureId())
                            .eq(CraftProcedureEntity::getCraftId, craft.getCraftId())
                            .one();
                    if (craftProcedure == null) {
                        throw ResponseException.buildByFields(RespCodeEnum.CRAFT_PROCEDURE_CODE_NOT_FOUNT, WorkOrderUpdateInsertDTO::getCraftProcedureEntities);
                    }
                } else {
                    // 如果没有提供工艺工序id，则使用工序编码和工序名称查询
                    if (StringUtils.isBlank(procedureEntityDTO.getProcedureCode()) || StringUtils.isBlank(procedureEntityDTO.getProcedureName())) {
                        throw ResponseException.buildByFields(RespCodeEnum.PROCEDURE_CODE_NOT_FOUNT, WorkOrderUpdateInsertDTO::getCraftProcedureEntities);
                    }

                    ProcedureEntity procedure = procedureService.getProcedureByCode(procedureEntityDTO.getProcedureCode());
                    if (procedure == null) {
                        throw ResponseException.buildByFields(RespCodeEnum.PROCEDURE_CODE_NOT_FOUNT, WorkOrderUpdateInsertDTO::getCraftProcedureEntities);
                    }

                    craftProcedure = craftProcedureService.lambdaQuery()
                            .eq(CraftProcedureEntity::getCraftId, craft.getCraftId())
                            .eq(CraftProcedureEntity::getProcedureId, procedure.getProcedureId())
                            .eq(CraftProcedureEntity::getProcedureName, procedureEntityDTO.getProcedureName())
                            .one();
                    if (craftProcedure == null) {
                        throw ResponseException.buildByFields(RespCodeEnum.CRAFT_PROCEDURE_CODE_NOT_FOUNT, WorkOrderUpdateInsertDTO::getCraftProcedureEntities);
                    }
                }

                craftProcedureEntities.add(craftProcedure);
            }
            entity.setCraftProcedureEntities(craftProcedureEntities);
        }
        //设置工作中心id、名称
        if (StringUtils.isNotBlank(dto.getWorkCenterCode())) {
            WorkCenterEntity center = workCenterService.getCenterByCode(entity.getWorkCenterCode());
            if (center == null) {
                throw ResponseException.buildByFields(RespCodeEnum.WORK_CENTER_IS_NOT_FOUND, WorkOrderUpdateInsertDTO::getWorkCenterCode);
            }
            entity.setWorkCenterId(center.getId());
            entity.setWorkCenterName(center.getName());
            entity.setWorkCenterType(center.getType());
        }
        //设置产线、班组、设备信息到productBasicUnits
        //如果填了productBasicUnits，优先以productBasicUnits为准，lineId、deviceId这些无效
        boolean isUpdateProductBasicUnitRelation = false;
        boolean isBindBasicUnitByOldVersion = StringUtils.isNotBlank(dto.getLineCode()) || StringUtils.isNotBlank(dto.getTeamCode()) || StringUtils.isNotBlank(dto.getDeviceCode());
        if (!CollectionUtils.isEmpty(dto.getProductBasicUnits())) {
            List<WorkOrderBasicUnitRelationEntity> basicUnitRelationEntities = dto.getProductBasicUnits()
                    .stream().map(o -> WorkOrderBasicUnitRelationEntity.builder()
                            .workCenterId(o.getWorkCenterId())
                            .productionBasicUnitId(o.getProductionBasicUnitId())
                            .build())
                    .collect(Collectors.toList());
            entity.setProductBasicUnits(basicUnitRelationEntities);
            isUpdateProductBasicUnitRelation = true;
        } else if (isBindBasicUnitByOldVersion) {
            List<WorkOrderBasicUnitRelationEntity> basicUnitRelationEntities = new ArrayList<>();
            //设置产线id、名称
            if (StringUtils.isNotBlank(dto.getLineCode())) {
                ProductionLineEntity line = productionLineService.getEntityByLineCode(entity.getLineCode());
                if (line == null) {
                    throw ResponseException.buildByFields(RespCodeEnum.LINE_NOT_FOUND, WorkOrderUpdateInsertDTO::getLineCode);
                }
//                entity.setLineId(line.getProductionLineId());
//                entity.setLineName(line.getName());
                basicUnitRelationEntities = dto.getProductBasicUnits()
                        .stream().map(o -> WorkOrderBasicUnitRelationEntity.builder()
                                .workCenterId(entity.getWorkCenterId())
                                .productionBasicUnitId(line.getProductionLineId())
                                .build())
                        .collect(Collectors.toList());
            }
            //设置班组id、名称
            if (StringUtils.isNotBlank(dto.getTeamCode())) {
                SysTeamEntity team = sysTeamService.getTeamByCode(dto.getTeamCode());
                if (team == null) {
                    throw ResponseException.buildByFields(RespCodeEnum.TEAM_NOT_FOUND, WorkOrderUpdateInsertDTO::getTeamCode);
                }
//                entity.setTeamId(team.getId());
//                entity.setTeamName(team.getTeamName());
                basicUnitRelationEntities = dto.getProductBasicUnits()
                        .stream().map(o -> WorkOrderBasicUnitRelationEntity.builder()
                                .workCenterId(entity.getWorkCenterId())
                                .productionBasicUnitId(team.getId())
                                .build())
                        .collect(Collectors.toList());
            }
            //设置设备id
            if (StringUtils.isNotBlank(dto.getDeviceCode())) {
                DeviceEntity device = deviceService.lambdaQuery().eq(DeviceEntity::getDeviceCode, entity.getDeviceCode()).one();
                if (device == null) {
                    throw ResponseException.buildByFields(RespCodeEnum.DEVICE_NOT_FOUND, WorkOrderUpdateInsertDTO::getDeviceCode);
                }
//                entity.setDeviceId(device.getDeviceId());
//                entity.setDeviceName(device.getDeviceName());
                basicUnitRelationEntities = dto.getProductBasicUnits()
                        .stream().map(o -> WorkOrderBasicUnitRelationEntity.builder()
                                .workCenterId(entity.getWorkCenterId())
                                .productionBasicUnitId(device.getDeviceId())
                                .build())
                        .collect(Collectors.toList());
            }
            entity.setProductBasicUnits(basicUnitRelationEntities);
            isUpdateProductBasicUnitRelation = true;
        }
        //设置客户物料名称规格
        if (StringUtils.isNotBlank(dto.getCustomerMaterialCode())) {
            CustomerMaterialListService customerMaterialListService = SpringUtil.getBean(CustomerMaterialListService.class);
            CustomerMaterialListEntity customerMaterial = customerMaterialListService.lambdaQuery()
                    .eq(CustomerMaterialListEntity::getCustomerMaterialCode, dto.getCustomerMaterialCode())
                    .eq(CustomerMaterialListEntity::getCustomerCode, dto.getCustomerCode())
                    .one();
            if (customerMaterial == null) {
                throw ResponseException.buildByFields(RespCodeEnum.CUSTOMER_MATERIAL_NOT_FOUND, WorkOrderUpdateInsertDTO::getCustomerMaterialCode);
            }
            entity.setCustomerMaterialName(customerMaterial.getCustomerMaterialName());
            entity.setCustomerSpecification(customerMaterial.getCustomerMaterialStandard());
        }
        //设置工单关联班组id，更新时需要isUpdateRelevanceResource为true才更新，提高效率
        if ((one == null || dto.getIsUpdateRelevanceResource()) && !CollectionUtils.isEmpty(dto.getRelevanceTeamCodes())) {
            List<Integer> teamIdList = sysTeamService.lambdaQuery()
                    .select(SysTeamEntity::getId)
                    .in(SysTeamEntity::getTeamCode, dto.getRelevanceTeamCodes())
                    .list().stream().map(SysTeamEntity::getId).collect(Collectors.toList());
            entity.setRelevanceTeamIds(teamIdList);
        }
        //设置工单关联设备id，更新时需要isUpdateRelevanceResource为true才更新，提高效率
        if ((one == null || dto.getIsUpdateRelevanceResource()) && !CollectionUtils.isEmpty(dto.getRelevanceDeviceCodes())) {
            List<Integer> deviceIdList = deviceService.lambdaQuery()
                    .select(DeviceEntity::getDeviceId)
                    .in(DeviceEntity::getDeviceCode, dto.getRelevanceDeviceCodes())
                    .list().stream().map(DeviceEntity::getDeviceId).collect(Collectors.toList());
            entity.setRelevanceDeviceIds(deviceIdList);
        }
        //设置工单关联产线id，更新时需要isUpdateRelevanceResource为true才更新，提高效率
        if ((one == null || dto.getIsUpdateRelevanceResource()) && !CollectionUtils.isEmpty(dto.getRelevanceLineCodes())) {
            List<Integer> lineIdList = productionLineService.lambdaQuery()
                    .select(ProductionLineEntity::getProductionLineId)
                    .in(ProductionLineEntity::getProductionLineCode, dto.getRelevanceLineCodes())
                    .list().stream().map(ProductionLineEntity::getProductionLineId).collect(Collectors.toList());
            entity.setRelevanceLineIds(lineIdList);
        }
        OrderTypeConfigService orderTypeConfigService = SpringUtil.getBean(OrderTypeConfigService.class);

        if (one == null) {
            if (StringUtils.isBlank(entity.getOrderType())) {
                OrderTypeInfoVO defaultOrderTypeVO = orderTypeConfigService.getDefaultOrderTypeCodeByCategoryCode(CategoryTypeEnum.WORK_ORDER.getTypeCode());
                entity.setOrderType(defaultOrderTypeVO.getOrderType());
                entity.setBusinessType(defaultOrderTypeVO.getBusinessTypeCode());
            } else {
                entity.setOrderType(entity.getOrderType());
                OrderTypeInfoVO orderTypeInfoVO = orderTypeConfigService.getBusinessTypeByCategoryCodeAndOrderTypeCode(CategoryTypeEnum.WORK_ORDER.getTypeCode(), entity.getOrderType());
                entity.setBusinessType(orderTypeInfoVO.getBusinessTypeCode());
            }
            entity.setPriority(StringUtils.isBlank(entity.getPriority()) ? NORMAL : entity.getPriority());
            //新增
            entity.setUpdateDate(entity.getUpdateDate() == null ? now : entity.getUpdateDate());
            entity.setCreateDate(entity.getCreateDate() == null ? now : entity.getCreateDate());
            if (WorkOrderStateEnum.CREATED.getCode().equals(entity.getState())) {
                add(entity);
            } else {
                addReleasedWorkOrder(entity, entity.getCreateBy());
            }
        } else {
            //更新
            entity.setUpdateDate(new Date());
            WorkOrderSmartUpdateDTO build = WorkOrderSmartUpdateDTO.builder()
                    .isCalPlannedWorkHours(false)
                    .isUpdateProjectContract(false)
//                    .isUpdateWorkOrderPlan(false)
                    .isUpdateMaterialPlan(false)
                    .isUpdateFile(false)
                    .isUpdateWorkOrderTeam(false)
                    .isUpdateProcedureRelation(false)
                    .isUpdateProductBasicUnitRelation(isUpdateProductBasicUnitRelation)
                    .isUpdateRelateOrder(dto.getIsUpdateRelateOrder())
                    .isUpdateRelevanceResource(dto.getIsUpdateRelevanceResource())
                    .workOrder(entity).username(entity.getUpdateBy()).build();
            this.updateByWorkId(build);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkOrderSyncResultVO sync(List<WorkOrderUpdateInsertDTO> dtos) {
        // 使用工具类构建结果
        BatchOperationResultBuilder<WorkOrderSyncResultVO.WorkOrderSyncFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        List<String> insertedWorkOrderNumbers = new ArrayList<>();
        List<String> updatedWorkOrderNumbers = new ArrayList<>();

        // 批量查询已存在的工单
        Set<String> existingWorkOrderNumbers = new HashSet<>();
        if (!CollectionUtils.isEmpty(dtos)) {
            List<WorkOrderEntity> existingWorkOrders = this.lambdaQuery()
                    .in(WorkOrderEntity::getWorkOrderNumber,
                        dtos.stream().map(WorkOrderUpdateInsertDTO::getWorkOrderNumber).distinct().collect(Collectors.toList()))
                    .list();
            existingWorkOrderNumbers = existingWorkOrders.stream()
                    .map(WorkOrderEntity::getWorkOrderNumber)
                    .collect(Collectors.toSet());
        }

        // 处理每个工单
        for (WorkOrderUpdateInsertDTO dto : dtos) {
            String workOrderNumber = dto.getWorkOrderNumber();

            // 验证必填字段：工单号不能为空
            if (StringUtils.isBlank(workOrderNumber)) {
                resultBuilder.addFailure(WorkOrderSyncResultVO.WorkOrderSyncFailureVO.builder()
                        .workOrderNumber(workOrderNumber)
                        .failureReason(RespCodeEnum.DFS_WORK_ORDER_BATCH_NUMBER_REQUIRED.getMsgDes())
                        .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                        .errorCode(RespCodeEnum.DFS_WORK_ORDER_BATCH_NUMBER_REQUIRED.getMsgCode())
                        .build());
                continue;
            }

            String operationType = existingWorkOrderNumbers.contains(workOrderNumber) ? "UPDATE" : "INSERT";

            try {
                // 执行同步操作（新增或更新）
                upsert(dto);
                // 记录成功操作
                resultBuilder.addSuccess(workOrderNumber);
                if ("INSERT".equals(operationType)) {
                    insertedWorkOrderNumbers.add(workOrderNumber);
                } else {
                    updatedWorkOrderNumbers.add(workOrderNumber);
                }
            } catch (Exception e) {
                log.error("同步生产工单失败，工单号：{}, 错误：{}", workOrderNumber, e.getMessage(), e);
                String errorMsg = "同步生产工单失败，工单号:" + workOrderNumber + ", 错误：{}" + e.getMessage();
                throw new ResponseException(errorMsg);
                // 确定错误类型
//                resultBuilder.addFailure(WorkOrderSyncResultVO.WorkOrderSyncFailureVO.builder()
//                        .workOrderNumber(workOrderNumber)
//                        .failureReason(e.getMessage())
//                        .errorType(BatchOperationErrorType.SYSTEM_ERROR)
//                        .errorCode(e instanceof ResponseException ? ((ResponseException) e).getCode() : RespCodeEnum.DFS_WORK_ORDER_BATCH_SYNC_ERROR.getMsgCode())
//                        .build());
            }
        }

        // 构建结果
        WorkOrderSyncResultVO result = JacksonUtil.convertObject(resultBuilder, WorkOrderSyncResultVO.class);
        result.setInsertedWorkOrderNumbers(insertedWorkOrderNumbers);
        result.setUpdatedWorkOrderNumbers(updatedWorkOrderNumbers);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkOrderBatchInsertResultVO batchInsertWorkOrders(WorkOrderBatchInsertDTO dto) {
        List<WorkOrderUpdateInsertDTO> workOrders = dto.getWorkOrders();
        // 使用工具类构建结果
        BatchOperationResultBuilder<WorkOrderBatchInsertResultVO.WorkOrderBatchInsertFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        // 第一阶段：验证所有数据
        List<WorkOrderUpdateInsertDTO> validWorkOrders = new ArrayList<>();
        Set<String> workOrderNumbers = workOrders.stream().map(WorkOrderUpdateInsertDTO::getWorkOrderNumber).collect(Collectors.toSet());

        // 批量查询已存在的工单
        Map<String, WorkOrderEntity> existingWorkOrdersMap = this.lambdaQuery()
                .in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers)
                .list().stream()
                .collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, entity -> entity));

        for (WorkOrderUpdateInsertDTO workOrderDto : workOrders) {
            try {
                // 验证工单是否已存在
                if (existingWorkOrdersMap.containsKey(workOrderDto.getWorkOrderNumber())) {
                    resultBuilder.addFailure(WorkOrderBatchInsertResultVO.WorkOrderBatchInsertFailureVO.builder()
                            .workOrderNumber(workOrderDto.getWorkOrderNumber())
                            .failureReason(RespCodeEnum.DFS_WORK_ORDER_BATCH_ALREADY_EXISTS.getMsgDes())
                            .errorType(BatchOperationErrorType.DATA_ALREADY_EXISTS)
                            .errorCode(RespCodeEnum.DFS_WORK_ORDER_BATCH_ALREADY_EXISTS.getMsgCode())
                            .build());
                    continue;
                }

                // 验证必填字段
                if (StringUtils.isBlank(workOrderDto.getWorkOrderNumber())) {
                    resultBuilder.addFailure(WorkOrderBatchInsertResultVO.WorkOrderBatchInsertFailureVO.builder()
                            .workOrderNumber(workOrderDto.getWorkOrderNumber())
                            .failureReason(RespCodeEnum.DFS_WORK_ORDER_BATCH_NUMBER_REQUIRED.getMsgDes())
                            .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                            .errorCode(RespCodeEnum.DFS_WORK_ORDER_BATCH_NUMBER_REQUIRED.getMsgCode())
                            .build());
                    continue;
                }

                validWorkOrders.add(workOrderDto);
                resultBuilder.addSuccess(workOrderDto.getWorkOrderNumber());

            } catch (Exception e) {
                log.error("批量新增生产工单验证失败，工单号：{}, 错误：{}", workOrderDto.getWorkOrderNumber(), e.getMessage(), e);
                resultBuilder.addFailure(WorkOrderBatchInsertResultVO.WorkOrderBatchInsertFailureVO.builder()
                        .workOrderNumber(workOrderDto.getWorkOrderNumber())
                        .failureReason(e.getMessage())
                        .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                        .errorCode(RespCodeEnum.DFS_WORK_ORDER_BATCH_VALIDATION_ERROR.getMsgCode())
                        .build());
            }
        }

        // 如果有失败项，抛出异常触发事务回滚
        if (resultBuilder.getFailedCount() > 0) {
            WorkOrderBatchInsertResultVO result = JacksonUtil.convertObject(resultBuilder, WorkOrderBatchInsertResultVO.class);
            throw new BatchOperationException("批量新增生产工单操作失败，存在" + resultBuilder.getFailedCount() + "个失败项", result);
        }

        // 第二阶段：执行所有操作
        for (WorkOrderUpdateInsertDTO workOrderDto : validWorkOrders) {
            try {
                // 新增工单
                upsert(workOrderDto);
            } catch (Exception e) {
                log.error("批量新增生产工单执行失败，工单号：{}, 错误：{}", workOrderDto.getWorkOrderNumber(), e.getMessage(), e);
                // 执行阶段出现异常，直接抛出触发回滚
                throw new BatchOperationException("批量新增生产工单执行失败，工单号：" + workOrderDto.getWorkOrderNumber() + "，错误：" + e.getMessage(), e, null);
            }
        }

        // 构建结果
        return JacksonUtil.convertObject(resultBuilder, WorkOrderBatchInsertResultVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkOrderBatchDeleteResultVO batchDeleteWorkOrders(WorkOrderDeleteDTO dto) {
        if (CollectionUtils.isEmpty(dto.getWorkOrderNumbers())) {
            throw new ResponseException(RespCodeEnum.PARAM_EXCEPTION);
        }
        List<String> workOrderNumbers = dto.getWorkOrderNumbers();
        // 使用工具类构建结果
        BatchOperationResultBuilder<WorkOrderBatchDeleteResultVO.WorkOrderBatchDeleteFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        // 批量查询已存在的工单
        Map<String, WorkOrderEntity> existingWorkOrdersMap = this.lambdaQuery()
                .in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers)
                .list().stream()
                .collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, entity -> entity));

        // 验证阶段
        for (String workOrderNumber : workOrderNumbers) {
            try {
                WorkOrderEntity existingEntity = existingWorkOrdersMap.get(workOrderNumber);
                if (existingEntity == null) {
                    resultBuilder.addFailure(WorkOrderBatchDeleteResultVO.WorkOrderBatchDeleteFailureVO.builder()
                            .workOrderNumber(workOrderNumber)
                            .failureReason(RespCodeEnum.DFS_WORK_ORDER_BATCH_NOT_FOUND.getMsgDes())
                            .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                            .errorCode(RespCodeEnum.DFS_WORK_ORDER_BATCH_NOT_FOUND.getMsgCode())
                            .build());
                    continue;
                }

                // 验证工单状态是否允许删除
                if (existingEntity.getState() != null && (existingEntity.getState() == 3 || existingEntity.getState() == 5)) {
                    resultBuilder.addFailure(WorkOrderBatchDeleteResultVO.WorkOrderBatchDeleteFailureVO.builder()
                            .workOrderNumber(workOrderNumber)
                            .failureReason(RespCodeEnum.DFS_WORK_ORDER_BATCH_STATE_INVALID.getMsgDes())
                            .errorType(BatchOperationErrorType.INVALID_STATE)
                            .errorCode(RespCodeEnum.DFS_WORK_ORDER_BATCH_STATE_INVALID.getMsgCode())
                            .build());
                    continue;
                }

                resultBuilder.addSuccess(workOrderNumber);

            } catch (Exception e) {
                log.error("批量删除生产工单验证失败，工单号：{}, 错误：{}", workOrderNumber, e.getMessage(), e);
                resultBuilder.addFailure(WorkOrderBatchDeleteResultVO.WorkOrderBatchDeleteFailureVO.builder()
                        .workOrderNumber(workOrderNumber)
                        .failureReason(e.getMessage())
                        .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                        .errorCode(RespCodeEnum.DFS_WORK_ORDER_BATCH_VALIDATION_ERROR.getMsgCode())
                        .build());
            }
        }

        // 如果有失败项，抛出异常触发事务回滚
        if (resultBuilder.getFailedCount() > 0) {
            WorkOrderBatchDeleteResultVO result = JacksonUtil.convertObject(resultBuilder, WorkOrderBatchDeleteResultVO.class);
            throw new BatchOperationException("批量删除生产工单操作失败，存在" + resultBuilder.getFailedCount() + "个失败项", result);
        }

        // 执行删除操作
        for (String workOrderNumber : resultBuilder.getSuccessCodes()) {
            try {
                WorkOrderEntity existingEntity = existingWorkOrdersMap.get(workOrderNumber);
                this.removeById(existingEntity.getWorkOrderId());
            } catch (Exception e) {
                log.error("批量删除生产工单执行失败，工单号：{}, 错误：{}", workOrderNumber, e.getMessage(), e);
                // 执行阶段出现异常，直接抛出触发回滚
                throw new BatchOperationException("批量删除生产工单执行失败，工单号：" + workOrderNumber + "，错误：" + e.getMessage(), e, null);
            }
        }

        // 构建结果
        return JacksonUtil.convertObject(resultBuilder, WorkOrderBatchDeleteResultVO.class);
    }

}
