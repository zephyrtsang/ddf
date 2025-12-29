package com.yelink.dfs.service.common.impl;

import com.alibaba.fastjson.JSON;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.alarm.AlarmDealStateEnum;
import com.yelink.dfs.constant.alarm.AlarmRecoveryTypeEnum;
import com.yelink.dfs.constant.alarm.AlarmTypesEnum;
import com.yelink.dfs.constant.device.DevicesStateEnum;
import com.yelink.dfs.constant.target.TargetConst;
import com.yelink.dfs.constant.target.TargetThresholdTriggerTypeEnum;
import com.yelink.dfs.entity.alarm.AlarmDefinitionEntity;
import com.yelink.dfs.entity.alarm.AlarmEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.order.WorkOrderProcedureRelationEntity;
import com.yelink.dfs.entity.product.ProcessParameterConfigEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.TargetStatusFormulaEntity;
import com.yelink.dfs.entity.target.TargetThresholdEntity;
import com.yelink.dfs.entity.target.dto.CallJudgeAlarmDTO;
import com.yelink.dfs.entity.target.wrapper.VmTargetWrapper;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.alarm.AlarmDefinitionService;
import com.yelink.dfs.service.alarm.AlarmNotificationService;
import com.yelink.dfs.service.alarm.AlarmService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.common.TargetThresholdCommonService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.order.OrderExecuteSeqService;
import com.yelink.dfs.service.order.WorkOrderProcedureRelationService;
import com.yelink.dfs.service.product.ProcessParameterConfigService;
import com.yelink.dfs.service.target.TargetStatusFormulaService;
import com.yelink.dfs.service.target.TargetThresholdService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.CommonUtils;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.MathUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Sets;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.support.atomic.RedisAtomicInteger;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.RestTemplate;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 公共处理方法
 *
 * @author zhuangweiqin
 */
@Slf4j
@Service
public class TargetThresholdCommonServiceImpl implements TargetThresholdCommonService {
    @Resource
    private ModelService modelService;
    @Resource
    private TargetThresholdService targetThresholdService;
    @Resource
    private AlarmNotificationService alarmNotificationService;
    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    @Resource
    private DictService dictService;
    @Resource
    private TargetStatusFormulaService targetStatusFormulaService;
    @Resource
    private RestTemplate restTemplate;
    @Resource
    private AlarmDefinitionService alarmDefinitionService;
    @Resource
    private MessagePushToKafkaService messagePushToKafkaService;
    @Resource
    private OrderExecuteSeqService orderExecuteSeqService;
    @Resource
    private ProcessParameterConfigService processParameterConfigService;
    @Resource
    private WorkOrderProcedureRelationService workOrderProcedureRelationService;

    private static final Set<String> ELECTRIC_TARGETS = Sets.newHashSet(TargetConst.IA, TargetConst.IB, TargetConst.IC, TargetConst.UA, TargetConst.UB, TargetConst.UC);

    @Override
    @Async
    public void judgeThreshold(TargetModelEntity targetModelEntity, Object value, Integer instanceId, String instanceCode) {
        // 如果指标模型为空，则直接返回(不同厂商的指标不同，指标模型表就可能不存在该对象)
        if (targetModelEntity == null) {
            return;
        }

        // 查询阈值设置表，查询指标所绑定实例的阈值
        TargetThresholdEntity entity = targetThresholdService.getModelThreshold(targetModelEntity.getModelId(),targetModelEntity.getTargetName(),instanceId);

        // 指标无进行阈值设置，直接返回
        if (entity == null) {
            log.debug("指标名：{} 未配置阈值.", targetModelEntity.getTargetCnname());
            return;
        }
        // 获取模型类型
        ModelEntity modelEntity = modelService.getModelById(targetModelEntity.getModelId());
        if (modelEntity == null) {
            return;
        }
        // 包装一层
        judgeThreshold(new VmTargetWrapper(targetModelEntity, entity, modelEntity, value, instanceId, instanceCode));
    }

    @Override
    public void judgeThreshold(VmTargetWrapper vm) {
        //告警聚合码
        String aggregateCode = vm.getAggregateCode();
        if (StringUtils.isEmpty(aggregateCode)) {
            log.warn("即将判断指标告警阈值, 但[告警聚合码]为空, detail: {}", vm);
            return;
        }
        if (thresholdAlarm(vm)) {
            dealFaultAlarm(vm);
        } else {
            delRecoveryAlarm(aggregateCode);
        }
    }

