package com.yelink.dfs.service.impl.order;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitRelationEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfscommon.dto.dfs.WorkOrderBasicUnitInsertDTO;
import com.yelink.dfs.entity.order.dto.WorkOrderBasicUnitQueryDTO;
import com.yelink.dfs.mapper.order.WorkOrderBasicUnitRelationMapper;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitRelationService;
import com.yelink.dfs.service.user.SysTeamService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.dto.dfs.WorkOrderBasicUnitRelationInsertDTO;
import com.yelink.dfscommon.entity.dfs.SysTeamEntity;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author idea
 */
@Service
public class WorkOrderBasicUnitRelationServiceImpl extends ServiceImpl<WorkOrderBasicUnitRelationMapper, WorkOrderBasicUnitRelationEntity> implements WorkOrderBasicUnitRelationService {

    @Resource
    @Lazy
    private DeviceService deviceService;
    @Resource
    @Lazy
    private ProductionLineService lineService;
    @Resource
    @Lazy
    private SysTeamService teamService;
    @Resource
    @Lazy
    private WorkCenterService workCenterService;
    @Resource
    @Lazy
    private WorkOrderService workOrderService;


    @Override
    public List<WorkOrderBasicUnitRelationEntity> getByWorkOrderNumber(String workOrderNumber) {
        return lambdaQuery().eq(WorkOrderBasicUnitRelationEntity::getWorkOrderNumber, workOrderNumber).list();
    }

    @Override
    public List<Integer> getDeviceIds(String workOrderNumber, Boolean isProducing) {
        return getDeviceRelations(workOrderNumber, isProducing).stream().map(WorkOrderBasicUnitRelationEntity::getProductionBasicUnitId).collect(Collectors.toList());
    }

    @Override
    public List<Integer> getTeamIds(String workOrderNumber, Boolean isProducing) {
        return getTeamRelations(workOrderNumber, isProducing).stream().map(WorkOrderBasicUnitRelationEntity::getProductionBasicUnitId).collect(Collectors.toList());
    }

    @Override
    public List<WorkOrderBasicUnitRelationEntity> getDeviceRelations(String workOrderNumber, Boolean isProducing) {
        return lambdaQuery()
                .eq(WorkOrderBasicUnitRelationEntity::getWorkCenterType, WorkCenterTypeEnum.DEVICE.getCode())
                .eq(isProducing != null, WorkOrderBasicUnitRelationEntity::getIsProducing, isProducing)
                .eq(WorkOrderBasicUnitRelationEntity::getWorkOrderNumber, workOrderNumber)
                .list();
    }

    @Override
    public List<WorkOrderBasicUnitRelationEntity> getTeamRelations(String workOrderNumber, Boolean isProducing) {
        return lambdaQuery()
                .eq(WorkOrderBasicUnitRelationEntity::getWorkCenterType, WorkCenterTypeEnum.TEAM.getCode())
                .eq(isProducing != null, WorkOrderBasicUnitRelationEntity::getIsProducing, isProducing)
                .eq(WorkOrderBasicUnitRelationEntity::getWorkOrderNumber, workOrderNumber)
                .list();
    }

    @Override
    public List<WorkOrderBasicUnitRelationEntity> getLineRelations(String workOrderNumber, Boolean isProducing) {
        return lambdaQuery()
                .eq(WorkOrderBasicUnitRelationEntity::getWorkCenterType, WorkCenterTypeEnum.LINE.getCode())
                .eq(isProducing != null, WorkOrderBasicUnitRelationEntity::getIsProducing, isProducing)
                .eq(WorkOrderBasicUnitRelationEntity::getWorkOrderNumber, workOrderNumber)
                .list();
    }

    @Override
    public Map<String, List<WorkOrderBasicUnitRelationEntity>> groupDeviceRelations(List<String> workOrderNumbers) {
        if (CollUtil.isEmpty(workOrderNumbers)) {
            return Collections.emptyMap();
        }
        List<WorkOrderBasicUnitRelationEntity> results = lambdaQuery()
                .eq(WorkOrderBasicUnitRelationEntity::getWorkCenterType, WorkCenterTypeEnum.DEVICE.getCode())
                .in(WorkOrderBasicUnitRelationEntity::getWorkOrderNumber, workOrderNumbers)
                .list();
        return results.stream().collect(Collectors.groupingBy(WorkOrderBasicUnitRelationEntity::getWorkOrderNumber));
    }

