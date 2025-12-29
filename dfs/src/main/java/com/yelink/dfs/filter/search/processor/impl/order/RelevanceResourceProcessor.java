package com.yelink.dfs.filter.search.processor.impl.order;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.entity.order.WorkOrderDeviceRelevanceEntity;
import com.yelink.dfs.entity.order.WorkOrderLineRelevanceEntity;
import com.yelink.dfs.entity.order.WorkOrderTeamRelevanceEntity;
import com.yelink.dfs.service.order.WorkOrderDeviceRelevanceService;
import com.yelink.dfs.service.order.WorkOrderLineRelevanceService;
import com.yelink.dfs.service.order.WorkOrderTeamRelevanceService;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.orm.search.processor.SpecialFieldProcessor;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 质检记录的关联资源字段处理器
 * 处理用户传值格式："workCenterType" + "_" + "productionBasicUnitId"
 * 即工作中心类型 + 生产基本单元id
 *
 * @author cwp
 * @date 2025/8/20
 */
@Component
@Slf4j
public class RelevanceResourceProcessor extends ProductBasicUnitCommonProcessor implements SpecialFieldProcessor {

    @Resource
    private WorkOrderDeviceRelevanceService workOrderDeviceRelevanceService;
    @Resource
    private WorkOrderTeamRelevanceService workOrderTeamRelevanceService;
    @Resource
    private WorkOrderLineRelevanceService workOrderLineRelevanceService;

    private static final String FIELD_NAME = "relevanceResourceName";

    @Override
    public boolean supports(String fieldName) {
        return FIELD_NAME.equals(fieldName);
    }

    @Override
    public boolean supports(String modelName, String fieldName) {
        // 支持工单模型的的生产基本单元字段
        return fieldName.contains(FIELD_NAME) &&
                (modelName == null
                        || QueryConstants.ModelNames.WORK_ORDER.equals(modelName)
                );
    }

    @Override
    public ProcessResult process(QueryDTO.QueryCriteriaDTO criteria, List<QueryDTO.QueryCriteriaDTO> allFilters) {
        return process(criteria, allFilters, "workOrderId");
    }

    @Override
    public List<String> queryRelationNumbers(String workCenterType, List<Integer> unitIds) {
        return switch (WorkCenterTypeEnum.valueOf(workCenterType)) {
            case LINE -> queryWorkOrderNumbersByLineIds(unitIds);
            case DEVICE -> queryWorkOrderNumbersByDeviceIds(unitIds);
            case TEAM -> queryWorkOrderNumbersByTeamIds(unitIds);
        };
    }

    /**
     * 根据产线ID查询工单号
     */
    public List<String> queryWorkOrderNumbersByLineIds(List<Integer> lineIds) {
        return workOrderLineRelevanceService.lambdaQuery()
                .in(WorkOrderLineRelevanceEntity::getLineId, lineIds)
                .list().stream()
                .map(WorkOrderLineRelevanceEntity::getWorkOrderId).map(String::valueOf).collect(Collectors.toList());
    }

    /**
     * 根据设备ID查询工单号
     */
    public List<String> queryWorkOrderNumbersByDeviceIds(List<Integer> deviceIds) {
        return workOrderDeviceRelevanceService.lambdaQuery()
                .in(WorkOrderDeviceRelevanceEntity::getDeviceId, deviceIds)
                .list().stream()
                .map(WorkOrderDeviceRelevanceEntity::getWorkOrderId).map(String::valueOf).collect(Collectors.toList());
    }

    /**
     * 根据班组ID查询工单号
     */
    public List<String> queryWorkOrderNumbersByTeamIds(List<Integer> teamIds) {
        return workOrderTeamRelevanceService.lambdaQuery()
                .in(WorkOrderTeamRelevanceEntity::getTeamId, teamIds)
                .list().stream()
                .map(WorkOrderTeamRelevanceEntity::getWorkOrderId).map(String::valueOf).collect(Collectors.toList());
    }

}
