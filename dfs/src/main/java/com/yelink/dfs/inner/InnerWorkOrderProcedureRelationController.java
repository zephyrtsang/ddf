package com.yelink.dfs.inner;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.entity.order.WorkOrderProcedureRelationEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.service.order.WorkOrderProcedureRelationService;
import com.yelink.dfscommon.api.dfs.WorkOrderProcedureRelationInterface;
import com.yelink.dfscommon.entity.dfs.WorkOrderEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * @author sunwu
 * @Date 2022/9/1 20:50
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerWorkOrderProcedureRelationController implements WorkOrderProcedureRelationInterface {
    private final WorkOrderProcedureRelationService workOrderProcedureRelationService;

    @Override
    public ResponseData listWorkOrderProcedureRelationByCraftProcedureIds(List<Integer> craftProcedureIds) {
        List<WorkOrderProcedureRelationEntity> relationList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(craftProcedureIds)) {
            relationList = workOrderProcedureRelationService.lambdaQuery()
                    .in(WorkOrderProcedureRelationEntity::getCraftProcedureId, craftProcedureIds)
                    .list();
        }
        return ResponseData.success(relationList);
    }

    @Override
    public ResponseData listCraftProcedureByWorkOrderNumber(String workOrderNumber) {
        List<CraftProcedureEntity> list = workOrderProcedureRelationService.getCraftProcedureListByWorkOrderNumber(workOrderNumber);
        return ResponseData.success(list);
    }

    @Override
    public ResponseData getCraftProcedureName(Integer workOrderId, Integer craftProcedureId) {
        LambdaQueryWrapper<WorkOrderProcedureRelationEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WorkOrderProcedureRelationEntity::getWorkOrderId, workOrderId)
                .eq(WorkOrderProcedureRelationEntity::getCraftProcedureId, craftProcedureId)
                .last("limit 1");
        WorkOrderProcedureRelationEntity workOrderProcedureRelationEntity = workOrderProcedureRelationService.getOne(queryWrapper);
        return ResponseData.success(workOrderProcedureRelationEntity);
    }

    @Override
    public ResponseData insertWorkOrderProcedureRelation(WorkOrderEntity workOrderEntity) {
        workOrderProcedureRelationService.insertWorkOrderProcedureRelation(JacksonUtil.convertObject(workOrderEntity, com.yelink.dfs.entity.order.WorkOrderEntity.class));
        return ResponseData.success();
    }

    @Override
    public ResponseData getWorkOrderProcedureRelationEntities(String workOrderNumber) {
        List<WorkOrderProcedureRelationEntity> procedureRelations = workOrderProcedureRelationService.getWorkOrderProcedureRelationEntities(workOrderNumber);
        return ResponseData.success(procedureRelations);
    }


}
