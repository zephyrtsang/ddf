package com.yelink.dfs.service.statement.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.order.CompletionRateEnum;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitRelationEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.statement.dto.InputOutputStatementListDTO;
import com.yelink.dfs.entity.statement.dto.InputOutputStatementSelectDTO;
import com.yelink.dfs.entity.target.metrics.MetricsWorkOrderHourlyEntity;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitRelationService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.statement.InputOutputStatementService;
import com.yelink.dfs.service.target.metrics.MetricsWorkOrderHourlyService;
import com.yelink.dfscommon.common.sort.SortDTO;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.dto.FilteringCriteriaDto;
import com.yelink.dfscommon.utils.MathUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @description: 统计业务层
 * @author: shuang
 * @time: 2020/6/30
 */
@Service
@AllArgsConstructor
public class InputOutputStatementServiceImpl implements InputOutputStatementService {
    private WorkOrderService workOrderService;
    private MaterialService materialService;
    private ProductionLineService productionLineService;
    private GridService gridService;
    private MetricsWorkOrderHourlyService metricsWorkOrderHourlyService;
    private WorkOrderBasicUnitRelationService workOrderBasicUnitRelationService;


    @Override
    public Page<InputOutputStatementListDTO> getList(InputOutputStatementSelectDTO selectDTO) {
        List<String> workOrderNumbers = null;
        //工单筛选以及工单每小时监控筛选分类
        List<FilteringCriteriaDto> workOrderFilterDto = new ArrayList<>();
        List<FilteringCriteriaDto> workOrderHourlyDto = new ArrayList<>();
        if (!CollectionUtils.isEmpty(selectDTO.getFilterList())) {
            for (FilteringCriteriaDto filteringCriteriaDto : selectDTO.getFilterList()) {
                if ("workOrderNumber".equals(filteringCriteriaDto.getCode())||"recordTime".equals(filteringCriteriaDto.getCode())||"qualifiedRate".equals(filteringCriteriaDto.getCode())) {
                    workOrderHourlyDto.add(filteringCriteriaDto);
                } else {
                    workOrderFilterDto.add(filteringCriteriaDto);
                }
            }
        }
        //如果没有工单相关的查询条件，则不进行工单查询
        if (!CollectionUtils.isEmpty(workOrderFilterDto)||!StringUtils.isAllBlank(selectDTO.getSaleOrderNumber(), selectDTO.getGridIds(), selectDTO.getLineName(), selectDTO.getMaterialCode(),
                selectDTO.getMaterialName(), selectDTO.getPlanStartTimeStart(), selectDTO.getPlanStartTimeEnd(),
                selectDTO.getActualStartTimeStart(), selectDTO.getActualStartTimeEnd())) {
            workOrderNumbers = getWorkOrderNumbersBySelect(selectDTO,workOrderFilterDto);
            if (CollectionUtils.isEmpty(workOrderNumbers)) {
                return new Page<>();
            }
        }
        int current = selectDTO.getCurrent() == null ? 1 : selectDTO.getCurrent();
        //分页处理上限
        int size = selectDTO.getSize() == null ? 50000 : selectDTO.getSize();

        LambdaQueryWrapper<MetricsWorkOrderHourlyEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(selectDTO.getWorkOrderNumber()), MetricsWorkOrderHourlyEntity::getWorkOrderNumber, selectDTO.getWorkOrderNumber())
                .in(!CollectionUtils.isEmpty(workOrderNumbers), MetricsWorkOrderHourlyEntity::getWorkOrderNumber, workOrderNumbers)
                .between(StringUtils.isNoneBlank(selectDTO.getRecordTimeStart(), selectDTO.getRecordTimeEnd()), MetricsWorkOrderHourlyEntity::getRecordTime,
                        selectDTO.getRecordTimeStart(), selectDTO.getRecordTimeEnd());
        // 合格率筛选
        rateFilter(selectDTO.getQualifiedRate(), wrapper, MetricsWorkOrderHourlyEntity::getQualifiedRate);
        //加筛选
        WrapperUtil.filterApplySql(wrapper,workOrderHourlyDto);
        if (!CollectionUtils.isEmpty(selectDTO.getSortList())) {
            for (SortDTO sortDTO : selectDTO.getSortList()) {
                // 合格率排序
                wrapper.orderBy("qualifiedRate".equals(sortDTO.getColumn()), !sortDTO.getDesc(), MetricsWorkOrderHourlyEntity::getQualifiedRate);
            }
        }
        wrapper.orderByDesc(MetricsWorkOrderHourlyEntity::getRecordTime);


