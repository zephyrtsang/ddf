package com.yelink.dfs.service.weight;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfs.controller.weight.dto.WeightTargetPageDto;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.weight.WeightRecordEntity;
import com.yelink.dfs.entity.weight.WeightTargetEntity;
import com.yelink.dfs.entity.weight.WeightTargetExtendEntity;
import com.yelink.dfs.event.MaterialEntityUpdateEvent;
import com.yelink.dfs.mapper.weight.WeightTargetMapper;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.MathUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 称重记录统计
 * @author: shuang
 * @time: 2022/7/14
 */
@AllArgsConstructor
@Service
@Slf4j
public class WeightTargetServiceImpl extends ServiceImpl<WeightTargetMapper, WeightTargetEntity> implements WeightTargetService {

    private final MaterialService materialService;
    private final WorkOrderService workOrderService;


    /**
     * 物料信息变更事件
     *
     * @param materialEntityUpdateEvent
     */
    @EventListener
    public void listenerMaterialEntityUpdate(MaterialEntityUpdateEvent materialEntityUpdateEvent){
        MaterialEntity materialEntity = materialEntityUpdateEvent.getMaterialEntity();
        //损耗率修改时：当前物料对应的已生效未完成的工单称重统计数据进行相应的变更。
        List<String> workOrderNumberList= workOrderService.lambdaQuery()
                .select(WorkOrderEntity::getWorkOrderNumber)
                .eq(WorkOrderEntity::getMaterialCode,materialEntity.getCode())
                .between(WorkOrderEntity::getState,WorkOrderStateEnum.RELEASED.getCode(),WorkOrderStateEnum.FINISHED.getCode())
                .list().stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
        WeightTargetEntity weightTargetEntity;
        for(String workOrderNumber:workOrderNumberList){
            weightTargetEntity = this.lambdaQuery()
                    .select(WeightTargetEntity::getActualOutputRate)
                    .eq(WeightTargetEntity::getWorkOrderCode,workOrderNumber)
                    .one();
            if(weightTargetEntity == null){
                continue;
            }
            this.lambdaUpdate()
                    .set(WeightTargetEntity::getTheoryWasteRate,materialEntity.getLoseRate())
                    .set(WeightTargetEntity::getTheoryOutputRate,MathUtil.sub(1.0,materialEntity.getLoseRate()))
                    .set(WeightTargetEntity::getOutputComplianceRate,MathUtil.divideDouble(weightTargetEntity.getActualOutputRate(),MathUtil.sub(1.0,materialEntity.getLoseRate()),4))
                    .eq(WeightTargetEntity::getWorkOrderCode,workOrderNumber)
                    .update();
        }
    }

    @Override
    public Page<WeightTargetExtendEntity> pageBy(WeightTargetPageDto weightTargetPageDto) {
        return this.baseMapper.pageBy(new Page<>(weightTargetPageDto.getCurrent(), weightTargetPageDto.getSize()), weightTargetPageDto);
    }

