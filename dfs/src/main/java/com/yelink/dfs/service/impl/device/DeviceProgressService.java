package com.yelink.dfs.service.impl.device;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.mongodb.OperatorEnum;
import com.yelink.dfs.entity.datax.DataxProductOrderEntity;
import com.yelink.dfs.entity.datax.DataxSaleOrderEntity;
import com.yelink.dfs.entity.device.dto.DeviceProgressDetailSelectDTO;
import com.yelink.dfs.entity.device.dto.DeviceProgressSelectDTO;
import com.yelink.dfs.entity.device.progress.DeviceProgressParamDetailDocument;
import com.yelink.dfs.entity.device.progress.DeviceProgressParamDocument;
import com.yelink.dfs.entity.device.vo.DeviceProgressParamDetailVO;
import com.yelink.dfs.entity.device.vo.DeviceProgressParamVO;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.ShowExtraNameDTO;
import com.yelink.dfs.entity.order.dto.WorkOrderWrapperDTO;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.ProcedureEntity;
import com.yelink.dfs.entity.target.TargetDictEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.open.v1.mongodb.dto.ConditionDTO;
import com.yelink.dfs.service.datax.DataxProductOrderService;
import com.yelink.dfs.service.datax.DataxSaleOrderService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.mongodb.MongodbService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.product.ProcedureService;
import com.yelink.dfs.service.target.TargetDictService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 单品的设备加工参数
 * @author idea
 */
@Slf4j
@Service
public class DeviceProgressService  {

    @Resource
    private MongodbService mongodbService;
    @Resource
    private MaterialService materialService;
    @Resource
    private DeviceService deviceService;
    @Resource
    private ProcedureService procedureService;
    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private DataxSaleOrderService saleOrderService;
    @Resource
    private DataxProductOrderService productOrderService;
    @Resource
    private ModelService modelService;
    @Resource
    private TargetModelService targetModelService;
    @Resource
    private TargetDictService targetDictService;

    public Page<DeviceProgressParamVO> page(DeviceProgressSelectDTO dto) {
        // 条件为null -> 直接都不返回
        if(buildConditions(dto) == null) {
            return new Page<>();
        }
        Page<DeviceProgressParamDocument> originPage = mongodbService.page(buildConditions(dto), null, DeviceProgressParamDocument.class, dto.getCurrent(), dto.getSize());
        Page<DeviceProgressParamVO> page = JacksonUtil.convertPage(originPage, DeviceProgressParamVO.class);
        showProp(page.getRecords());
        return page;
    }



