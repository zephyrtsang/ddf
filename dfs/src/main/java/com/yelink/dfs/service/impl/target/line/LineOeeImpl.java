package com.yelink.dfs.service.impl.target.line;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.constant.target.TargetConst;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.record.RecordLineDayUnionEntity;
import com.yelink.dfs.entity.target.record.RecordLineEfficiencyEntity;
import com.yelink.dfs.entity.target.record.RecordLineOeeEntity;
import com.yelink.dfs.entity.target.record.RecordLinePerformanceEntity;
import com.yelink.dfs.entity.target.record.RecordLineTimeEfficiencyEntity;
import com.yelink.dfs.entity.target.record.RecordLineYieldEntity;
import com.yelink.dfs.entity.target.record.dto.LineOeeDTO;
import com.yelink.dfs.mapper.manufacture.ProductionLineMapper;
import com.yelink.dfs.mapper.model.ModelMapper;
import com.yelink.dfs.mapper.target.record.RecordLineEfficiencyMapper;
import com.yelink.dfs.mapper.target.record.RecordLineOeeMapper;
import com.yelink.dfs.mapper.target.record.RecordLinePerformanceMapper;
import com.yelink.dfs.mapper.target.record.RecordLineTimeEfficiencyMapper;
import com.yelink.dfs.mapper.target.record.RecordLineYieldMapper;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.common.TargetThresholdCommonService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.MathUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 产线指标处理
 * 所有的key都是model(大写)+target中缀+id
 *
 * @author zengzhengfu
 * @Date 2021-03-03 15:47
 */
@Slf4j
@AllArgsConstructor
@Service(MethodConst.LINE_OEE)
public class LineOeeImpl implements MethodService {

    private ProductionLineMapper productionLineMapper;
    private RecordLineEfficiencyMapper efficiencyMapper;
    private RecordLineYieldMapper yieldMapper;
    private RecordLinePerformanceMapper performanceMapper;
    private RecordLineOeeMapper oeeMapper;
    private RecordLineTimeEfficiencyMapper timeEfficiencyMapper;
    private ModelMapper modelMapper;
    private DictService dictService;
    private CommonService commonService;
    private TargetThresholdCommonService targetThresholdCommonService;
    private TargetModelService targetModelService;
    private WorkOrderService workOrderService;
    private MaterialService materialService;


