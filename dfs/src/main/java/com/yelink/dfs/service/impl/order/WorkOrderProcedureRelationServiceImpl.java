package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderProcedureRelationEntity;
import com.yelink.dfs.entity.order.dto.ProcedureWorkOrderSelectDTO;
import com.yelink.dfs.entity.product.CraftEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.ProcedureControllerConfigEntity;
import com.yelink.dfs.entity.product.ProcedureEntity;
import com.yelink.dfs.mapper.order.WorkOrderMapper;
import com.yelink.dfs.mapper.order.WorkOrderProcedureRelationMapper;
import com.yelink.dfs.mapper.product.ProcedureMapper;
import com.yelink.dfs.service.code.ProductFlowCodeService;
import com.yelink.dfs.service.order.IsolationService;
import com.yelink.dfs.service.order.WorkOrderProcedureRelationService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.product.CraftService;
import com.yelink.dfs.service.product.ProcedureControllerConfigService;
import com.yelink.dfs.service.product.ProcedureService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhuang
 * @Date 2022-04-21 12:04
 */
@Service
@Slf4j
public class WorkOrderProcedureRelationServiceImpl extends ServiceImpl<WorkOrderProcedureRelationMapper, WorkOrderProcedureRelationEntity> implements WorkOrderProcedureRelationService {

    @Resource
    @Lazy
    private WorkOrderMapper workOrderMapper;
    @Resource
    @Lazy
    private ProcedureMapper procedureMapper;
    @Resource
    @Lazy
    private IsolationService isolationService;
    @Resource
    @Lazy
    private CraftService craftService;
    @Resource
    @Lazy
    private CraftProcedureService craftProcedureService;
    @Resource
    @Lazy
    private ProductFlowCodeService productFlowCodeService;
    @Resource
    @Lazy
    private ProcedureControllerConfigService procedureControllerConfigService;
    @Resource
    @Lazy
    private ProcedureService procedureService;

