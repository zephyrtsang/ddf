package com.yelink.fakedata.service;

import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.OperationType;
import com.yelink.dfs.constant.code.ProductFlowCodeStateEnum;
import com.yelink.dfs.constant.order.PriorityTypeEnum;
import com.yelink.dfs.constant.product.MaterialStateEnum;
import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordEntity;
import com.yelink.dfs.entity.defect.dto.TypeEnumDTO;
import com.yelink.dfs.entity.maintain.MaintainDefineEntity;
import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
import com.yelink.dfs.entity.maintain.dto.MaintainSchemePadDTO;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.entity.product.CraftEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.service.approve.config.ApproveConfigService;
import com.yelink.dfs.service.code.CodeLogService;
import com.yelink.dfs.service.code.ProductFlowCodeRecordService;
import com.yelink.dfs.service.code.ProductFlowCodeService;
import com.yelink.dfs.service.common.config.OrderTypeConfigService;
import com.yelink.dfs.service.maintain.MaintainRecordService;
import com.yelink.dfs.service.maintain.MaintainSchemeService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.order.RecordWorkOrderDayCountService;
import com.yelink.dfs.service.order.WorkOrderProcedureRelationService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.BomService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.product.CraftService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfscommon.constant.CategoryTypeEnum;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.dfscommon.constant.approve.config.ApproveModuleEnum;
import com.yelink.dfscommon.constant.dfs.code.ProductFlowCodeTypeEnum;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.dto.common.config.OrderTypeInfoVO;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-03 10:59
 */
@Slf4j
@Service
@AllArgsConstructor
public class CreateDataServiceImpl implements CreateDataService {

    private static final String AUTO_CREATE_WORK_ORDERS = "AUTO_CREATE_WORK_ORDERS";
    private ModelService modelService;
    private MaterialService materialService;
    private OrderTypeConfigService orderTypeConfigService;
    private WorkOrderService workOrderService;
    private ApproveConfigService approveConfigService;
    private WorkOrderProcedureRelationService workOrderProcedureRelationService;
    private RedisTemplate redisTemplate;
    private ProductFlowCodeService productFlowCodeService;
    private ProductFlowCodeRecordService productFlowCodeRecordService;
    private CraftService craftService;
    private BomService bomService;
    private CraftProcedureService craftProcedureService;
    private ProductionLineService productionLineService;
    private FacilitiesService facilitiesService;
    private MaintainSchemeService maintainSchemeService;
    private MaintainRecordService maintainRecordService;
    private RecordWorkOrderDayCountService recordWorkOrderDayCountService;
    private CodeLogService codeLogService;


    @Override
    public void createWorkOrderData() {
        //工单号
        int suffix = 0;
        List<WorkOrderEntity> list = workOrderService.lambdaQuery()
                .select(WorkOrderEntity::getWorkOrderId)
                .ge(WorkOrderEntity::getCreateDate, DateUtil.getDayBegin(new Date()))
                .list();
        if (!CollectionUtils.isEmpty(list)) {
            suffix = list.size();
        }
        SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATE_FORMAT_SHORT);
        String workOrderNumber = "ACWO" + format.format(new Date()) + String.format("%02d", suffix);
        //产线模型
        List<ModelEntity> lineModels = modelService.lambdaQuery().eq(ModelEntity::getType, ModelEnum.LINE).list();
        //打乱顺序
        Collections.shuffle(lineModels);
        ModelEntity lineModel = lineModels.get(0);
        ProductionLineEntity lineEntity = productionLineService.lambdaQuery()
                .eq(ProductionLineEntity::getModelId, lineModel.getId()).last("limit 1").one();