    @Override
    public void calculationWeightTarget(WeightRecordEntity weightRecordEntity) {
        // 上料重量 = 上料记录重量之和
        // 产出重量 = 下料记录重量之和
        // 废料重量 = 废料录重量之和
        // 理论产出率 = 1-损耗率，
        // 实际产出率 = 产出重量/上料重量
        // 产出达标率 = 实际产出率/理论产出率
        // 理论废料率 = 损耗率
        // 实际废料率 = 废料重量/上料重量
        //1、查询是否存在历史统计数据
        WeightTargetEntity weightTargetEntity = this.lambdaQuery().eq(WeightTargetEntity::getWorkOrderCode, weightRecordEntity.getWorkOrderCode()).one();
        //1)、存在则计算统计数据并更新统计数据
        if (weightTargetEntity != null) {
            switch (weightRecordEntity.getWeightType()) {
                case FEEDING_TYPE:
                    weightTargetEntity.setFeedingWeightValue(MathUtil.add(weightTargetEntity.getFeedingWeightValue(), weightRecordEntity.getWeightValue()));
                    weightTargetEntity.setActualOutputRate(MathUtil.divideDouble(weightTargetEntity.getBlankWeightValue(), weightTargetEntity.getFeedingWeightValue(), 4));
                    weightTargetEntity.setOutputComplianceRate(MathUtil.divideDouble(weightTargetEntity.getActualOutputRate(), weightTargetEntity.getTheoryOutputRate(), 4));
                    weightTargetEntity.setActualWasteRate(MathUtil.divideDouble(weightTargetEntity.getWasteWeightValue(), weightTargetEntity.getFeedingWeightValue(), 4));
                    break;
                case BLANKING_TYPE:
                    weightTargetEntity.setBlankWeightValue(MathUtil.add(weightTargetEntity.getBlankWeightValue(), weightRecordEntity.getWeightValue()));
                    weightTargetEntity.setActualOutputRate(MathUtil.divideDouble(weightTargetEntity.getBlankWeightValue(), weightTargetEntity.getFeedingWeightValue(), 4));
                    weightTargetEntity.setOutputComplianceRate(MathUtil.divideDouble(weightTargetEntity.getActualOutputRate(), weightTargetEntity.getTheoryOutputRate(), 4));
                    break;
                case WASTE_TYPE:
                    weightTargetEntity.setWasteWeightValue(MathUtil.add(weightTargetEntity.getWasteWeightValue(), weightRecordEntity.getWeightValue()));
                    weightTargetEntity.setActualWasteRate(MathUtil.divideDouble(weightTargetEntity.getWasteWeightValue(), weightTargetEntity.getFeedingWeightValue(), 4));
                    break;
                default:
                    throw new ResponseException(RespCodeEnum.INCORRECT_PARAMETER);
            }
            this.updateById(weightTargetEntity);
            return;
        }
        //2)、不存在则新建统计数据
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(weightRecordEntity.getWorkOrderCode());
        MaterialEntity materialEntity = materialService.lambdaQuery()
                .select(MaterialEntity::getLoseRate)
                .eq(MaterialEntity::getCode, workOrderEntity.getMaterialCode())
                .one();
        //废料率需要取工单关联的产品的废料率
        //原因：这个方法是计算生产产品的所有投入、产出和废料、没有关心到具体某种子物料
        switch (weightRecordEntity.getWeightType()) {
            case FEEDING_TYPE:
                weightTargetEntity = WeightTargetEntity.builder()
                        .workOrderCode(weightRecordEntity.getWorkOrderCode())
                        .feedingWeightValue(weightRecordEntity.getWeightValue())
                        .blankWeightValue(0.0)
                        .wasteWeightValue(0.0)
                        .theoryOutputRate(MathUtil.sub(1.0, materialEntity.getLoseRate()))
                        .actualOutputRate(0.0)
                        .outputComplianceRate(0.0)
                        .theoryWasteRate(materialEntity.getLoseRate())
                        .actualWasteRate(0.0)
                        .build();
                break;
            case BLANKING_TYPE:
                weightTargetEntity = WeightTargetEntity.builder()
                        .workOrderCode(weightRecordEntity.getWorkOrderCode())
                        .feedingWeightValue(0.0)
                        .blankWeightValue(weightRecordEntity.getWeightValue())
                        .wasteWeightValue(0.0)
                        .theoryOutputRate(MathUtil.sub(1.0, materialEntity.getLoseRate()))
                        .actualOutputRate(0.0)
                        .outputComplianceRate(0.0)
                        .theoryWasteRate(materialEntity.getLoseRate())
                        .actualWasteRate(0.0)
                        .build();
                break;
            case WASTE_TYPE:
                weightTargetEntity = WeightTargetEntity.builder()
                        .workOrderCode(weightRecordEntity.getWorkOrderCode())
                        .feedingWeightValue(0.0)
                        .blankWeightValue(0.0)
                        .wasteWeightValue(weightRecordEntity.getWeightValue())
                        .theoryOutputRate(MathUtil.sub(1.0, materialEntity.getLoseRate()))
                        .actualOutputRate(0.0)
                        .outputComplianceRate(0.0)
                        .theoryWasteRate(materialEntity.getLoseRate())
                        .actualWasteRate(0.0)
                        .build();
                break;
            default:
                throw new ResponseException(RespCodeEnum.INCORRECT_PARAMETER);
        }
        this.save(weightTargetEntity);
    }

    @Override
    public WeightTargetExtendEntity workOrderTargetDetail(String workOrderCode) {
        WeightTargetExtendEntity weightTargetExtend = new WeightTargetExtendEntity();

        WeightTargetPageDto build = WeightTargetPageDto.builder().current(1).size(10).workOrderCode(workOrderCode).build();
        Page<WeightTargetExtendEntity> page = this.pageBy(build);
        if (!CollectionUtils.isEmpty(page.getRecords())) {
            weightTargetExtend = page.getRecords().get(0);
        } else {
            WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(workOrderCode);
            weightTargetExtend.setWorkOrderCode(workOrderCode);
            weightTargetExtend.setWorkOrderName(workOrder.getWorkOrderName());
            weightTargetExtend.setPlanStartTime(workOrder.getStartDate());
            weightTargetExtend.setPlanEndTime(workOrder.getEndDate());
            weightTargetExtend.setPlanQuantity(workOrder.getPlanQuantity());
            weightTargetExtend.setFinishCount(workOrder.getFinishCount());
            weightTargetExtend.setUnqualified(workOrder.getUnqualified());
        }
        return weightTargetExtend;
    }
}