    /**
     * @param targetModel
     */
    @Async
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deal(TargetModelEntity targetModel) {
        Date now = new Date();
        Date begin = dictService.getDayOutputBeginTime(now);
        LambdaQueryWrapper<ProductionLineEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(ProductionLineEntity::getIsCalOee, true);
        List<ProductionLineEntity> list = productionLineMapper.selectList(qw);
        List<LineOeeDTO> lineOees = commonService.getLineOee(list, new Date());
        if (CollectionUtils.isEmpty(lineOees)) {
            return;
        }
        Map<Integer, ProductionLineEntity> lineMap = list.stream().collect(Collectors.toMap(ProductionLineEntity::getProductionLineId, o -> o));
        for (LineOeeDTO oeeDTO : lineOees) {
            Integer lineId = oeeDTO.getLineId();
            String lineCode = lineMap.get(lineId).getProductionLineCode();
            Double count = oeeDTO.getCount();
            Double unqualified = oeeDTO.getUnqualified();
            Double oee = oeeDTO.getOee();
            Double capacity = oeeDTO.getCapacity();
            //查找产线的工单号
            LambdaQueryWrapper<WorkOrderEntity> orderWrapper = new LambdaQueryWrapper<>();
            orderWrapper.select(WorkOrderEntity::getWorkOrderNumber, WorkOrderEntity::getMaterialCode)
                    .eq(WorkOrderEntity::getLineId, lineId)
                    .notIn(WorkOrderEntity::getState, WorkOrderStateEnum.CLOSED.getCode(), WorkOrderStateEnum.CANCELED.getCode());
            List<WorkOrderEntity> orderEntities = workOrderService.list(orderWrapper);
            //获取计划量
            double planQuantity = oeeDTO.getPlanQuantity() == null ? 0 : oeeDTO.getPlanQuantity();
            //planQuantity不为null,方法会返回0
            double outputCompletionRate = planQuantity == 0 ? 0 : MathUtil.divideDouble(count, planQuantity, 2);
            //当天工作的小时数
            double workTimes = DateUtil.getTime(begin, now).doubleValue();
            double workHours = MathUtil.divideDouble(workTimes, 1000 * 60 * 60, 2);
            ModelEntity modelEntity = modelMapper.selectById(lineMap.get(lineId).getModelId());
            Double theoryEfficiency = commonService.getStandardCapacity(WorkCenterTypeEnum.LINE.getCode(), lineId, null);
            //当天工作效率=当天已加工数/当天实际产出产品的总时间
            double efficiency = workHours == 0 ? 0 : MathUtil.divideDouble(count, workHours, 3);
            //良品率=(已加工数量-不合格量）/已加工数量
            double yield = count == 0 ? 0 : MathUtil.divideDouble(count, (count + unqualified), 2);
            //性能利用率=当天工作效率/理论工作效率
            double performance = theoryEfficiency == null ? 0 : MathUtil.divideDouble(efficiency, theoryEfficiency, 2);
            //时间利用率(时间开动率)=运行时间/理论每天产线工作时长
            Integer theoryWorkingHours = modelEntity.getWorkingHours();
            double runRate = theoryWorkingHours == 0 ? 0 : MathUtil.divideDouble(workHours, theoryWorkingHours, 2);

            RecordLineEfficiencyEntity efficiencyEntity = RecordLineEfficiencyEntity.builder().lineId(lineId).efficiency(efficiency).time(now).build();
            efficiencyMapper.insert(efficiencyEntity);
            RecordLinePerformanceEntity performanceEntity = RecordLinePerformanceEntity.builder().lineId(lineId).performance(performance).time(now).build();
            performanceMapper.insert(performanceEntity);
            RecordLineYieldEntity yieldEntity = RecordLineYieldEntity.builder().lineId(lineId).yield(yield).time(now).build();
            yieldMapper.insert(yieldEntity);
            RecordLineTimeEfficiencyEntity timeEfficiencyEntity = RecordLineTimeEfficiencyEntity.builder().lineId(lineId).efficiency(runRate).time(now).build();
            timeEfficiencyMapper.insert(timeEfficiencyEntity);
            RecordLineOeeEntity oeeEntity = RecordLineOeeEntity.builder().lineId(lineId).oee(oee).time(now).build();
            oeeMapper.insert(oeeEntity);

            // 阈值判断
            LambdaQueryWrapper<TargetModelEntity> efficiencyWrapper = new LambdaQueryWrapper<>();
            efficiencyWrapper.eq(TargetModelEntity::getModelId, targetModel.getModelId())
                    .eq(TargetModelEntity::getTargetName, TargetConst.LINE_EFFICIENCY);
            TargetModelEntity efficiencyModelEntity = targetModelService.getOne(efficiencyWrapper);
            targetThresholdCommonService.judgeThreshold(efficiencyModelEntity, efficiencyEntity.getEfficiency(), lineId, lineCode);

            LambdaQueryWrapper<TargetModelEntity> performanceWrapper = new LambdaQueryWrapper<>();
            performanceWrapper.eq(TargetModelEntity::getModelId, targetModel.getModelId())
                    .eq(TargetModelEntity::getTargetName, TargetConst.LINE_PERFORMANCE);
            TargetModelEntity performanceModelEntity = targetModelService.getOne(performanceWrapper);
            targetThresholdCommonService.judgeThreshold(performanceModelEntity, performanceEntity.getPerformance(), lineId, lineCode);

            LambdaQueryWrapper<TargetModelEntity> yieldWrapper = new LambdaQueryWrapper<>();
            yieldWrapper.eq(TargetModelEntity::getModelId, targetModel.getModelId())
                    .eq(TargetModelEntity::getTargetName, TargetConst.LINE_YIELD);
            TargetModelEntity yieldModelEntity = targetModelService.getOne(yieldWrapper);
            targetThresholdCommonService.judgeThreshold(yieldModelEntity, yieldEntity.getYield(), lineId, lineCode);

            LambdaQueryWrapper<TargetModelEntity> timeEfficiencyWrapper = new LambdaQueryWrapper<>();
            timeEfficiencyWrapper.eq(TargetModelEntity::getModelId, targetModel.getModelId())
                    .eq(TargetModelEntity::getTargetName, TargetConst.LINE_TIME_EFFICIENCY);
            TargetModelEntity timeEfficiencyModelEntity = targetModelService.getOne(timeEfficiencyWrapper);
            targetThresholdCommonService.judgeThreshold(timeEfficiencyModelEntity, timeEfficiencyEntity.getEfficiency(), lineId, lineCode);

            LambdaQueryWrapper<TargetModelEntity> oeeWrapper = new LambdaQueryWrapper<>();
            oeeWrapper.eq(TargetModelEntity::getModelId, targetModel.getModelId())
                    .eq(TargetModelEntity::getTargetName, TargetConst.LINE_OEE);
            TargetModelEntity oeeModelEntity = targetModelService.getOne(oeeWrapper);
            targetThresholdCommonService.judgeThreshold(oeeModelEntity, oeeEntity.getOee(), lineId, lineCode);
            MaterialEntity materialEntity = null;
            if (!CollectionUtils.isEmpty(orderEntities)) {
                //查询物料信息
                materialEntity = materialService.getSimpleMaterialByCode(orderEntities.get(0).getMaterialCode());
            }
            if (Objects.isNull(materialEntity)) {
                materialEntity = MaterialEntity.builder().build();
            }

            //插入或更新产线每天记录
            RecordLineDayUnionEntity dayUnionEntity = RecordLineDayUnionEntity.builder()
                    .productionLineId(lineId)
                    .count(count)
                    .unqualified(unqualified)
                    .convertCount(oeeDTO.getConvertCount())
                    .capacity(capacity)
                    .timeEfficiency(runRate)
                    .performance(performance)
                    .yield(yield)
                    .oee(oee)
                    .outputCompletionRate(outputCompletionRate)
                    .planQuantity(planQuantity)
                    .convertPlanQuantity(oeeDTO.getConvertPlanQuantity())
                    .comp(materialEntity.getComp())
                    .unit(materialEntity.getUnit())
                    .productLineWorkTime(oeeDTO.getProductLineWorkTime())
                    .build();
            commonService.updateLineDayUnion(dayUnionEntity);
        }
    }
}
