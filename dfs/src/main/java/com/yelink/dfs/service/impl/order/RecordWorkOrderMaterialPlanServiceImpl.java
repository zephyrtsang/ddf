package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.order.RecordWorkOrderMaterialPlanEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.mapper.order.RecordWorkOrderMaterialPlanMapper;
import com.yelink.dfs.service.order.RecordWorkOrderMaterialPlanService;
import com.yelink.dfs.service.product.MaterialService;
import lombok.Synchronized;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * Service
 *
 * @author xiong
 * @Date 2021-08-26 15:14
 */
@Service
public class RecordWorkOrderMaterialPlanServiceImpl extends ServiceImpl<RecordWorkOrderMaterialPlanMapper, RecordWorkOrderMaterialPlanEntity> implements RecordWorkOrderMaterialPlanService {

    @Autowired
    private MaterialService materialService;

    /**
     * 修改计划数量对应得重量记录
     */
    @Async
    @Override
    @Synchronized
    public void updateMaterialPlan(WorkOrderEntity workOrderEntity) {

        QueryWrapper<RecordWorkOrderMaterialPlanEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(RecordWorkOrderMaterialPlanEntity::getWorkOrderNumber, workOrderEntity.getWorkOrderNumber())
                .eq(RecordWorkOrderMaterialPlanEntity::getMaterialCode, workOrderEntity.getMaterialCode());
        boolean remove = this.remove(queryWrapper);
        if (remove) {
            addMaterialPlan(workOrderEntity);
        }
    }

    /**
     * 保存计划数量对应得重量记录
     *
     * @param workOrderEntity
     */
    @Override
    public void addMaterialPlan(WorkOrderEntity workOrderEntity) {
        MaterialEntity materialEntity = materialService.lambdaQuery().select(MaterialEntity::getComp).eq(MaterialEntity::getCode,workOrderEntity.getMaterialCode()).one();
        RecordWorkOrderMaterialPlanEntity planEntity = RecordWorkOrderMaterialPlanEntity.builder()
                .workOrderNumber(workOrderEntity.getWorkOrderNumber())
                .materialCode(workOrderEntity.getMaterialCode())
                .planQuantity(workOrderEntity.getPlanQuantity())
                .unit(materialEntity != null ? materialEntity.getComp():null)
                .measurementQuantity(workOrderEntity.getMeasurementQuantity())
                .measurementUnit(workOrderEntity.getMeasurementUnit())
                .createTime(new Date())
                .build();
        this.save(planEntity);
    }
}
