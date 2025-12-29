package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.code.MaintainTypeEnum;
import com.yelink.dfs.constant.code.ProductFlowCodeStateEnum;
import com.yelink.dfs.constant.defect.DealEnum;
import com.yelink.dfs.constant.defect.WorkOrderUnqualifiedSourceEnum;
import com.yelink.dfs.constant.rule.RulePrefixEnum;
import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.common.config.dto.CommonBooleanConfigDTO;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedSumEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.ShowExtraNameDTO;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.mapper.order.RecordWorkOrderUnqualifiedSumMapper;
import com.yelink.dfs.open.v2.defect.dto.RecordWorkOrderUnqualifiedSumInsertDTO;
import com.yelink.dfs.service.code.ProductFlowCodeService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.common.config.BusinessConfigService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedSumService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.rule.NumberRuleService;
import com.yelink.dfs.service.target.record.ReportCountService;
import com.yelink.dfs.service.user.SysTeamService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.code.ProductFlowCodeTypeEnum;
import com.yelink.dfscommon.constant.dfs.config.ConfigConstant;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import com.yelink.dfscommon.dto.dfs.GenerateCodeDTO;
import com.yelink.dfscommon.entity.dfs.SysTeamEntity;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import jakarta.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-06-08 16:20
 */
@Service
public class RecordWorkOrderUnqualifiedSumServiceImpl extends ServiceImpl<RecordWorkOrderUnqualifiedSumMapper, RecordWorkOrderUnqualifiedSumEntity> implements RecordWorkOrderUnqualifiedSumService {

    @Resource
    private DictService dictService;
    @Resource
    private SysUserService userService;
    @Resource
    private RecordWorkOrderUnqualifiedService recordWorkOrderUnqualifiedService;
    @Resource
    private NumberRuleService numberRuleService;
    @Resource
    private MaterialService materialService;
    @Resource
    private ProductFlowCodeService productFlowCodeService;
    @Resource
    private WorkCenterService workCenterService;
    @Resource
    private BusinessConfigService businessConfigService;
    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private ProductionLineService productionLineService;
    @Resource
    private DeviceService deviceService;
    @Resource
    private SysTeamService teamService;
    @Resource
    private FacilitiesService facilitiesService;
    @Resource
    private CraftProcedureService craftProcedureService;
    @Resource
    private ReportCountService reportCountService;