    private List<ConditionDTO> buildConditions(DeviceProgressSelectDTO dto) {
        // 物料相关
        List<String> materialCodes = null;
        if(dto.getMaterialFields() != null) {
            materialCodes = materialService.materialCodesByMaterialFields(dto.getMaterialFields());
            if(CollUtil.isEmpty(materialCodes)) {
                return null;
            }
        }

        // 客户相关
        String customerCode = dto.getCustomerCode();
        String customerName = dto.getCustomerName();
        List<WorkOrderEntity> selectWorkOrderNumbers = null;
        List<Integer> lineIds = parseIntList(dto.getLineIds());
        List<Integer> teamIds = parseIntList(dto.getTeamIds());
        if(StringUtils.isNotEmpty(customerCode) || StringUtils.isNotEmpty(customerName) || CollUtil.isNotEmpty(lineIds) || CollUtil.isNotEmpty(teamIds) || StringUtils.isNotEmpty(dto.getWorkOrderNumber())) {
            // 销售订单/生产订单 -> 查工单
            List<String> saleOrderNumbers = null;
            List<String> productOrderNumbers = null;
            if(StringUtils.isNotEmpty(customerCode) || StringUtils.isNotEmpty(customerName)) {
                LambdaQueryChainWrapper<DataxSaleOrderEntity> saleOrderWrapper = saleOrderService.lambdaQuery();
                LambdaQueryChainWrapper<DataxProductOrderEntity> productOrderWrapper = productOrderService.lambdaQuery();
                if(StringUtils.isNotEmpty(customerCode)) {
                    saleOrderWrapper.like(DataxSaleOrderEntity::getCustomerCode, customerCode);
                    productOrderWrapper.like(DataxProductOrderEntity::getCustomerCode, customerCode);
                }
                if(StringUtils.isNotEmpty(customerName)) {
                    saleOrderWrapper.like(DataxSaleOrderEntity::getCustomerName, customerName);
                    productOrderWrapper.like(DataxProductOrderEntity::getCustomerName, customerName);
                }
                List<DataxSaleOrderEntity> saleOrders = saleOrderWrapper.list();
                List<DataxProductOrderEntity> productOrders = productOrderWrapper.list();
                saleOrderNumbers = saleOrders.stream().map(DataxSaleOrderEntity::getSaleOrderNumber).collect(Collectors.toList());
                productOrderNumbers = productOrders.stream().map(DataxProductOrderEntity::getProductOrderNumber).collect(Collectors.toList());
                if(CollUtil.isEmpty(saleOrderNumbers) && CollUtil.isEmpty(productOrderNumbers)) {
                    return null;
                }
            }
            LambdaQueryWrapper<WorkOrderEntity> workOrderWrapper = new LambdaQueryWrapper<>();
            workOrderService.buildWrapper(workOrderWrapper, WorkOrderWrapperDTO.builder()
                            .teamIds(dto.getTeamIds())
                            .build()
            );
            workOrderWrapper.in(CollUtil.isNotEmpty(saleOrderNumbers), WorkOrderEntity::getSaleOrderNumber, saleOrderNumbers)
                    .in(CollUtil.isNotEmpty(productOrderNumbers), WorkOrderEntity::getProductOrderNumber, productOrderNumbers)
                    .in(CollUtil.isNotEmpty(lineIds), WorkOrderEntity::getLineId, lineIds)
                    .like(StringUtils.isNotEmpty(dto.getWorkOrderNumber()), WorkOrderEntity::getWorkOrderNumber, dto.getWorkOrderNumber());
            selectWorkOrderNumbers = workOrderService.lambdaQuery().list();
            if(CollUtil.isEmpty(selectWorkOrderNumbers)) {
                return null;
            }
        }
        List<String> targetNames = null;
        // 参数名称/编码
        if(StringUtils.isNotEmpty(dto.getTargetName()) || StringUtils.isNotEmpty(dto.getTargetCname())) {
            List<TargetDictEntity> targetDictList = targetDictService.lambdaQuery()
                    .like(StringUtils.isNotEmpty(dto.getTargetName()), TargetDictEntity::getTargetName, dto.getTargetName())
                    .like(StringUtils.isNotEmpty(dto.getTargetCname()), TargetDictEntity::getTargetCnname, dto.getTargetCname())
                    .list();
            if(CollUtil.isEmpty(targetDictList)) {
                return null;
            }
            targetNames = targetDictList.stream().map(TargetDictEntity::getTargetName).distinct().collect(Collectors.toList());
        }


        List<ConditionDTO> conditions = new ArrayList<>();
        // 开始时间 >=
        if(dto.getStartTimeLower() != null) {
            conditions.add(
                    ConditionDTO.builder()
                            .field("startTime")
                            .value(dto.getStartTimeLower())
                            .operator(OperatorEnum.gte.name())
                            .build()
            );
        }
        // 开始时间 <
        if(dto.getStartTimeUpper() != null) {
            conditions.add(
                    ConditionDTO.builder()
                            .field("startTime")
                            .value(dto.getStartTimeUpper())
                            .operator(OperatorEnum.lt.name())
                            .build()
            );
        }
        // 结束时间 >=
        if(dto.getEndTimeLower() != null) {
            conditions.add(
                    ConditionDTO.builder()
                            .field("endTime")
                            .value(dto.getEndTimeLower())
                            .operator(OperatorEnum.gte.name())
                            .build()
            );
        }
        // 结束时间 <
        if(dto.getEndTimeUpper() != null) {
            conditions.add(
                    ConditionDTO.builder()
                            .field("endTime")
                            .value(dto.getEndTimeUpper())
                            .operator(OperatorEnum.lt.name())
                            .build()
            );
        }

        // 流水码
        if(StringUtils.isNotEmpty(dto.getProductFlowCode())) {
            conditions.add(
                    ConditionDTO.builder()
                            .field("productFlowCode")
                            .value(dto.getProductFlowCode())
                            .operator(OperatorEnum.alike.name())
                            .build()
            );
        }
        // 销售订单
        if(StringUtils.isNotEmpty(dto.getSaleOrderNumber())) {
            conditions.add(
                    ConditionDTO.builder()
                            .field("saleOrderNumber")
                            .value(dto.getSaleOrderNumber())
                            .operator(OperatorEnum.alike.name())
                            .build()
            );
        }
        // 生产订单
        if(StringUtils.isNotEmpty(dto.getProductOrderNumber())) {
            conditions.add(
                    ConditionDTO.builder()
                            .field("productOrderNumber")
                            .value(dto.getProductOrderNumber())
                            .operator(OperatorEnum.alike.name())
                            .build()
            );
        }
        // 生产工单列表
        if(CollUtil.isNotEmpty(selectWorkOrderNumbers)) {
            conditions.add(
                    ConditionDTO.builder()
                            .field("workOrderNumber")
                            .value(selectWorkOrderNumbers.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList()))
                            .operator(OperatorEnum.in.name())
                            .build()
            );
        }
        // 物料编码列表
        if(CollUtil.isNotEmpty(materialCodes)) {
            conditions.add(
                    ConditionDTO.builder()
                            .field("materialCode")
                            .value(materialCodes)
                            .operator(OperatorEnum.in.name())
                            .build()
            );
        }