    /**
     * 阈值触发告警
     *
     * @return true告警; false恢复
     */
    private boolean thresholdAlarm(VmTargetWrapper vm) {
        TargetThresholdTriggerTypeEnum triggerType =  vm.getTargetThreshold().getTriggerType();
        switch (triggerType) {
            case CONSTANT:
                // 固定值判断
                return calConstant(vm);
            case INTERFACE:
                //调用接口判断
                return calExtraInterface(vm);
            case CRAFT_PROCEDURE:
                // 工艺工序参数判断
                return calCraftProcedure(vm);
            default:
                log.warn("配置出现错误, 阈值的触发类型为空");
                return false;
        }
    }

    private boolean calConstant(VmTargetWrapper vm) {
        TargetThresholdEntity threshold = vm.getTargetThreshold();
        String valueStr = String.valueOf(vm.getValue());
        if (!MathUtil.isNumberBy(valueStr)) {
            return false;
        }
        double value = Double.parseDouble(valueStr);
        // 指标阈值： 实际告警定义 = 阈值里面设置的
        vm.setActualAlarmDefinitionCode(threshold.getAlarmDefinitionCode());
        // 错误的指标, 直接恢复告警
        if (threshold.getLowerLimit() != null && threshold.getUpperLimit() != null && threshold.getLowerLimit() > threshold.getUpperLimit()) {
            return false;
        }
        // 超出阈值标识
        boolean overThreshold = (threshold.getLowerLimit() != null && value < threshold.getLowerLimit())
                || (threshold.getUpperLimit() != null && value > threshold.getUpperLimit());
        // 超出了需要判断特殊条件
        if (overThreshold) {
            // 1.指标为三相电流/三相电压，满足以下条件，不做阈值告警处理，进行恢复告警处理
            //      a.上报为0
            //      b.上报不为0，但是上报的值在停机的数值范围内
            if (ELECTRIC_TARGETS.contains(threshold.getTargetName())) {
                if (value == 0) {
                    return false;
                }
                List<TargetStatusFormulaEntity> stopTargetStatusFormulas = targetStatusFormulaService.getStatusFormulaEntityByIdAndStatus(DevicesStateEnum.STOP.getCode(), threshold.getModelId());
                if (!CollectionUtils.isEmpty(stopTargetStatusFormulas)) {
                    TargetStatusFormulaEntity targetStatusFormula = stopTargetStatusFormulas.get(0);
                    // 设置传入的值是否在该范围内
                    targetStatusFormulaService.setFlagInFormulaEntity(targetStatusFormula, Double.toString(value));
                    boolean isInTheScope = targetStatusFormula.getFlag();
                    if (isInTheScope) {
                        return false;
                    }
                }
            }
        }
        return overThreshold;
    }

    @Override
    public boolean calExtraInterface(VmTargetWrapper vm) {
        TargetThresholdEntity threshold = vm.getTargetThreshold();
        CallJudgeAlarmDTO callJudgeAlarmDTO = JSON.parseObject(JSON.toJSONString(threshold), CallJudgeAlarmDTO.class);
        callJudgeAlarmDTO.setValue(vm.getValue());
        callJudgeAlarmDTO.setInstanceCode(vm.getInstanceCode());

        String url = threshold.getExtraInterfaceUrl();
        if (StringUtils.isEmpty(url)) {
            return false;
        }
        //创建请求对象
        HttpHeaders httpHeaders = new HttpHeaders();
        HttpEntity<CallJudgeAlarmDTO> request = new HttpEntity<>(callJudgeAlarmDTO, httpHeaders);
        try {
            ResponseEntity<ResponseData> response = restTemplate.postForEntity(url, request, ResponseData.class);
            String alarmDefinitionCode = JacksonUtil.getResponseObject(response.getBody(), String.class);
            vm.setActualAlarmDefinitionCode(alarmDefinitionCode);
            // 不为空，说明需要告警
            return StringUtils.isNotEmpty(alarmDefinitionCode);
        } catch (Exception e) {
            log.error("获取附加接口信息异常, error:{}", e.getMessage());
            return false;
        }
    }