    @Override
    public void setAdditionInfo(List<RecordWorkOrderUnqualifiedSumEntity> records, List<String> queryAddition) {
        if (CollectionUtils.isEmpty(records)) {
            return;
        }
        // 用户
        List<String> userList = records.stream().map(RecordWorkOrderUnqualifiedSumEntity::getCreateBy)
                .filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
        Map<String, String> userNameMap = userService.getUserNameNickMap(userList);
        // 工作中心
        List<Integer> workCenterIds = records.stream().map(RecordWorkOrderUnqualifiedSumEntity::getWorkCenterId).distinct().toList();
        Map<Integer, WorkCenterEntity> workCenterMap = workCenterService.listByIds(workCenterIds).stream().collect(Collectors.toMap(WorkCenterEntity::getId, o -> o));
        // 工位
        Map<String, String> facMap = new HashMap<>();
        List<String> fcodes = records.stream().map(RecordWorkOrderUnqualifiedSumEntity::getFcode).filter(StringUtils::isNotBlank).distinct().toList();
        if (CollectionUtils.isNotEmpty(fcodes)) {
            facMap = facilitiesService.lambdaQuery().in(FacilitiesEntity::getFcode, fcodes).list()
                    .stream().collect(Collectors.toMap(FacilitiesEntity::getFcode, FacilitiesEntity::getFname));
        }
        // 工艺工序
        Map<Integer, String> craftProcedureMap = new HashMap<>();
        List<Integer> craftProcedureIds = records.stream().map(RecordWorkOrderUnqualifiedSumEntity::getCraftProcedureId).filter(Objects::nonNull).distinct().toList();
        if (CollectionUtils.isNotEmpty(craftProcedureIds)) {
            craftProcedureMap = craftProcedureService.lambdaQuery().in(CraftProcedureEntity::getId, craftProcedureIds).list()
                    .stream().collect(Collectors.toMap(CraftProcedureEntity::getId, CraftProcedureEntity::getProcedureName));
        }
        // 工单
        Map<String, WorkOrderEntity> workOrderMap = new HashMap<>();
        if (queryAddition.contains("workOrderEntity")) {
            WorkOrderService workOrderService = SpringUtil.getBean(WorkOrderService.class);
            Set<String> workOrderNumbers = records.stream().map(RecordWorkOrderUnqualifiedSumEntity::getWorkOrderNumber).collect(Collectors.toSet());
            List<WorkOrderEntity> workOrderEntities = workOrderService.simpleList(workOrderNumbers);
            workOrderService.showWorkOrdersExtraName(workOrderEntities, ShowExtraNameDTO.builder().relevanceResource(true).build());
            workOrderMap = workOrderEntities.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, o -> o));
        }
        // 物料
        Map<String, MaterialEntity> materialMap = new HashMap<>();
        if (queryAddition.contains("materialFields")) {
            Set<String> materialCodes = records.stream().map(RecordWorkOrderUnqualifiedSumEntity::getMaterialCode).collect(Collectors.toSet());
            materialMap = materialService.lambdaQuery().in(MaterialEntity::getCode, materialCodes).list()
                    .stream().collect(Collectors.toMap(MaterialEntity::getCode, o -> o));
        }
        Map<String, List<RecordWorkOrderUnqualifiedEntity>> itemMap = new HashMap<>();
        if (queryAddition.contains("unqualifiedItems")) {
            List<String> serialNumbers = records.stream().map(RecordWorkOrderUnqualifiedSumEntity::getSerialNumber).toList();
            itemMap = recordWorkOrderUnqualifiedService.getSimpleList(serialNumbers)
                    .stream().collect(Collectors.groupingBy(RecordWorkOrderUnqualifiedEntity::getSerialNumber));
        }
        for (RecordWorkOrderUnqualifiedSumEntity entity : records) {
            entity.setStateName(MaintainTypeEnum.getNameByCode(entity.getState()));
            entity.setCreateByName(userNameMap.get(entity.getCreateBy()));
            entity.setWorkCenterTypeName(WorkCenterTypeEnum.getNameByCode(entity.getWorkCenterType()));
            entity.setWorkCenterName(workCenterMap.get(entity.getWorkCenterId()) != null ? workCenterMap.get(entity.getWorkCenterId()).getName() : "");
            // 工位
            entity.setFname(facMap.get(entity.getFcode()));
            // 工序
            entity.setCraftProcedureName(craftProcedureMap.get(entity.getCraftProcedureId()));
            entity.setUnqualifiedItems(itemMap.get(entity.getSerialNumber()));
            WorkOrderEntity workOrderEntity = workOrderMap.get(entity.getWorkOrderNumber());
            if (workOrderEntity != null) {
                entity.setWorkOrderEntity(workOrderEntity);
            }
            entity.setMaterialFields(materialMap.get(entity.getMaterialCode()));
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(RecordWorkOrderUnqualifiedSumInsertDTO dto) {
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(dto.getWorkOrderNumber());
        if (workOrderEntity == null) {
            throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_BATCH_NOT_FOUND);
        }
        RecordWorkOrderUnqualifiedSumEntity entity = JacksonUtil.convertObject(dto, RecordWorkOrderUnqualifiedSumEntity.class);
        entity.setWorkOrderName(workOrderEntity.getWorkOrderName());
        entity.setMaterialCode(workOrderEntity.getMaterialCode());
        entity.setWorkCenterId(workOrderEntity.getWorkCenterId());
        String workCenterType = workOrderEntity.getWorkCenterType();
        entity.setWorkCenterType(workCenterType);
        String productionBasicUnitCode = dto.getProductionBasicUnitCode();
        // 查询生产基本单元
        if (WorkCenterTypeEnum.LINE.getCode().equals(workCenterType)) {
            ProductionLineEntity productionLineEntity = productionLineService.getEntityByLineCode(productionBasicUnitCode);
            if (productionLineEntity == null) {
                throw new ResponseException(RespCodeEnum.DFS_PRODUCTION_LINE_NOT_FOUND);
            }
            entity.setProductionBasicUnitId(productionLineEntity.getProductionLineId());
            entity.setProductionBasicUnitName(productionLineEntity.getName());
        } else if (WorkCenterTypeEnum.DEVICE.getCode().equals(workCenterType)) {
            DeviceEntity deviceEntity = deviceService.lambdaQuery().eq(DeviceEntity::getDeviceCode, productionBasicUnitCode).one();
            if (deviceEntity == null) {
                throw new ResponseException(RespCodeEnum.DFS_DEVICE_NOT_FOUND);
            }
            entity.setProductionBasicUnitId(deviceEntity.getDeviceId());
            entity.setProductionBasicUnitName(deviceEntity.getDeviceName());
        } else {
            SysTeamEntity teamEntity = teamService.getTeamByCode(productionBasicUnitCode);
            if (teamEntity == null) {
                throw new ResponseException(RespCodeEnum.DFS_TEAM_NOT_FOUND);
            }
            entity.setProductionBasicUnitId(teamEntity.getId());
            entity.setProductionBasicUnitName(teamEntity.getTeamName());
        }
        Date recordDate = dictService.getRecordDate(entity.getCreateDate());
        entity.setRecordDate(recordDate);
        Double unqualified = dto.getUnqualified();

        List<RecordWorkOrderUnqualifiedSumEntity> list = new ArrayList<>();
        long millis = System.currentTimeMillis();
        // 查询不良上报配置
        FullPathCodeDTO fullPathCodeDTO = FullPathCodeDTO.builder().fullPathCode(ConfigConstant.UNQUALIFIED_REPORT_CONFIG).build();
        CommonBooleanConfigDTO config = businessConfigService.getValueDto(fullPathCodeDTO, CommonBooleanConfigDTO.class);
        // 单品管理不良
        if (Boolean.TRUE.equals(config.getEnable())) {
            // 将不良项个数设为1
            if (CollectionUtils.isNotEmpty(entity.getUnqualifiedItems())) {
                entity.getUnqualifiedItems().forEach(o -> o.setDefectCount(1D));
            }
            for (int i = 0; i < unqualified; i++) {
                RecordWorkOrderUnqualifiedSumEntity temp = JacksonUtil.convertObject(entity, RecordWorkOrderUnqualifiedSumEntity.class);
                String serialNumber = "D" + millis + i;
                temp.setSerialNumber(serialNumber);
                String sequenceId = this.generateDefectCode(workOrderEntity);
                temp.setSequenceId(StringUtils.isBlank(sequenceId) ? serialNumber : sequenceId);
                temp.setUnqualified(1D);
                list.add(temp);
            }
        } else {
            String serialNumber = "D" + millis + 0;
            entity.setSerialNumber(serialNumber);
            if (StringUtils.isBlank(entity.getSequenceId())) {
                String sequenceId = this.generateDefectCode(workOrderEntity);
                entity.setSequenceId(StringUtils.isBlank(sequenceId) ? serialNumber : sequenceId);
            }
            list.add(entity);
        }
        this.saveBatch(list);
        // 保存不良项
        recordWorkOrderUnqualifiedService.add(list);
        // 保存不良追溯码
        this.synProductFlowCode(list, workOrderEntity);
        // 更新工单
        this.updateWorkOrderUnqualified(workOrderEntity);
    }

    /**
     * 生成不良追溯码
     */
    @Override
    public String generateDefectCode(WorkOrderEntity workOrderEntity) {
        Map<String, String> numberMap = new HashMap<>(8);
        numberMap.put(RulePrefixEnum.WORK_ORDER_TYPE.getCode(), workOrderEntity.getWorkOrderNumber());
        numberMap.put(RulePrefixEnum.MATERIAL_CODE_TYPE.getCode(), workOrderEntity.getMaterialCode());
        Map<String, String> relatedMap = new HashMap<>(8);
        GenerateCodeDTO build = GenerateCodeDTO.builder()
                .type("13")
                .numberMap(numberMap)
                .relatedMap(relatedMap)
                .build();
        return numberRuleService.generateCodeByType(build);
    }

    /**
     * 保存不良追溯码
     *
     * @param list
     * @param workOrderEntity
     */
    private void synProductFlowCode(List<RecordWorkOrderUnqualifiedSumEntity> list, WorkOrderEntity workOrderEntity) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        List<ProductFlowCodeEntity> productFlowCodeList = new ArrayList<>();
        for (RecordWorkOrderUnqualifiedSumEntity record : list) {
            ProductFlowCodeEntity build = ProductFlowCodeEntity.builder()
                    .productFlowCode(record.getSequenceId())
                    .relationNumber(workOrderEntity.getWorkOrderNumber())
                    .materialCode(workOrderEntity.getMaterialCode())
                    .skuId(workOrderEntity.getSkuId())
                    .state(ProductFlowCodeStateEnum.NO_PRINT.getCode())
                    .type(ProductFlowCodeTypeEnum.DEFECT_CODE.getCode())
                    .relationType(ProductFlowCodeTypeEnum.DEFECT_CODE.getRelationType())
                    .createBy(record.getCreateBy())
                    .createTime(record.getCreateDate())
                    .customerCode(workOrderEntity.getCustomerCode())
                    .customerName(workOrderEntity.getCustomerName())
                    .customerMaterialCode(workOrderEntity.getCustomerMaterialCode())
                    .customerMaterialName(workOrderEntity.getCustomerMaterialName())
                    .customerSpecification(workOrderEntity.getCustomerSpecification())
                    .build();
            productFlowCodeList.add(build);
        }
        productFlowCodeService.synProductFlowCode(productFlowCodeList, null);
    }

    /**
     * 更新工单
     *
     * @param workOrderEntity
     */
    private void updateWorkOrderUnqualified(WorkOrderEntity workOrderEntity) {
        Double unqualified = this.baseMapper.selectUnqualifiedCount(workOrderEntity.getWorkOrderNumber());
        WorkOrderEntity build = WorkOrderEntity.builder().workOrderId(workOrderEntity.getWorkOrderId())
                .unqualified(unqualified).build();
        workOrderService.updateByIdAndDefectConfig(build, WorkOrderUnqualifiedSourceEnum.LINE_REPORT);
        // 更新订单的进度
        reportCountService.updateOrderProgress(workOrderEntity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteRecord(Integer id) {
        RecordWorkOrderUnqualifiedSumEntity entity = this.getById(id);
        if (entity == null) {
            throw new ResponseException(RespCodeEnum.DFS_DEFECT_RECORD_NOT_FOUND);
        }
        if (DealEnum.DEAL.getCode().equals(entity.getState())) {
            throw new ResponseException(RespCodeEnum.DFS_DEFECT_RECORD_STATE_INVALID);
        }
        this.removeById(id);
        recordWorkOrderUnqualifiedService.deleteRecord(entity.getSerialNumber());
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(entity.getWorkOrderNumber());
        // 更新工单
        this.updateWorkOrderUnqualified(workOrderEntity);
    }
}