        Page<MetricsWorkOrderHourlyEntity> pageData = metricsWorkOrderHourlyService.page(new Page<>(current, size), wrapper);
        List<MetricsWorkOrderHourlyEntity> entities = pageData.getRecords();
        //处理其他字段
        Page<InputOutputStatementListDTO> page = new Page<>(current, size);
        page.setRecords(setNameForList(entities));
        page.setTotal(pageData.getTotal());
        return page;
    }

    /**
     * 合格率过滤
     */
    private void rateFilter(String rate, LambdaQueryWrapper<MetricsWorkOrderHourlyEntity> wrapper, SFunction<MetricsWorkOrderHourlyEntity, ?> column) {
        if (StringUtils.isNotEmpty(rate) && Objects.nonNull(CompletionRateEnum.getByType(rate))) {
            switch (CompletionRateEnum.getByType(rate)) {
                // (0%,50%]
                case BETWEEN_ZERO_AND_FIFTY_PERCENT:
                    wrapper.gt(column, 0)
                            .le(column, 0.5);
                    break;
                // (50%,100)
                case BETWEEN_FIFTY_AND_ONE_HUNDRED_PERCENT:
                    wrapper.gt(column, 0.5)
                            .lt(column, 1);
                    break;
                // >=100%
                case GREATER_THAN_OR_EQUAL_TO_ONE_HUNDRED_PERCENT:
                    wrapper.ge(column, 1);
                    break;
                // <=0%或者完成率为空的
                default:
                    wrapper.and(o -> o.isNull(column)
                            .or().le(column, 0));
            }
        }
    }

    private ArrayList<InputOutputStatementListDTO> setNameForList(List<MetricsWorkOrderHourlyEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList<>();
        }
        List<String> workOrderNumbers = list.stream().map(MetricsWorkOrderHourlyEntity::getWorkOrderNumber).distinct().collect(Collectors.toList());
        Map<String, WorkOrderEntity> workOrderMap = new HashMap<>();
        Map<String, String> materialMap = new HashMap<>();
        HashMap<Integer, String> gnameMap = new HashMap<>();
        Map<String, List<WorkOrderBasicUnitRelationEntity>> orderBasicUnitGroup = new HashMap<>();
        if (!CollectionUtils.isEmpty(workOrderNumbers)) {
            List<WorkOrderEntity> workOrderEntities = workOrderService.lambdaQuery()
                    .in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers)
                    .list();
            workOrderMap = workOrderEntities.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, o -> o));
            //物料
            List<String> materialCodes = workOrderEntities.stream().map(WorkOrderEntity::getMaterialCode).distinct().collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(materialCodes)) {
                materialMap = materialService.getMaterialCodeNameMap(materialCodes);
            }
            //车间
            List<Integer> lineIds = workOrderEntities.stream().map(WorkOrderEntity::getLineId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(lineIds)) {
                List<ProductionLineEntity> productionLineEntities = productionLineService.listByIds(lineIds);
                List<Integer> gids = productionLineEntities.stream().map(ProductionLineEntity::getGid).distinct().collect(Collectors.toList());
                List<GridEntity> gridEntities = gridService.listByIds(gids);
                Map<Integer, String> gridMap = gridEntities.stream().collect(Collectors.toMap(GridEntity::getGid, GridEntity::getGname));
                for (ProductionLineEntity lineEntity : productionLineEntities) {
                    if (gridMap.containsKey(lineEntity.getGid())) {
                        gnameMap.put(lineEntity.getProductionLineId(), gridMap.get(lineEntity.getGid()));
                    }

                }
            }
            // 生产基本单元
            orderBasicUnitGroup = workOrderBasicUnitRelationService.groupByWorkOrderNumbers(workOrderNumbers);

        }
        ArrayList<InputOutputStatementListDTO> dtos = new ArrayList<>();
        for (MetricsWorkOrderHourlyEntity monitorEntity : list) {
            String workOrderNumber = monitorEntity.getWorkOrderNumber();
            InputOutputStatementListDTO build = InputOutputStatementListDTO.builder()
                    .workOrderNumber(workOrderNumber)
                    .produceQuantity(monitorEntity.getProduceQuantity())
                    .inputQuantity(monitorEntity.getInputQuantity())
                    .unqualifiedQuantity(monitorEntity.getUnqualifiedQuantity())
                    .qualifiedRate(monitorEntity.getQualifiedRate())
                    .recordTime(monitorEntity.getRecordTime())
//                    .unqualifiedRecordQuantity(monitorEntity.getUnqualifiedRecordQuantity())
                    .unqualifiedRecordItemQuantity(monitorEntity.getUnqualifiedRecordItemQuantity())
                    .build();
            if (workOrderMap.containsKey(workOrderNumber)) {
                WorkOrderEntity entity = workOrderMap.get(workOrderNumber);
                List<WorkOrderBasicUnitRelationEntity> basicUnits = orderBasicUnitGroup.getOrDefault(workOrderNumber, Collections.emptyList());
                String basicUnitNames = basicUnits.stream().map(WorkOrderBasicUnitRelationEntity::getProductionBasicUnitName).filter(Objects::nonNull).collect(Collectors.joining(Constant.SEP));

                //计算达成率：完成数/计划数*100%
                Double finishCount = entity.getFinishCount();
                Double planQuantity = entity.getPlanQuantity();
                build.setFinishCount(finishCount);
                build.setPlanQuantity(planQuantity);
                build.setGridName(gnameMap.get(entity.getLineId()));
                build.setLineName(entity.getLineName());
                build.setDeviceName(WorkCenterTypeEnum.DEVICE.getCode().equals(entity.getWorkCenterType())? basicUnitNames: null);
                build.setTeamName(WorkCenterTypeEnum.TEAM.getCode().equals(entity.getWorkCenterType())? basicUnitNames: null);
                build.setSaleOrderNumber(entity.getSaleOrderNumber());
                build.setPlanStartTime(entity.getStartDate());
                build.setActualStartTime(entity.getActualStartDate());
                build.setMaterialCode(entity.getMaterialCode());
                build.setMaterialName(materialMap.get(entity.getMaterialCode()));
                Double finishRate = planQuantity == null || planQuantity == 0 || finishCount == null ? null : MathUtil.divideDouble(finishCount, planQuantity, 4, RoundingMode.HALF_UP);
                build.setFinishRate(finishRate);
            }
            dtos.add(build);
        }
        return dtos;
    }

    /**
     * 工单查询条件
     *
     * @param selectDTO
     * @return
     */
    private List<String> getWorkOrderNumbersBySelect(InputOutputStatementSelectDTO selectDTO, List<FilteringCriteriaDto> workOrderFilterDto) {
        List<FilteringCriteriaDto> productionLineFilterList=new ArrayList<>();
        List<FilteringCriteriaDto> materialFilterList=new ArrayList<>();
        List<FilteringCriteriaDto> workOrderFilterList=new ArrayList<>();
        //筛选条件分类以及特殊字段处理
        for(FilteringCriteriaDto filteringCriteriaDto:workOrderFilterDto){
            if("gid".equals(filteringCriteriaDto.getCode())){
                productionLineFilterList.add(filteringCriteriaDto);
            }else if("materialCode".equals(filteringCriteriaDto.getCode())){
                filteringCriteriaDto.setCode("code");
                materialFilterList.add(filteringCriteriaDto);
            }else if("materialName".equals(filteringCriteriaDto.getCode())){
                filteringCriteriaDto.setCode("name");
                materialFilterList.add(filteringCriteriaDto);
            }else{
                workOrderFilterList.add(filteringCriteriaDto);
            }
        }
        List<Integer> lineIds = null;
        if (StringUtils.isNotBlank(selectDTO.getGridIds())||!CollectionUtils.isEmpty(productionLineFilterList)) {
            LambdaQueryWrapper<ProductionLineEntity> lineEntityLambdaQueryWrapper = new LambdaQueryWrapper<>();
            lineEntityLambdaQueryWrapper.select(ProductionLineEntity::getProductionLineId);
            if(StringUtils.isNotBlank(selectDTO.getGridIds())) {
                lineEntityLambdaQueryWrapper.in(ProductionLineEntity::getGid, Arrays.stream(selectDTO.getGridIds().split(Constants.SEP)).map(Integer::valueOf).collect(Collectors.toList()));
            }
            WrapperUtil.filterApplySql(lineEntityLambdaQueryWrapper,productionLineFilterList);
            lineIds = productionLineService.list(lineEntityLambdaQueryWrapper).stream().map(ProductionLineEntity::getProductionLineId).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(lineIds)) {
                return new ArrayList<>();
            }
        }
        // 物料名称
        List<String> materialCodes=null;
        if (StringUtils.isNotBlank(selectDTO.getMaterialCode()) || StringUtils.isNotBlank(selectDTO.getMaterialName())||!CollectionUtils.isEmpty(materialFilterList)) {
            LambdaQueryWrapper<MaterialEntity> materialQueryWrapper = new LambdaQueryWrapper<>();
            materialQueryWrapper.select(MaterialEntity::getCode);
            materialQueryWrapper.like(StringUtils.isNotBlank(selectDTO.getMaterialCode()), MaterialEntity::getCode, selectDTO.getMaterialCode());
            materialQueryWrapper.like(StringUtils.isNotBlank(selectDTO.getMaterialName()), MaterialEntity::getName, selectDTO.getMaterialName());
            WrapperUtil.filterApplySql(materialQueryWrapper,materialFilterList);
            List<MaterialEntity> materialEntities = materialService.list(materialQueryWrapper);
             materialCodes = materialEntities.stream().map(MaterialEntity::getCode).distinct().collect(Collectors.toList());
            if (CollectionUtils.isEmpty(materialCodes)) {
                return new ArrayList<>();
            }
        }
        LambdaQueryWrapper<WorkOrderEntity> workOrderQueryWrapper = new LambdaQueryWrapper<>();
        workOrderQueryWrapper.select(WorkOrderEntity::getWorkOrderNumber);
        workOrderQueryWrapper.in(!CollectionUtils.isEmpty(materialCodes), WorkOrderEntity::getMaterialCode, materialCodes);
        workOrderQueryWrapper.in(!CollectionUtils.isEmpty(lineIds), WorkOrderEntity::getLineId, lineIds);
        workOrderQueryWrapper.like(StringUtils.isNotBlank(selectDTO.getSaleOrderNumber()), WorkOrderEntity::getSaleOrderNumber, selectDTO.getSaleOrderNumber());
        workOrderQueryWrapper.like(StringUtils.isNotBlank(selectDTO.getLineName()), WorkOrderEntity::getLineName, selectDTO.getLineName());
        workOrderQueryWrapper.between(StringUtils.isNoneBlank(selectDTO.getPlanStartTimeStart(), selectDTO.getPlanStartTimeEnd()),
                WorkOrderEntity::getStartDate, selectDTO.getPlanStartTimeStart(), selectDTO.getPlanStartTimeEnd());
        workOrderQueryWrapper.between(StringUtils.isNoneBlank(selectDTO.getActualStartTimeStart(), selectDTO.getActualStartTimeEnd()),
                WorkOrderEntity::getActualStartDate, selectDTO.getActualStartTimeStart(), selectDTO.getActualStartTimeEnd());
        WrapperUtil.filterApplySql(workOrderQueryWrapper,workOrderFilterList);
        List<WorkOrderEntity> list = workOrderService.list(workOrderQueryWrapper);
        return list.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
    }

}