        // 设备编码
        List<String> deviceCodes = parseList(dto.getDeviceCodes());
        if(CollUtil.isNotEmpty(deviceCodes)) {
            conditions.add(
                    ConditionDTO.builder()
                            .field("deviceCode")
                            .value(deviceCodes)
                            .operator(OperatorEnum.in.name())
                            .build()
            );
        }
        // 设备模型id
        List<Integer> deviceModelIds = parseIntList(dto.getDeviceModelIds());
        if(CollUtil.isNotEmpty(deviceModelIds)) {
            conditions.add(
                    ConditionDTO.builder()
                            .field("deviceModelId")
                            .value(deviceModelIds)
                            .operator(OperatorEnum.in.name())
                            .build()
            );
        }
        // 工序id
        List<Integer> produreIds = parseIntList(dto.getProdureIds());
        if(CollUtil.isNotEmpty(produreIds)) {
            conditions.add(
                    ConditionDTO.builder()
                            .field("produreId")
                            .value(produreIds)
                            .operator(OperatorEnum.in.name())
                            .build()
            );
        }

        // 工作中心id
        List<Integer> workCenterIds = parseIntList(dto.getWorkCenterIds());
        if(CollUtil.isNotEmpty(workCenterIds)) {
            conditions.add(
                    ConditionDTO.builder()
                            .field("workCenterId")
                            .value(workCenterIds)
                            .operator(OperatorEnum.in.name())
                            .build()
            );
        }
        if(CollUtil.isNotEmpty(targetNames)) {
            conditions.add(
                    ConditionDTO.builder()
                            .field("targetName")
                            .value(targetNames)
                            .operator(OperatorEnum.in.name())
                            .build()
            );
        }

