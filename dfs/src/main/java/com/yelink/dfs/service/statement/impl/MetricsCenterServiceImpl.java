package com.yelink.dfs.service.statement.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.metrics.dto.StaffWorkOrderPageDTO;
import com.yelink.dfs.entity.metrics.vo.StaffWorkOrderVO;
import com.yelink.dfs.entity.order.WorkOrderProcedureRelationEntity;
import com.yelink.dfs.entity.target.metrics.MetricsStaffWorkOrderDailyEntity;
import com.yelink.dfs.service.order.WorkOrderProcedureRelationService;
import com.yelink.dfs.service.statement.MetricsCenterService;
import com.yelink.dfs.service.target.metrics.MetricsStaffWorkOrderDailyService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author idea
 */
@Slf4j
@Service
public class MetricsCenterServiceImpl implements MetricsCenterService {

    @Resource
    private MetricsStaffWorkOrderDailyService metricsStaffWorkOrderDailyService;

    @Resource
    private WorkOrderProcedureRelationService workOrderProcedureRelationService;
    @Override
    public Page<StaffWorkOrderVO> staffWorkOrderPage(StaffWorkOrderPageDTO dto) {
        Page<MetricsStaffWorkOrderDailyEntity> originPage = originStaffWorkOrderPage(dto);
        Page<StaffWorkOrderVO> page = JacksonUtil.convertPage(originPage, StaffWorkOrderVO.class);
        showStaffWorkOrderName(page.getRecords());
        return page;
    }
    private void showStaffWorkOrderName(List<StaffWorkOrderVO> records) {
        if(CollUtil.isEmpty(records)) {
            return;
        }
        List<String> workOrderNumbers = records.stream().map(StaffWorkOrderVO::getWorkOrderNumber).collect(Collectors.toList());
        List<WorkOrderProcedureRelationEntity> procedureRelation = workOrderProcedureRelationService.lambdaQuery().in(WorkOrderProcedureRelationEntity::getWorkOrderNumber, workOrderNumbers).list();
        Map<String, String> workOrderProcedureNamesMap = procedureRelation.stream().collect(Collectors.groupingBy(
                WorkOrderProcedureRelationEntity::getWorkOrderNumber,
                Collectors.mapping(WorkOrderProcedureRelationEntity::getProcedureName, Collectors.joining(Constants.SEP))
        ));
        for (StaffWorkOrderVO record : records) {
            record.setProcedureNames(workOrderProcedureNamesMap.get(record.getWorkOrderNumber()));
        }
    }

    private Page<MetricsStaffWorkOrderDailyEntity> originStaffWorkOrderPage(StaffWorkOrderPageDTO dto) {
        LambdaQueryWrapper<MetricsStaffWorkOrderDailyEntity> wrapper = Wrappers.lambdaQuery(MetricsStaffWorkOrderDailyEntity.class);
        wrapper
                .eq(StrUtil.isNotBlank(dto.getWorkOrderNumber()), MetricsStaffWorkOrderDailyEntity::getWorkOrderNumber, dto.getWorkOrderNumber())
                .like(StrUtil.isNotBlank(dto.getWorkOrderNumberLike()), MetricsStaffWorkOrderDailyEntity::getWorkOrderNumber, dto.getWorkOrderNumberLike())
                .ge(dto.getRecordTimeLower() != null, MetricsStaffWorkOrderDailyEntity::getRecordTime, dto.getRecordTimeLower())
                .le(dto.getRecordTimeUpper() != null, MetricsStaffWorkOrderDailyEntity::getRecordTime, dto.getRecordTimeUpper())
                .like(StrUtil.isNotBlank(dto.getMaterialCodeLike()), MetricsStaffWorkOrderDailyEntity::getMaterialCode, dto.getMaterialCodeLike())
                .like(StrUtil.isNotBlank(dto.getMaterialNameLike()), MetricsStaffWorkOrderDailyEntity::getMaterialName, dto.getMaterialNameLike())
                .in(CollUtil.isNotEmpty(dto.getUsername()), MetricsStaffWorkOrderDailyEntity::getUsername, dto.getUsername())
                .in(CollUtil.isNotEmpty(dto.getWorkCenterIds()), MetricsStaffWorkOrderDailyEntity::getWorkCenterId, dto.getWorkCenterIds())
                .in(CollUtil.isNotEmpty(dto.getGids()), MetricsStaffWorkOrderDailyEntity::getGid, dto.getGids())
                .orderByDesc(MetricsStaffWorkOrderDailyEntity::getId)
        ;
        Page<MetricsStaffWorkOrderDailyEntity> page = dto.buildPage();
        if(CollUtil.isNotEmpty(dto.getProcedureName())) {
            List<WorkOrderProcedureRelationEntity> procedureRelation = workOrderProcedureRelationService.lambdaQuery().in(WorkOrderProcedureRelationEntity::getProcedureName, dto.getProcedureName()).list();
            if(CollUtil.isEmpty(procedureRelation)) {
                return page;
            }
            wrapper.in(MetricsStaffWorkOrderDailyEntity::getWorkOrderNumber, procedureRelation.stream().map(WorkOrderProcedureRelationEntity::getWorkOrderNumber).collect(Collectors.toList()));
        }
        metricsStaffWorkOrderDailyService.page(page, wrapper);
        return page;
    }
}
