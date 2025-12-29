package com.yelink.dfs.service.impl.target.line;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.entity.capacity.vo.CapacityVO;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.TargetThresholdEntity;
import com.yelink.dfs.entity.target.wrapper.VmTargetWrapper;
import com.yelink.dfs.entity.work.calendar.dto.WorkDurationDTO;
import com.yelink.dfs.service.capacity.CapacityService;
import com.yelink.dfs.service.common.TargetThresholdCommonService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.dfs.service.target.TargetThresholdService;
import com.yelink.dfs.service.work.calendar.WorkCalendarService;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 产线产能告警
 * 将产线下所有不能满足的工单进行告警
 * 公式： (计划完成时间-当前时间-休息时长)*标准产能 < (计划数量 – 完成数量)
 *
 * @author shiqidi
 */
@Slf4j
@AllArgsConstructor
@Service(MethodConst.LINE_CAPACITY_ALARM)
public class LineCapacityAlarmImpl implements MethodService {

    private ProductionLineService productionLineService;
    private WorkOrderService workOrderService;
    private WorkCalendarService workCalendarService;
    private CapacityService capacityService;
    private TargetThresholdCommonService targetThresholdCommonService;
    private TargetThresholdService targetThresholdService;

    @Async
    @Override
    public void deal(TargetModelEntity targetModel) {
        // 阈值告警
        List<TargetThresholdEntity> targetThresholdEntities = targetThresholdService.lambdaQuery().eq(TargetThresholdEntity::getTargetModelId, targetModel.getId()).list();
        if (CollectionUtils.isEmpty(targetThresholdEntities)) {
            return;
        }

        // 1 查model下的所有产线
        List<ProductionLineEntity> lineList = productionLineService.list(
                Wrappers.lambdaQuery(ProductionLineEntity.class).eq(ProductionLineEntity::getModelId, targetModel.getModelId())
        );
        if (CollectionUtils.isEmpty(lineList)) {
            log.info("【产能预警提示】 modelId:{}下没有产线", targetModel.getModelId());
            return;
        }
        log.info("【产能预警提示】 modelId:{}下共有{}条产线, 其对应<id, name>为{}",
                targetModel.getModelId(),
                lineList.size(),
                lineList.stream().collect(Collectors.toMap(ProductionLineEntity::getProductionLineId, ProductionLineEntity::getName)));
        // 2 分别查出产线下所有的工单
        List<Integer> stateList = Stream.of(WorkOrderStateEnum.RELEASED, WorkOrderStateEnum.INVESTMENT, WorkOrderStateEnum.HANG_UP)
                .map(WorkOrderStateEnum::getCode).collect(Collectors.toList());
        for (ProductionLineEntity line : lineList) {
            List<WorkOrderEntity> workOrderList = workOrderService.getWorkOrderByLineAndState(line.getProductionLineId(), stateList);
            if (CollectionUtils.isEmpty(workOrderList)) {
                log.info("【产能预警提示】 产线id:{}, 产线名:{} 下没有工单.", line.getProductionLineId(), line.getName());
                continue;
            }

            // 2.1 各个工单的值： 负荷时间 * 标准产能
            // 2.1.1 产能
            Map<String, CapacityVO> workOrderNumberCapacityMap = capacityService.getWorkOrderListCapacity(workOrderList);
            // 如果工单没有对应的产能，则不计算
            List<WorkOrderEntity> filterWorkOrderList = workOrderList.stream().filter(e -> {
                boolean needCheck = workOrderNumberCapacityMap.get(e.getWorkOrderNumber()) != null;
                if (!needCheck) {
                    log.warn("【产能预警提示】 产线id:{}, 产线名:{}, 工单id:{}, 工单名:{} 找不到对应的产能, 不进行预警.",
                            line.getProductionLineId(), line.getName(), e.getWorkOrderId(), e.getWorkOrderName());
                }
                return needCheck;
            }).collect(Collectors.toList());

            // 2.1.2 负荷时间 (计划完成时间-当前时间-休息时长)
            Date now = new Date();
            List<WorkDurationDTO> workDurationList = filterWorkOrderList.stream()
                    .map(e -> WorkDurationDTO.builder()
                            .id(e.getWorkOrderId())
                            .start(e.getStartDate().after(now) ? e.getStartDate() : now)
                            .end(e.getEndDate()).build())
                    .collect(Collectors.toList());
            Map<Integer, Double> workOrderIdDurationMap = workCalendarService.getWorkDurationUpInTimeRange(line.getProductionLineId(), ModelEnum.LINE.getType(), workDurationList);


            // 2.2 工单逐个排查
            for (WorkOrderEntity workOrder : filterWorkOrderList) {
                // 当前需要比较的值
                Integer workOrderId = workOrder.getWorkOrderId();
                String workOrderNumber = workOrder.getWorkOrderNumber();
                Double duration = workOrderIdDurationMap.get(workOrderId);
                CapacityVO capacity = workOrderNumberCapacityMap.get(workOrder.getWorkOrderNumber());
                Double value = duration * capacity.getCapacity();

                // 模拟一个阈值标准： 指标值 (计划数量 – 完成数量)
                // 剩余数量为产量的下限
                double lastNum = workOrder.getPlanQuantity() - workOrder.getFinishCount();
                // 找到阈值
                TargetThresholdEntity targetThreshold = targetThresholdService.lambdaQuery()
                        .eq(TargetThresholdEntity::getTargetModelId, targetModel.getId())
                        .eq(TargetThresholdEntity::getInstanceId, line.getProductionLineId())
                        .one();
                targetThreshold.setLowerLimit(lastNum);
                log.info("【产能预警分析】产线id:{}, 产线名:{}, 工单id:{}, 工单名:{} 的剩余负荷时间:{}, 产能:{}, 剩余数量:{}",
                        line.getProductionLineId(), line.getName(), workOrderId, workOrder.getWorkOrderName(), duration, capacity, lastNum);
                // 模拟一个模型，用于后续的方法选择
                ModelEntity model = ModelEntity.builder().type(ModelEnum.WORK_ORDER.getType()).build();
                // 模拟指标模型
                TargetModelEntity vmTargetModel = TargetModelEntity.builder()
                        // 用于 唯一聚合码生产， 这里直接用原本的id
                        .id(targetModel.getId())
                        .build();
                // 通过虚拟指标检测并报警
                VmTargetWrapper vm = new VmTargetWrapper(vmTargetModel, targetThreshold, model, value, workOrderId, workOrderNumber);
                vm.setAbnormalInformation(line.getName() + "产线" + Constant.BLANK + workOrder.getWorkOrderName() + "工单产能不足");
                targetThresholdCommonService.judgeThreshold(vm);
            }
        }
    }
}