        return conditions;
    }

    private void showProp(List<DeviceProgressParamVO> records) {
        // 物料扩展
        List<String> materialCodes = records.stream().map(DeviceProgressParamVO::getMaterialCode).distinct().collect(Collectors.toList());
        List<MaterialEntity> material = CollUtil.isEmpty(materialCodes)? Collections.emptyList() : materialService.lambdaQuery().in(MaterialEntity::getCode, materialCodes).list();
        Map<String, MaterialEntity> materialCodeMap = material.stream().collect(Collectors.toMap(MaterialEntity::getCode, Function.identity()));
        // 设备
        List<String> deviceCodes = records.stream().map(DeviceProgressParamVO::getDeviceCode).distinct().collect(Collectors.toList());
        Map<String, String> deviceCodeNameMap = deviceService.getDeviceCodeNameMap(deviceCodes);
        //
        List<Integer> deviceModelIds = records.stream().map(DeviceProgressParamVO::getDeviceModelId).distinct().collect(Collectors.toList());
        List<ModelEntity> deviceModels = CollUtil.isEmpty(deviceModelIds)? Collections.emptyList() :  modelService.listByIds(deviceModelIds);
        Map<Integer, ModelEntity> deviceModelIdMap = deviceModels.stream().collect(Collectors.toMap(ModelEntity::getId, Function.identity()));

        // 工单
        List<String> workOrderNumbers = records.stream().map(DeviceProgressParamVO::getWorkOrderNumber).distinct().collect(Collectors.toList());
        List<WorkOrderEntity> workOrders = CollUtil.isEmpty(workOrderNumbers)? Collections.emptyList() : workOrderService.lambdaQuery().in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers).list();
        workOrderService.showWorkOrdersExtraName(workOrders, ShowExtraNameDTO.builder().team(true).procedure(true).build());
        Map<String, WorkOrderEntity> workOrderNumberMap = workOrders.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, Function.identity()));

        // 工序
        List<Integer> produreIds = records.stream().map(DeviceProgressParamVO::getProdureId).distinct().collect(Collectors.toList());
        List<ProcedureEntity> procedures = CollUtil.isEmpty(produreIds)? Collections.emptyList() : procedureService.listByIds(produreIds);
        Map<Integer, ProcedureEntity> procedureIdMap = procedures.stream().collect(Collectors.toMap(ProcedureEntity::getProcedureId, Function.identity()));
        //
        List<String> saleOrderNumbers = records.stream().map(DeviceProgressParamVO::getSaleOrderNumber).distinct().collect(Collectors.toList());
        List<DataxSaleOrderEntity> saleOrders = CollUtil.isEmpty(saleOrderNumbers)? Collections.emptyList() : saleOrderService.lambdaQuery().in(DataxSaleOrderEntity::getSaleOrderNumber, saleOrderNumbers).list();
        Map<String, DataxSaleOrderEntity> saleOrderNumberMap = saleOrders.stream().collect(Collectors.toMap(DataxSaleOrderEntity::getSaleOrderNumber, Function.identity()));
        //
        List<String> productOrderNumbers = records.stream().map(DeviceProgressParamVO::getProductOrderNumber).distinct().collect(Collectors.toList());
        List<DataxProductOrderEntity> productOrders = CollUtil.isEmpty(saleOrderNumbers)? Collections.emptyList() : productOrderService.lambdaQuery().in(DataxProductOrderEntity::getProductOrderNumber, productOrderNumbers).list();
        Map<String, DataxProductOrderEntity> productOrderNumberMap = productOrders.stream().collect(Collectors.toMap(DataxProductOrderEntity::getProductOrderNumber, Function.identity()));
        // 参数名称
        List<String> targetNames = records.stream().map(DeviceProgressParamVO::getTargetName).distinct().collect(Collectors.toList());
        List<TargetDictEntity> targetDictList = CollUtil.isEmpty(targetNames)? Collections.emptyList() : targetDictService.lambdaQuery().in(TargetDictEntity::getTargetName, targetNames).list();
        Map<String, TargetDictEntity> targetNameMap = targetDictList.stream().collect(Collectors.toMap(TargetDictEntity::getTargetName, Function.identity()));

        for(DeviceProgressParamVO vo: records) {
            vo.setMaterialFields(materialCodeMap.get(vo.getMaterialCode()));
            vo.setDeviceName(deviceCodeNameMap.get(vo.getDeviceCode()));
            ModelEntity deviceModel = deviceModelIdMap.get(vo.getDeviceModelId());
            if(deviceModel != null) {
                vo.setDeviceModelName(deviceModel.getName());
            }
            WorkOrderEntity workOrder = workOrderNumberMap.get(vo.getWorkOrderNumber());
            if(workOrder != null) {
                vo.setLineId(workOrder.getLineId());
                vo.setLineName(workOrder.getLineName());
                vo.setTeamId(workOrder.getTeamsIdStr());
                vo.setTeamName(workOrder.getTeamsNameStr());

            }
            ProcedureEntity procedure = procedureIdMap.get(vo.getProdureId());
            if(procedure != null) {
                vo.setProdureName(procedure.getName());
            }
            // 客户
            DataxSaleOrderEntity saleOrder = saleOrderNumberMap.get(vo.getSaleOrderNumber());
            if(saleOrder != null) {
                vo.setCustomerCode(saleOrder.getCustomerCode());
                vo.setCustomerName(saleOrder.getCustomerName());
            }
            DataxProductOrderEntity productOrder = productOrderNumberMap.get(vo.getSaleOrderNumber());
            if(productOrder != null) {
                vo.setCustomerCode(productOrder.getCustomerCode());
                vo.setCustomerName(productOrder.getCustomerName());
            }
            // 参数名称
            TargetDictEntity targetDict = targetNameMap.get(vo.getTargetName());
            if(targetDict != null) {
                vo.setTargetCname(targetDict.getTargetCnname());
            }
        }
    }

    private List<Integer> parseIntList(String str) {
        if(StringUtils.isEmpty(str)) {
            return Collections.emptyList();
        }
        return Arrays.stream(str.split(",")).map(Integer::parseInt).collect(Collectors.toList());
    }

    private List<String> parseList(String str) {
        if(StringUtils.isEmpty(str)) {
            return Collections.emptyList();
        }

        return Arrays.asList(str.split(","));
    }

    public Page<DeviceProgressParamDetailVO> detail(DeviceProgressDetailSelectDTO dto) {
        ArrayList<ConditionDTO> conditions = new ArrayList<>();
        if(StringUtils.isNotEmpty(dto.getId())) {
            conditions.add(
                ConditionDTO.builder()
                    .field("parentId")
                    .value(dto.getId())
                    .operator(OperatorEnum.is.name())
                    .build()
            );
        }
        Page<DeviceProgressParamDetailDocument> originPage = mongodbService.page(conditions, null, DeviceProgressParamDetailDocument.class, dto.getCurrent(), dto.getSize());
        Page<DeviceProgressParamDetailVO> page = JacksonUtil.convertPage(originPage, DeviceProgressParamDetailVO.class);
        showDetailProp(page.getRecords());
        return page;
    }

    private void showDetailProp(List<DeviceProgressParamDetailVO> records) {
        if(CollUtil.isEmpty(records)) {
            return;
        }
        List<String> targetNames = records.stream().map(DeviceProgressParamDetailVO::getTargetName).distinct().collect(Collectors.toList());
        List<TargetModelEntity> targetModels = targetModelService.lambdaQuery().in(TargetModelEntity::getTargetName, targetNames).list();
        Map<String, TargetModelEntity> targetNameMap = targetModels.stream().collect(Collectors.toMap(TargetModelEntity::getTargetName, Function.identity(), (v1, v2) -> v1));
        for(DeviceProgressParamDetailVO record: records) {
            TargetModelEntity targetModel = targetNameMap.get(record.getTargetName());
            if(targetModel != null) {
                record.setTargetCname(targetModel.getTargetCnname());
            }

        }
    }
}