    @Override
    public List<WorkOrderEntity> getWorkOrderListByProcedureId(Integer procedureId) {
        LambdaQueryWrapper<WorkOrderProcedureRelationEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(WorkOrderProcedureRelationEntity::getProcedureId, procedureId);
        List<WorkOrderProcedureRelationEntity> procedureRelationEntities = this.list(qw);
        if (!CollectionUtils.isEmpty(procedureRelationEntities)) {
            List<String> workOrderNumbers = procedureRelationEntities.stream()
                    .map(WorkOrderProcedureRelationEntity::getWorkOrderNumber).collect(Collectors.toList());
            LambdaQueryWrapper<WorkOrderEntity> workOrderWrapper = new LambdaQueryWrapper<>();
            workOrderWrapper.in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers);
            return workOrderMapper.selectList(workOrderWrapper);
        }
        return new ArrayList<>();
    }

    @Override
    public List<String> getCraftProcedureNamesByWorkOrderNumber(String workOrderNumber) {
        List<String> craftProcedureNames = new ArrayList<>();
        List<WorkOrderProcedureRelationEntity> procedureRelationEntities = getWorkOrderProcedureRelationEntities(workOrderNumber);
        if (!CollectionUtils.isEmpty(procedureRelationEntities)) {
            craftProcedureNames = procedureRelationEntities.stream()
                    .map(WorkOrderProcedureRelationEntity::getCraftProcedureName).collect(Collectors.toList());
        }
        return craftProcedureNames;
    }


    @Override
    public List<CraftProcedureEntity> getCraftProcedureListByWorkOrderNumber(String workOrderNumber) {
        List<WorkOrderProcedureRelationEntity> procedureRelationEntities = getWorkOrderProcedureRelationEntities(workOrderNumber);
        if (CollectionUtils.isEmpty(procedureRelationEntities)) {
            return new ArrayList<>();
        }
        List<Integer> craftProcedureIds = procedureRelationEntities.stream()
                .map(WorkOrderProcedureRelationEntity::getCraftProcedureId).collect(Collectors.toList());
        Map<Integer, String> procedureCodeMap = procedureRelationEntities.stream().collect(Collectors.toMap(WorkOrderProcedureRelationEntity::getCraftProcedureId, WorkOrderProcedureRelationEntity::getProcedureCode));
        CraftProcedureService craftProcedureService = SpringUtil.getBean(CraftProcedureService.class);
        List<CraftProcedureEntity> craftProcedureEntities = craftProcedureService.listByIds(craftProcedureIds);
        // 设置关联工序标识
        Map<Integer, ProcedureControllerConfigEntity> configMap = procedureControllerConfigService.getMapByCraftProcedureIds(craftProcedureIds);
        for (CraftProcedureEntity craftProcedureEntity : craftProcedureEntities) {
            ProcedureControllerConfigEntity configEntity = configMap.get(craftProcedureEntity.getId());
            craftProcedureEntity.setProcedureCode(procedureCodeMap.get(craftProcedureEntity.getId()));
            // 添加换算系数
            craftProcedureEntity.setConversionFactor(configEntity != null ? configEntity.getConversionFactor() : 1);
        }
        return CraftProcedureEntity.sortNearProcedures(craftProcedureEntities);
    }

    /**
     * 插入到工单工序关联表
     */
    @Override
    public void insertWorkOrderProcedureRelation(WorkOrderEntity workOrderEntity) {
        if (CollectionUtils.isEmpty(workOrderEntity.getCraftProcedureEntities())) {
            return;
        }
        List<ProcedureEntity> procedures = procedureMapper.selectBatchIds(workOrderEntity.getCraftProcedureEntities().stream().map(CraftProcedureEntity::getProcedureId).collect(Collectors.toSet()));
        Map<Integer, ProcedureEntity> procedureIdEntityMap = procedures.stream().collect(Collectors.toMap(ProcedureEntity::getProcedureId, v -> v));

        List<CraftEntity> crafts = craftService.listByIds(workOrderEntity.getCraftProcedureEntities().stream().map(CraftProcedureEntity::getCraftId).collect(Collectors.toSet()));
        Map<Integer, CraftEntity> craftIdEntityMap = crafts.stream().collect(Collectors.toMap(CraftEntity::getCraftId, v -> v));

        List<CraftProcedureEntity>  craftProcedures = craftProcedureService.listByIds(workOrderEntity.getCraftProcedureEntities().stream().map(CraftProcedureEntity::getId).collect(Collectors.toSet()));
        Map<Integer, CraftProcedureEntity> craftProceduresEntityMap = craftProcedures.stream().collect(Collectors.toMap(CraftProcedureEntity::getId, v -> v));

        List<WorkOrderProcedureRelationEntity> list = new ArrayList<>();
        for (CraftProcedureEntity craftProcedureEntity : workOrderEntity.getCraftProcedureEntities()) {
            CraftEntity craftEntity = craftIdEntityMap.get(craftProcedureEntity.getCraftId());
            ProcedureEntity procedureEntity = procedureIdEntityMap.get(craftProcedureEntity.getProcedureId());
            CraftProcedureEntity craftProcedureEntityDb = craftProceduresEntityMap.get(craftProcedureEntity.getId());

            list.add(WorkOrderProcedureRelationEntity.builder()
                    .workOrderId(workOrderEntity.getWorkOrderId())
                    .workOrderNumber(workOrderEntity.getWorkOrderNumber())
                    .procedureId(craftProcedureEntity.getProcedureId())
                    .procedureName(procedureEntity.getName())
                    .craftId(craftProcedureEntity.getCraftId())
                    .craftCode(craftEntity.getCraftCode())
                    .craftProcedureId(craftProcedureEntity.getId())
                    .craftProcedureName(craftProcedureEntity.getProcedureName())
                    .lineModelId(craftProcedureEntityDb.getLineModelId())
                    .build());
        }
        this.saveBatch(list);
    }

    /**
     * 更新工单工序关联表
     */
    @Override
    public void updateWorkOrderProcedureRelation(WorkOrderEntity entity) {
        // 获取原绑定关联的工艺工序
        List<CraftProcedureEntity> craftProcedureEntities = getCraftProcedureListByWorkOrderNumber(entity.getWorkOrderNumber());
        if (!CollectionUtils.isEmpty(craftProcedureEntities)) {
            // 删除原有绑定关系
            LambdaQueryWrapper<WorkOrderProcedureRelationEntity> rm = new LambdaQueryWrapper<>();
            rm.eq(WorkOrderProcedureRelationEntity::getWorkOrderNumber, entity.getWorkOrderNumber());
            this.remove(rm);
            // 重新绑定工艺工序
            insertWorkOrderProcedureRelation(entity);
        } else {
            // 绑定工艺工序
            insertWorkOrderProcedureRelation(entity);
        }
    }

    @Override
    public List<WorkOrderEntity> getWorkOrderListByCraftProcedureId(Integer craftProcedureId, String orderNumber, String username) {
        LambdaQueryWrapper<WorkOrderProcedureRelationEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(WorkOrderProcedureRelationEntity::getCraftProcedureId, craftProcedureId);
        List<WorkOrderProcedureRelationEntity> procedureRelationEntities = this.list(qw);
        if (!CollectionUtils.isEmpty(procedureRelationEntities)) {
            List<String> workOrderNumbers = procedureRelationEntities.stream()
                    .map(WorkOrderProcedureRelationEntity::getWorkOrderNumber).collect(Collectors.toList());
            LambdaQueryWrapper<WorkOrderEntity> workOrderWrapper = new LambdaQueryWrapper<>();
            workOrderWrapper.in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers)
                    .ne(WorkOrderEntity::getState, WorkOrderStateEnum.CREATED.getCode());
            // 数据隔离
            Boolean hasPermission = isolationService.dataIsolation(username, workOrderWrapper);
            if (!hasPermission) {
                return new ArrayList<>();
            }
            List<WorkOrderEntity> workOrderEntities = workOrderMapper.selectList(workOrderWrapper);
            for (WorkOrderEntity workOrderEntity : workOrderEntities) {
                workOrderEntity.setStateName(WorkOrderStateEnum.getNameByCode(workOrderEntity.getState()));
            }
            return workOrderEntities.stream().filter(o -> o.getProductOrderNumber() != null && o.getProductOrderNumber().contains(orderNumber)).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }

    @Override
    public List<WorkOrderProcedureRelationEntity> getWorkOrderProcedureRelationEntities(String workOrderNumber) {
        List<WorkOrderProcedureRelationEntity> list = this.lambdaQuery()
                .eq(WorkOrderProcedureRelationEntity::getWorkOrderNumber, workOrderNumber).list();
        List<Integer> procedureIds = list.stream().map(WorkOrderProcedureRelationEntity::getProcedureId).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(procedureIds)) {
            Map<Integer, String> map = procedureService.listByIds(procedureIds).stream().collect(Collectors.toMap(ProcedureEntity::getProcedureId, ProcedureEntity::getProcedureCode));
            for (WorkOrderProcedureRelationEntity entity : list) {
                entity.setProcedureCode(map.get(entity.getProcedureId()));
            }
        }
        return list;
    }

    /**
     * 通过工艺工序id插询工单
     *
     * @param nextCpIds
     * @param workOrderCirculationState
     * @return
     */
    @Override
    public Integer getWorkOrderCountByCirculationState(List<Integer> nextCpIds, Integer workOrderCirculationState) {
        return this.baseMapper.getWorkOrderCountByCirculationState(nextCpIds, workOrderCirculationState);
    }

    /**
     * 最小流转时长
     *
     * @param nextCpId
     * @return
     */
    @Override
    public WorkOrderEntity getMinCirculationDuration(Integer nextCpId, Integer orderId) {
        return this.baseMapper.getMinCirculationDuration(nextCpId, orderId);

    }

    @Override
    public List<Integer> getWorkOrderListByProcedureName(String craftName) {
        LambdaQueryWrapper<WorkOrderProcedureRelationEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(WorkOrderProcedureRelationEntity::getCraftProcedureName, craftName);
        List<WorkOrderProcedureRelationEntity> list = this.list(queryWrapper);
        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList<>();
        }
        return list.stream().map(WorkOrderProcedureRelationEntity::getWorkOrderId).collect(Collectors.toList());
    }

    @Override
    public WorkOrderProcedureRelationEntity getOneByWorkOrderAndProcedureId(Integer workOrderId, Integer procedureId) {
        LambdaQueryWrapper<WorkOrderProcedureRelationEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WorkOrderProcedureRelationEntity::getProcedureId, procedureId)
                .eq(WorkOrderProcedureRelationEntity::getWorkOrderId, workOrderId).last("limit 1");
        return this.getOne(queryWrapper);
    }

    @Override
    public List<WorkOrderEntity> getProcedureOrderList(ProcedureWorkOrderSelectDTO dto) {
        List<WorkOrderProcedureRelationEntity> relationEntities = lambdaQuery().eq(WorkOrderProcedureRelationEntity::getProcedureId, dto.getProcedureId()).list();
        List<String> workOrderNumbers = relationEntities.stream().map(WorkOrderProcedureRelationEntity::getWorkOrderNumber).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(workOrderNumbers)) {
            return Collections.emptyList();
        }
        List<WorkOrderEntity> workOrderEntityList = workOrderMapper.selectList(Wrappers.lambdaQuery(WorkOrderEntity.class).in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers));
        // 如果输入框有数据, 则再过滤
        if (!StringUtils.isEmpty(dto.getInputNumber())) {
            if (dto.getInputIsWorkOrder() == null) {
                throw new ResponseException("inputIsWorkOrder 字段未输入");
            }
            // 输入的是流水码
            if (!dto.getInputIsWorkOrder()) {
                List<WorkOrderEntity> workOrders = productFlowCodeService.getWorkOrderByProductFlowCode(dto.getInputNumber());
                Set<String> workOrderSet = workOrderEntityList.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toSet());
                if (CollectionUtils.isEmpty(workOrders)) {
                    return Collections.emptyList();
                }
                return workOrders.stream().filter(e -> workOrderSet.contains(e.getWorkOrderNumber())).collect(Collectors.toList());
            } else {
                // 输入的是工单号
                // 模糊？
                if (Boolean.TRUE.equals(dto.getInputIsLike())) {
                    return workOrderEntityList.stream().filter(e -> e.getWorkOrderNumber() != null && e.getWorkOrderNumber().contains(dto.getInputNumber())).collect(Collectors.toList());
                } else {
                    return workOrderEntityList.stream().filter(e -> Objects.equals(e.getWorkOrderNumber(), dto.getInputNumber())).collect(Collectors.toList());
                }
            }
        } else {
            return workOrderEntityList;
        }
    }

    @Override
    public List<Integer> getProcedureIdsByWorkerOrderId(Integer workOrderId) {
        List<WorkOrderProcedureRelationEntity> list = this.lambdaQuery().eq(WorkOrderProcedureRelationEntity::getWorkOrderId, workOrderId).list();
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list.stream().map(WorkOrderProcedureRelationEntity::getProcedureId).collect(Collectors.toList());
    }

    @Override
    public Map<String, List<CraftProcedureEntity>> workOrderCraftProceduresGroup(List<String> workOrderNumbers) {
        if (CollectionUtils.isEmpty(workOrderNumbers)) {
            return new HashMap<>(8);
        }
        // 关系
        List<WorkOrderProcedureRelationEntity> procedureRelations = this.lambdaQuery().in(WorkOrderProcedureRelationEntity::getWorkOrderNumber, workOrderNumbers).list();
        // 工艺工序id
        List<Integer> craftProcedureIds = procedureRelations.stream().map(WorkOrderProcedureRelationEntity::getCraftProcedureId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(craftProcedureIds)) {
            return new HashMap<>(8);
        }
        CraftProcedureService craftProcedureService = cn.hutool.extra.spring.SpringUtil.getBean(CraftProcedureService.class);
        List<CraftProcedureEntity> craftProcedures = craftProcedureService.listByIds(craftProcedureIds);
        Map<Integer, CraftProcedureEntity> craftProcedureIdMap = craftProcedures.stream().collect(Collectors.toMap(CraftProcedureEntity::getId, Function.identity()));
        // 按照工单分组
        return procedureRelations.stream().filter(e -> craftProcedureIdMap.get(e.getCraftProcedureId()) != null).collect(Collectors.groupingBy(
                WorkOrderProcedureRelationEntity::getWorkOrderNumber,
                Collectors.mapping(
                        e -> craftProcedureIdMap.get(e.getCraftProcedureId()),
                        Collectors.toList()
                )
        ));
    }

    @Override
    public Map<String, String> getProcedureNameMap(List<WorkOrderEntity> workOrderEntities) {
        Map<String, String> procedureNameMap = new HashMap<>();
        List<String> workOrderNumbers = workOrderEntities.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(workOrderNumbers)) {
            return procedureNameMap;
        }
        Map<String, List<WorkOrderProcedureRelationEntity>> craftProcedureMap = this.lambdaQuery().in(WorkOrderProcedureRelationEntity::getWorkOrderNumber, workOrderNumbers)
                .list().stream()
                .collect(Collectors.groupingBy(WorkOrderProcedureRelationEntity::getWorkOrderNumber));
        for (Map.Entry<String, List<WorkOrderProcedureRelationEntity>> entry : craftProcedureMap.entrySet()) {
            String procedureNames = entry.getValue().stream()
                    .map(WorkOrderProcedureRelationEntity::getCraftProcedureName)
                    .collect(Collectors.joining(Constant.SEP));
            procedureNameMap.put(entry.getKey(), procedureNames);
        }
        return procedureNameMap;
    }

    @Override
    public Map<String, String> getCraftProcedureIdMap(List<String> workOrderNumbers) {
        Map<String, String> craftProcedureIdMap = new HashMap<>(8);
        if (CollectionUtils.isEmpty(workOrderNumbers)) {
            return craftProcedureIdMap;
        }
        Map<String, List<WorkOrderProcedureRelationEntity>> relationMap = this.lambdaQuery()
                .in(WorkOrderProcedureRelationEntity::getWorkOrderNumber, workOrderNumbers)
                .list().stream()
                .collect(Collectors.groupingBy(WorkOrderProcedureRelationEntity::getWorkOrderNumber));
        for (Map.Entry<String, List<WorkOrderProcedureRelationEntity>> entry : relationMap.entrySet()) {
            String craftProcedureIds = entry.getValue().stream()
                    .map(WorkOrderProcedureRelationEntity::getCraftProcedureId)
                    .filter(Objects::nonNull)
                    .map(String::valueOf)
                    .collect(Collectors.joining(Constant.SEP));
            craftProcedureIdMap.put(entry.getKey(), craftProcedureIds);
        }
        return craftProcedureIdMap;
    }
}