    @Override
    public Map<String, List<WorkOrderBasicUnitRelationEntity>> groupTeamRelations(List<String> workOrderNumbers) {
        if (CollUtil.isEmpty(workOrderNumbers)) {
            return Collections.emptyMap();
        }
        List<WorkOrderBasicUnitRelationEntity> results = lambdaQuery()
                .eq(WorkOrderBasicUnitRelationEntity::getWorkCenterType, WorkCenterTypeEnum.TEAM.getCode())
                .in(WorkOrderBasicUnitRelationEntity::getWorkOrderNumber, workOrderNumbers)
                .list();
        return results.stream().collect(Collectors.groupingBy(WorkOrderBasicUnitRelationEntity::getWorkOrderNumber));
    }

    @Override
    public Map<String, List<WorkOrderBasicUnitRelationEntity>> groupLineRelations(List<String> workOrderNumbers) {
        if (CollUtil.isEmpty(workOrderNumbers)) {
            return Collections.emptyMap();
        }
        List<WorkOrderBasicUnitRelationEntity> results = lambdaQuery()
                .eq(WorkOrderBasicUnitRelationEntity::getWorkCenterType, WorkCenterTypeEnum.LINE.getCode())
                .in(WorkOrderBasicUnitRelationEntity::getWorkOrderNumber, workOrderNumbers)
                .list();
        return results.stream().collect(Collectors.groupingBy(WorkOrderBasicUnitRelationEntity::getWorkOrderNumber));
    }

    @Override
    public Map<String, List<WorkOrderBasicUnitRelationEntity>> groupByWorkOrderNumbers(List<String> workOrderNumbers) {
        if (CollUtil.isEmpty(workOrderNumbers)) {
            return Collections.emptyMap();
        }
        List<WorkOrderBasicUnitRelationEntity> results = lambdaQuery()
                .in(WorkOrderBasicUnitRelationEntity::getWorkOrderNumber, workOrderNumbers)
                .list();
        return results.stream().collect(Collectors.groupingBy(WorkOrderBasicUnitRelationEntity::getWorkOrderNumber));
    }

    @Override
    public List<String> getIsolation(WorkOrderEntity workOrder) {
        if (workOrder == null) {
            return Collections.emptyList();
        }
        List<WorkOrderBasicUnitRelationEntity> relations = getByWorkOrderNumber(workOrder.getWorkOrderNumber());
        if (CollUtil.isEmpty(relations)) {
            return Collections.emptyList();
        }
        // 这里一定有工单
        return relations.stream().map(WorkOrderBasicUnitRelationEntity::getIsolationId).distinct().collect(Collectors.toList());
    }

    @Override
    public List<WorkOrderBasicUnitRelationEntity> queryWorkOrderBasicUnit(WorkOrderBasicUnitQueryDTO dto) {
        if (dto == null) {
            throw new ResponseException("参数不能为空");
        }
        LambdaQueryChainWrapper<WorkOrderBasicUnitRelationEntity> wrapper = this.lambdaQuery();
        WorkOrderBasicUnitQueryDTO.UnitInfo teamUnit = dto.getTeamUnit();
        if (teamUnit != null) {
            if (CollUtil.isEmpty(teamUnit.getIds())) {
                return Collections.emptyList();
            }
            wrapper.or(wr -> wr
                    .in(CollUtil.isNotEmpty(teamUnit.getIds()), WorkOrderBasicUnitRelationEntity::getProductionBasicUnitId, teamUnit.getIds())
                    .eq(WorkOrderBasicUnitRelationEntity::getWorkCenterType, WorkCenterTypeEnum.TEAM.getCode())
                    .eq(teamUnit.getIsInput() != null, WorkOrderBasicUnitRelationEntity::getIsProducing, teamUnit.getIsInput())
            );
        }
        WorkOrderBasicUnitQueryDTO.UnitInfo lineUnit = dto.getLineUnit();
        if (lineUnit != null) {
            if (CollUtil.isEmpty(lineUnit.getIds())) {
                return Collections.emptyList();
            }
            wrapper.or(wr -> wr
                    .in(CollUtil.isNotEmpty(lineUnit.getIds()), WorkOrderBasicUnitRelationEntity::getProductionBasicUnitId, lineUnit.getIds())
                    .eq(WorkOrderBasicUnitRelationEntity::getWorkCenterType, WorkCenterTypeEnum.LINE.getCode())
                    .eq(lineUnit.getIsInput() != null, WorkOrderBasicUnitRelationEntity::getIsProducing, lineUnit.getIsInput())
            );
        }
        WorkOrderBasicUnitQueryDTO.UnitInfo deviceUnit = dto.getDeviceUnit();
        if (deviceUnit != null) {
            if (CollUtil.isEmpty(deviceUnit.getIds())) {
                return Collections.emptyList();
            }
            wrapper.or(wr -> wr
                    .in(CollUtil.isNotEmpty(deviceUnit.getIds()), WorkOrderBasicUnitRelationEntity::getProductionBasicUnitId, deviceUnit.getIds())
                    .eq(WorkOrderBasicUnitRelationEntity::getWorkCenterType, WorkCenterTypeEnum.DEVICE.getCode())
                    .eq(deviceUnit.getIsInput() != null, WorkOrderBasicUnitRelationEntity::getIsProducing, deviceUnit.getIsInput())
            );
        }
        return wrapper.list();
    }