        //物料
        //有BOm的物料
        List<BomEntity> bomEntities = bomService.list();
        List<String> materialCodes = bomEntities.stream().map(BomEntity::getCode).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(materialCodes)) {
            return;
        }
        Long count = materialService.lambdaQuery()
                .in(MaterialEntity::getCode, materialCodes)
                .eq(MaterialEntity::getState, MaterialStateEnum.RELEASE.getCode())
                .count();
        int index = (int) (Math.random() * count);
        MaterialEntity materialEntity = materialService.lambdaQuery()
                .in(MaterialEntity::getCode, materialCodes)
                .eq(MaterialEntity::getState, MaterialStateEnum.RELEASE.getCode())
                .last("limit " + index + ",1").one();
        // 如果单据类型未赋值，则需根据单据类型配置动态获取默认值
        OrderTypeInfoVO defaultOrderTypeVO = orderTypeConfigService.getDefaultOrderTypeCodeByCategoryCode(CategoryTypeEnum.WORK_ORDER.getTypeCode());
        Date now = new Date();
        WorkOrderEntity workOrderEntity = WorkOrderEntity.builder()
                .workOrderNumber(workOrderNumber)
                .materialCode(materialEntity.getCode())
                .lineId(lineEntity.getProductionLineId())
                .lineCode(lineEntity.getProductionLineCode())
                .lineName(lineEntity.getName())
                .orderType(defaultOrderTypeVO.getOrderType())
                .businessType(defaultOrderTypeVO.getBusinessTypeCode())
                .priority(PriorityTypeEnum.NORMAL.getName())
                .planQuantity(100.0)
                .startDate(now)
                .endDate(DateUtil.addDate(now, 7))
                .createBy("admin")
                .updateBy("admin")
                .createDate(now)
                .updateDate(now)
                .build();
        // 如果需要审批
        if (approveConfigService.getConfigByCode(ApproveModuleEnum.WORK_ORDER.getCode())) {
            workOrderEntity.setApprover("admin");
        }
        workOrderService.add(workOrderEntity);
        //保存工单
        String workOrders = (String) redisTemplate.opsForValue().get(AUTO_CREATE_WORK_ORDERS);
        if (StringUtils.isBlank(workOrders)) {
            redisTemplate.opsForValue().set(AUTO_CREATE_WORK_ORDERS, workOrderNumber, 24, TimeUnit.HOURS);
        } else {
            redisTemplate.opsForValue().set(AUTO_CREATE_WORK_ORDERS, workOrders + Constant.SEP + workOrderNumber, 24, TimeUnit.HOURS);
        }
    }

    /**
     * 订单生效
     */
    @Override
    public void effectedWorkOrderData() {
        String workOrders = (String) redisTemplate.opsForValue().get(AUTO_CREATE_WORK_ORDERS);
        if (StringUtils.isBlank(workOrders)) {
            return;
        }
        List<WorkOrderEntity> workOrderEntities = workOrderService.lambdaQuery()
                .in(WorkOrderEntity::getWorkOrderNumber, Arrays.asList(workOrders.split(Constant.SEP)))
                .list();
        for (WorkOrderEntity workOrderEntity : workOrderEntities) {
            Integer state = workOrderEntity.getState();
            if (state.equals(WorkOrderStateEnum.CREATED.getCode())) {
                //如果工单需要审批
                if (approveConfigService.getConfigByCode(ApproveModuleEnum.WORK_ORDER.getCode())) {
                    workOrderEntity.setApprovalStatus(ApprovalStatusEnum.APPROVED.getCode());
                    workOrderEntity.setActualApprover("admin");
                    workOrderEntity.setApprovalTime(new Date());
                }
                // 获取工序工艺
                workOrderEntity.setCraftProcedureEntities(workOrderProcedureRelationService.getCraftProcedureListByWorkOrderNumber(workOrderEntity.getWorkOrderNumber()));
                workOrderEntity.setState(WorkOrderStateEnum.RELEASED.getCode());
                workOrderService.updateByWorkId(workOrderEntity, "admin");
            }
        }
    }

    @Override
    public void investmentWorkOrderData() {
        String workOrders = (String) redisTemplate.opsForValue().get(AUTO_CREATE_WORK_ORDERS);
        if (StringUtils.isBlank(workOrders)) {
            return;
        }
        List<WorkOrderEntity> workOrderEntities = workOrderService.lambdaQuery()
                .in(WorkOrderEntity::getWorkOrderNumber, Arrays.asList(workOrders.split(Constant.SEP)))
                .list();
        for (WorkOrderEntity workOrderEntity : workOrderEntities) {
            Integer state = workOrderEntity.getState();
            if (state.equals(WorkOrderStateEnum.RELEASED.getCode())) {
                workOrderEntity.setActualStartDate(new Date());
                workOrderEntity.setState(WorkOrderStateEnum.INVESTMENT.getCode());
                workOrderService.updateByWorkId(workOrderEntity, "admin");
            }
        }
    }

    /**
     * 工序记录
     */
    @Override
    public void createProcedureData(Integer flowCodeCount) {
        String workOrders = (String) redisTemplate.opsForValue().get(AUTO_CREATE_WORK_ORDERS);
        if (StringUtils.isBlank(workOrders)) {
            return;
        }
        List<WorkOrderEntity> workOrderEntities = workOrderService.lambdaQuery()
                .in(WorkOrderEntity::getWorkOrderNumber, Arrays.asList(workOrders.split(Constant.SEP)))
                .list();
        for (WorkOrderEntity workOrderEntity : workOrderEntities) {
            String workOrderNumber = workOrderEntity.getWorkOrderNumber();
            String materialCode = workOrderEntity.getMaterialCode();
            Integer skuId = workOrderEntity.getSkuId();
            MaterialEntity materialEntity = materialService.lambdaQuery().eq(MaterialEntity::getCode, materialCode).last("limit 1").one();
            String materialName = materialEntity == null ? null : materialEntity.getName();
            SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATE_FORMAT_SHORT);
            //找出工艺
            CraftEntity craftEntity = craftService.lambdaQuery()
                    .eq(CraftEntity::getMaterialCode, materialCode)
                    .orderByDesc(CraftEntity::getUpdateTime)
                    .orderByDesc(CraftEntity::getCraftId)
                    .last("limit 1").one();
            if (craftEntity == null) {
                continue;
            }
            Integer craftId = craftEntity.getCraftId();
            //工艺工序
            List<CraftProcedureEntity> craftProcedureEntities = craftProcedureService.lambdaQuery()
                    .eq(CraftProcedureEntity::getCraftId, craftId).list();
            List<MaintainRecordEntity> maintainRecordEntities = new ArrayList<>();

            List<ProductFlowCodeEntity> list = productFlowCodeService.lambdaQuery()
                    .select(ProductFlowCodeEntity::getId)
                    .eq(ProductFlowCodeEntity::getRelationNumber, workOrderNumber)
                    .list();
            int size = list.size();
            int totalIndex = flowCodeCount + size;
            for (int i = size; i < totalIndex; i++) {
                //新增流水码
                String productFlowCode = "ACFC" + format.format(new Date())
                        + workOrderNumber.substring(workOrderNumber.length() - 2) + String.format("%03d", i);
                ProductFlowCodeEntity build = ProductFlowCodeEntity.builder()
                        .productFlowCode(productFlowCode)
                        .relationNumber(workOrderNumber)
                        .materialCode(materialCode)
                        .materialName(materialName)
                        .skuId(skuId)
                        .type(ProductFlowCodeTypeEnum.PRODUCT_FLOW_CODE.getCode())
                        .state(ProductFlowCodeStateEnum.NO_PRINT.getCode())
                        .createBy("admin")
                        .createTime(new Date())
                        .build();
                productFlowCodeService.save(build);
                // 添加日志
                codeLogService.addCodeLog(Stream.of(build).collect(Collectors.toList()), OperationType.ADD);
                //工序扫流水码
                for (CraftProcedureEntity craftProcedureEntity : craftProcedureEntities) {
                    //找工位
                    String facType = craftProcedureEntity.getFacType();
                    if (StringUtils.isBlank(facType)) {
                        continue;
                    }
                    ModelEntity modelEntity = modelService.lambdaQuery().eq(ModelEntity::getName, facType).last("limit 1").one();
                    if (modelEntity == null) {
                        continue;
                    }
                    Integer modelId = modelEntity.getId();
                    FacilitiesEntity facilitiesEntity = facilitiesService.lambdaQuery().eq(FacilitiesEntity::getModelId, modelId).last("limit 1").one();
                    ProductFlowCodeRecordEntity codeRecordEntity = ProductFlowCodeRecordEntity.builder()
                            .productFlowCode(productFlowCode)
                            .materialCode(materialCode)
                            .materialName(materialName)
                            .relationNumber(workOrderNumber)
                            .lineId(facilitiesEntity.getProductionLineId())
                            .FacId(facilitiesEntity.getFid())
                            .produreId(craftProcedureEntity.getId())
                            .reportTime(new Date())
                            .reportBy("admin")
                            .type(ProductFlowCodeTypeEnum.PRODUCT_FLOW_CODE.getCode())
                            .startTime(new Date())
                            .endTime(new Date())
                            .build();
                    //工单投入数
                    if (facilitiesEntity.getIsInput()) {
                        Double inputCount = workOrderEntity.getInputTotal();
                        workOrderEntity.setInputTotal(inputCount == null ? 1 : inputCount + 1);
                    }
                    //工单完成数
                    Integer isCheck = facilitiesEntity.getIsCheck();
                    if (isCheck != null && isCheck > 0) {
                        Double finishCount = workOrderEntity.getFinishCount();
                        workOrderEntity.setFinishCount(finishCount == null ? 1 : finishCount + 1);
                    }
                    //维修工位->维修记录
                    if (facilitiesEntity.getIsMaintain() != null && facilitiesEntity.getIsMaintain()) {
                        MaintainSchemePadDTO maintainSchemeDTO = maintainSchemeService.getSchemeByFid(facilitiesEntity.getFid(), null);
                        Map<String, List<MaintainDefineEntity>> map = maintainSchemeDTO.getMap();
                        List<List<MaintainDefineEntity>> defines = new ArrayList<>(map.values());
                        MaintainDefineEntity maintainDefineEntity = defines.get(0).get(0);
                        List<TypeEnumDTO> faultTypes = maintainSchemeDTO.getFaultTypes();
                        MaintainRecordEntity maintainRecordEntity = MaintainRecordEntity.builder()
                                .serialNumber("M" + System.currentTimeMillis())
                                .barCode(productFlowCode)
                                .workOrder(workOrderNumber)
                                .schemeId(maintainDefineEntity.getSchemeId())
                                .maintainId(maintainDefineEntity.getMaintainId())
                                .maintainName(maintainDefineEntity.getMaintainName())
                                .maintainType(maintainDefineEntity.getMaintainType())
                                .faultType(faultTypes.get(0).getCode())
                                .fid(facilitiesEntity.getFid())
                                .fname(facilitiesEntity.getFname())
                                .remark("自动创建数据")
                                .createBy("admin")
                                .createTime(new Date())
                                .build();
                        maintainRecordEntities.add(maintainRecordEntity);
                    }
                    productFlowCodeRecordService.save(codeRecordEntity);
                }
            }
            maintainRecordService.saveBatch(maintainRecordEntities);
            workOrderEntity.setState(WorkOrderStateEnum.FINISHED.getCode());
            workOrderEntity.setActualEndDate(new Date());
            workOrderService.updateById(workOrderEntity);
            recordWorkOrderDayCountService.updateWorkOrderDayCountOnly(workOrderEntity);
            redisTemplate.delete(AUTO_CREATE_WORK_ORDERS);
        }
    }

    /**
     * 维修数据
     */
    @Override
    public void createMaintainData() {
        String workOrders = (String) redisTemplate.opsForValue().get(AUTO_CREATE_WORK_ORDERS);
        if (StringUtils.isBlank(workOrders)) {
            return;
        }
        List<WorkOrderEntity> workOrderEntities = workOrderService.lambdaQuery()
                .in(WorkOrderEntity::getWorkOrderNumber, Arrays.asList(workOrders.split(Constant.SEP)))
                .list();
        for (WorkOrderEntity workOrderEntity : workOrderEntities) {

        }


    }


}