    private boolean calCraftProcedure(VmTargetWrapper vm) {
        String valueStr = String.valueOf(vm.getValue());
        if (!MathUtil.isNumberBy(valueStr)) {
            return false;
        }
        double value = Double.parseDouble(valueStr);
        ModelEntity model = vm.getModel();
        // 当前只有设备类型有
        if(!ModelEnum.DEVICE.getType().equals(model.getType())) {
            return false;
        }
        // 设备 -> 投产工单 -> 工艺 -> 工艺参数
        String workOrderNumber = orderExecuteSeqService.getCalOrderByDeviceId(vm.getInstanceId());
        if(workOrderNumber == null) {
            return false;
        }
        List<WorkOrderProcedureRelationEntity> procedureRelations = workOrderProcedureRelationService.lambdaQuery()
                .eq(WorkOrderProcedureRelationEntity::getWorkOrderNumber, workOrderNumber).list();
        // 工艺工序id
        List<Integer> craftProcedureIds = procedureRelations.stream().map(WorkOrderProcedureRelationEntity::getCraftProcedureId).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(craftProcedureIds)) {
            return false;
        }
        ProcessParameterConfigEntity parameterConfig = processParameterConfigService.lambdaQuery()
                .in(ProcessParameterConfigEntity::getCraftProcedureId, craftProcedureIds)
                .in(ProcessParameterConfigEntity::getDeviceModelId, model.getId())
                .last("limit 1")
                .one();
        if(parameterConfig == null) {
            return false;
        }
        vm.setActualAlarmDefinitionCode(vm.getTargetThreshold().getAlarmDefinitionCode());
        Double referenceUpper = parameterConfig.getReferenceUpper();
        Double referenceLower = parameterConfig.getReferenceLower();
        // 超出阈值标识
        return (referenceLower != null && value < referenceLower)
                || (referenceUpper != null && value > referenceUpper);
    }



    /**
     * 处理非正常阈值的指标告警
     */
    private void dealFaultAlarm(VmTargetWrapper vm) {
        ModelEntity modelEntity = vm.getModel();
        // 如超出阈值，则报警(状态不用做阈值判断)
        //插入一个key到redis中（处理告警上报的周期）
        String redisKey = CommonUtils.getAlarmKey(vm.getAggregateCode(), Constant.TEMP);
        //需要先判断缓存中是否已经有这个数据
        Object o = redisTemplate.opsForValue().get(redisKey);
        if (o == null) {
            redisTemplate.opsForValue().set(redisKey, 0);
            return;
        }
        AlarmService alarmService = SpringUtil.getBean(AlarmService.class);
        //告警周期
        Integer alarmCycle = dictService.getAlarmCycleByCode(AlarmTypesEnum.FAULT_ALARM.getCode(), Constant.ALARM_CYCLE_SETTING);
        if ((int) o < alarmCycle) {
            //给临时告警累加次数
            RedisAtomicInteger redisAtomicInteger = new RedisAtomicInteger(redisKey, Objects.requireNonNull(redisTemplate.getConnectionFactory()));
            redisAtomicInteger.getAndIncrement();
        } else {
            // 获取阈值设置里绑定的告警定义
            if (StringUtils.isBlank(vm.getActualAlarmDefinitionCode())) {
                log.warn("即将触发指标告警, 但[实际告警定义id]为空, detail: {}", vm);
                return;
            }
            AlarmDefinitionEntity alarmDefinitionEntity = alarmDefinitionService.getOneByAlarmDefinitionCode(vm.getActualAlarmDefinitionCode());
            if (alarmDefinitionEntity == null) {
                log.warn("即将触发指标告警, 但不存在告警定义: {}, detail: {}", vm.getActualAlarmDefinitionCode(), vm);
                return;
            }
            vm.setActualAlarmDefinition(alarmDefinitionEntity);
            // 产区
            if (modelEntity.getType().equals(ModelEnum.AREA.getType())) {
                alarmService.dealAreaAlarm(vm);
                redisTemplate.delete(redisKey);
            }
            // 车间
            else if (modelEntity.getType().equals(ModelEnum.GRID.getType())) {
                alarmService.dealGridAlarm(vm);
                redisTemplate.delete(redisKey);
            }
            // 产线
            else if (modelEntity.getType().equals(ModelEnum.LINE.getType())) {
                alarmService.dealLineAlarm(vm);
                redisTemplate.delete(redisKey);
            }
            // 工位
            else if (modelEntity.getType().equals(ModelEnum.FACILITY.getType())) {
                alarmService.dealFacilityAlarm(vm);
                redisTemplate.delete(redisKey);
            }
            // 设备
            else if (modelEntity.getType().equals(ModelEnum.DEVICE.getType())) {
                alarmService.dealDeviceAlarm(vm);
                redisTemplate.delete(redisKey);
            }
            // 工单
            else if (modelEntity.getType().equals(ModelEnum.WORK_ORDER.getType())) {
                alarmService.dealWorkOrderAlarm(vm);
                redisTemplate.delete(redisKey);
            }
            // 抽象化的模型： 如 销售订单指标
            else if (modelEntity.getType().equals(ModelEnum.SALE_ORDER_TARGET.getType())) {
                alarmService.dealAbstractModelAlarm(vm);
                redisTemplate.delete(redisKey);
            }
        }
    }
    @Override
    public boolean checkFaultAlarm(String aggregateCode) {
        //插入一个key到redis中（处理告警上报的周期）
        String redisKey = CommonUtils.getAlarmKey(aggregateCode, Constant.TEMP);
        //需要先判断缓存中是否已经有这个数据
        Object o = redisTemplate.opsForValue().get(redisKey);
        if (o == null) {
            redisTemplate.opsForValue().set(redisKey, 0);
            o = 0;
        }
        //告警周期
        Integer alarmCycle = dictService.getAlarmCycleByCode(AlarmTypesEnum.FAULT_ALARM.getCode(), Constant.ALARM_CYCLE_SETTING);
        if ((int) o < alarmCycle) {
            //给临时告警累加次数
            RedisAtomicInteger redisAtomicInteger = new RedisAtomicInteger(redisKey, Objects.requireNonNull(redisTemplate.getConnectionFactory()));
            redisAtomicInteger.getAndIncrement();
        } else {
            return true;
        }
        return false;
    }

    /**
     * 恢复告警
     */
    @Override
    public void delRecoveryAlarm(String aggregateCode) {
        Date now = new Date();
        //恢复阈值告警
        //找出redis中的key  看是否存在 存在则有告警并使其 对应的value自增1  value值等于三时 则将词条告警恢复 不存在则没有告警
        String alarmKey = CommonUtils.getAlarmKey(aggregateCode, Constant.REAL);
        Integer o = (Integer) redisTemplate.opsForValue().get(alarmKey);
        if (o == null) {
            return;
        }
        int num = o;
        //恢复告警周期
        Integer alarmCycle = dictService.getAlarmCycleByCode(AlarmTypesEnum.RECOVERY_ALARM.getCode(), Constant.ALARM_CYCLE_SETTING);
        if (num < alarmCycle) {
            RedisAtomicInteger redisAtomicInteger = new RedisAtomicInteger(alarmKey, Objects.requireNonNull(redisTemplate.getConnectionFactory()));
            redisAtomicInteger.getAndIncrement();
        } else {
            AlarmService alarmService = SpringUtil.getBean(AlarmService.class);
            //找到该条未恢复的告警信息并设置为恢复告警
            AlarmEntity alarmEntity = alarmService.getDetail(aggregateCode);
            if (alarmEntity != null) {
                alarmEntity.setAlarmType(AlarmTypesEnum.RECOVERY_ALARM.getCode());
                alarmEntity.setAlarmUpdateTime(now);
                alarmEntity.setAlarmRecoveryTime(now);
                alarmEntity.setAlarmRecoveryType(AlarmRecoveryTypeEnum.AUTOMATIC_RECOVERY.getCode());
                alarmEntity.setDealState(AlarmDealStateEnum.DEALED_ALARM.getStateCode());
                alarmService.updateById(alarmEntity);
                //删除缓存信息
                redisTemplate.delete(alarmKey);
                //通知处理人
                alarmNotificationService.pushNotice(alarmEntity);
                //发送kafka消息
                messagePushToKafkaService.pushNewMessage(alarmEntity, Constants.KAFKA_ALARM_TOPIC, KafkaMessageTypeEnum.ALARM_ORDER_UPDATE_MESSAGE);
            }
        }
    }


}