    @Override
    public List<String> queryWorkOrderNumbers(WorkOrderBasicUnitQueryDTO dto) {
        List<WorkOrderBasicUnitRelationEntity> relations = queryWorkOrderBasicUnit(dto);
        return relations.stream().map(WorkOrderBasicUnitRelationEntity::getWorkOrderNumber).distinct().collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchSaveWorkOrderBasicUnits(List<WorkOrderBasicUnitInsertDTO> insertDTOS) {
        if (CollectionUtils.isEmpty(insertDTOS)) {
            return;
        }
        // 删除工单关联的生产基本单元
        this.remove(new LambdaQueryWrapper<WorkOrderBasicUnitRelationEntity>()
                .in(WorkOrderBasicUnitRelationEntity::getWorkOrderNumber,
                        insertDTOS.stream().map(WorkOrderBasicUnitInsertDTO::getWorkOrderNumber)
                                .collect(Collectors.toList())));
        // 批量新增
        Date date = new Date();
        for (WorkOrderBasicUnitInsertDTO insertDTO : insertDTOS) {
            List<WorkOrderBasicUnitRelationInsertDTO> productBasicUnits = insertDTO.getProductBasicUnits();
            if (CollectionUtils.isEmpty(productBasicUnits)) {
                continue;
            }
            Map<Integer, String> nameMap = new HashMap<>();
            Map<Integer, String> codeMap = new HashMap<>();
            WorkOrderBasicUnitRelationInsertDTO basicUnitRelation = productBasicUnits.get(0);
            WorkCenterEntity workCenterEntity = workCenterService.getById(basicUnitRelation.getWorkCenterId());
            if (Objects.isNull(workCenterEntity)) {
                continue;
            }
            String workCenterType = workCenterEntity.getType();
            List<Integer> productBasicUnitIds = productBasicUnits.stream().map(WorkOrderBasicUnitRelationInsertDTO::getProductionBasicUnitId).collect(Collectors.toList());
            if (workCenterType.equals(WorkCenterTypeEnum.TEAM.getCode())) {
                List<SysTeamEntity> sysTeamEntities = teamService.listByIds(productBasicUnitIds);
                nameMap = sysTeamEntities.stream().collect(Collectors.toMap(SysTeamEntity::getId, SysTeamEntity::getTeamName));
                codeMap = sysTeamEntities.stream().collect(Collectors.toMap(SysTeamEntity::getId, SysTeamEntity::getTeamCode));
            } else if (workCenterType.equals(WorkCenterTypeEnum.LINE.getCode())) {
                List<ProductionLineEntity> productionLineEntities = lineService.listByIds(productBasicUnitIds);
                nameMap = productionLineEntities.stream().collect(Collectors.toMap(ProductionLineEntity::getProductionLineId, ProductionLineEntity::getName));
                codeMap = productionLineEntities.stream().collect(Collectors.toMap(ProductionLineEntity::getProductionLineId, ProductionLineEntity::getProductionLineCode));
            } else if (workCenterType.equals(WorkCenterTypeEnum.DEVICE.getCode())) {
                List<DeviceEntity> deviceEntities = deviceService.listByIds(productBasicUnitIds);
                nameMap = deviceEntities.stream().collect(Collectors.toMap(DeviceEntity::getDeviceId, DeviceEntity::getDeviceName));
                codeMap = deviceEntities.stream().collect(Collectors.toMap(DeviceEntity::getDeviceId, DeviceEntity::getDeviceCode));
            }
            List<WorkOrderBasicUnitRelationEntity> basicUnitRelationEntities = JacksonUtil.convertArray(productBasicUnits, WorkOrderBasicUnitRelationEntity.class);
            for (WorkOrderBasicUnitRelationEntity productBasicUnit : basicUnitRelationEntities) {
                productBasicUnit.setWorkCenterType(workCenterType);
                productBasicUnit.setIsolationId(productBasicUnit.getWorkCenterId() + Constants.CROSSBAR + productBasicUnit.getProductionBasicUnitId());
                productBasicUnit.setProductionBasicUnitName(nameMap.get(productBasicUnit.getProductionBasicUnitId()));
                productBasicUnit.setProductionBasicUnitCode(codeMap.get(productBasicUnit.getProductionBasicUnitId()));
                productBasicUnit.setWorkOrderNumber(insertDTO.getWorkOrderNumber());
                productBasicUnit.setCreateTime(date);
            }
            this.saveBatch(basicUnitRelationEntities);
            // 兼容历史数据，往废弃字段插入数据
            Integer firstProductBasicUnitId = productBasicUnitIds.get(0);
            if (workCenterType.equals(WorkCenterTypeEnum.LINE.getCode())) {
                workOrderService.lambdaUpdate().eq(WorkOrderEntity::getWorkOrderNumber, insertDTO.getWorkOrderNumber())
                        .set(workCenterType.equals(WorkCenterTypeEnum.LINE.getCode()), WorkOrderEntity::getLineId, firstProductBasicUnitId)
                        .set(workCenterType.equals(WorkCenterTypeEnum.LINE.getCode()), WorkOrderEntity::getLineName, nameMap.get(firstProductBasicUnitId))
                        .set(WorkOrderEntity::getDeviceId, null)
                        .set(WorkOrderEntity::getTeamId, null)
                        .set(WorkOrderEntity::getProductionBasicUnitId, firstProductBasicUnitId)
                        .update();
            } else if (workCenterType.equals(WorkCenterTypeEnum.DEVICE.getCode())) {
                workOrderService.lambdaUpdate().eq(WorkOrderEntity::getWorkOrderNumber, insertDTO.getWorkOrderNumber())
                        .set(workCenterType.equals(WorkCenterTypeEnum.DEVICE.getCode()), WorkOrderEntity::getDeviceId, firstProductBasicUnitId)
                        .set(WorkOrderEntity::getLineId, null)
                        .set(WorkOrderEntity::getLineName, null)
                        .set(WorkOrderEntity::getTeamId, null)
                        .set(WorkOrderEntity::getProductionBasicUnitId, firstProductBasicUnitId)
                        .update();
            } else if (workCenterType.equals(WorkCenterTypeEnum.TEAM.getCode())) {
                workOrderService.lambdaUpdate().eq(WorkOrderEntity::getWorkOrderNumber, insertDTO.getWorkOrderNumber())
                        .set(workCenterType.equals(WorkCenterTypeEnum.TEAM.getCode()), WorkOrderEntity::getTeamId, firstProductBasicUnitId)
                        .set(WorkOrderEntity::getDeviceId, null)
                        .set(WorkOrderEntity::getLineId, null)
                        .set(WorkOrderEntity::getLineName, null)
                        .set(WorkOrderEntity::getProductionBasicUnitId, firstProductBasicUnitId)
                        .update();
            }

        }
    }

    @Override
    public String getOccupiedWorkOrderNumber(Integer workCenterId, Integer productionBasicUnitId) {
        List<WorkOrderBasicUnitRelationEntity> list = this.lambdaQuery()
                .eq(WorkOrderBasicUnitRelationEntity::getWorkCenterId, workCenterId)
                .eq(WorkOrderBasicUnitRelationEntity::getProductionBasicUnitId, productionBasicUnitId)
                .eq(WorkOrderBasicUnitRelationEntity::getIsProducing, true)
                .list();
        return CollectionUtils.isEmpty(list) ? null : list.stream().map(WorkOrderBasicUnitRelationEntity::getWorkOrderNumber).collect(Collectors.joining(Constants.SEP));
    }
}