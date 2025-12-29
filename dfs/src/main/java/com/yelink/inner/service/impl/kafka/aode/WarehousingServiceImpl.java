package com.yelink.inner.service.impl.kafka.aode;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.common.CodeFactory;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.alarm.AlarmAddTypeEnum;
import com.yelink.dfs.constant.alarm.AlarmDataEnum;
import com.yelink.dfs.constant.alarm.AlarmRecoveryTypeEnum;
import com.yelink.dfs.constant.alarm.AlarmTypesEnum;
import com.yelink.dfs.entity.alarm.AlarmClassifyEntity;
import com.yelink.dfs.entity.alarm.AlarmDefinitionEntity;
import com.yelink.dfs.entity.alarm.AlarmEntity;
import com.yelink.dfs.entity.target.record.ReportLineEntity;
import com.yelink.dfs.manager.LightInterface;
import com.yelink.dfs.service.alarm.AlarmClassifyService;
import com.yelink.dfs.service.alarm.AlarmDefinitionService;
import com.yelink.dfs.service.alarm.AlarmService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.target.record.ReportLineService;
import com.yelink.dfscommon.api.dispatch.DispatchOutInterface;
import com.yelink.dfscommon.api.synchronize.SynchronizeInterface;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.ParserSensorDataUtil;
import com.yelink.inner.constant.aode.LightDTO;
import com.yelink.inner.data.access.JsonObjectEntity;
import com.yelink.inner.service.SensorDataByKafkaService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author huangxiaocheng
 * @Date 2021/9/14 14:13
 * 库存告警对接
 */
@Slf4j
@AllArgsConstructor
@Service("warehousing")
@ConditionalOnProperty(value = "factory", havingValue = "aode", matchIfMissing = true)
public class WarehousingServiceImpl implements SensorDataByKafkaService {
    /**
     * 库位用度警戒报警
     */
    private static final String OVER_THRESHOLD = "over_threshold";
    /**
     * 库位不可用报警
     */
    private static final String AVAILABLE_LOC = "available_loc";

    /**
     * 任务完成
     */
    private static final String TASK_NO = "task_no";
    private static final String TASK = "task";
    private static final String STATE = "state";
    @Autowired
    private AlarmDefinitionService alarmDefinitionService;
    @Autowired
    private CodeFactory codeFactory;
    @Autowired
    protected WorkPropertise workProperties;
    @Autowired
    private AlarmService alarmService;
    @Autowired
    private LightInterface lightInterface;
    @Autowired
    private DispatchOutInterface dispatchOutInterface;
    @Autowired
    private ReportLineService reportLineService;
    @Autowired
    private SynchronizeInterface synchronizeInterface;
    @Autowired
    private AlarmClassifyService alarmClassifyService;

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {
        this.occurData(jsonDataEntity);
    }


    @Override
    public void converterAlarm(JsonObjectEntity jsonDataEntity) {
        this.occurAlarm(jsonDataEntity);
    }


    /**
     * 库存告警处理
     *
     * @param jsonDataEntity
     * @author huangxiaocheng
     */
    private void occurAlarm(JsonObjectEntity jsonDataEntity) {
        JSONObject params = jsonDataEntity.getParams();
        Date now = new Date();
        LightDTO lightDTO = new LightDTO();
        for (Map.Entry<String, Object> stringObjectEntry : params.entrySet()) {
            //1.查询是否有此定义的告警描述
            AlarmDefinitionEntity alarmDefinitionEntity = alarmDefinitionService.getOneByAlarmDefinitionCode(stringObjectEntry.getKey());
            if (alarmDefinitionEntity == null) {
                log.info("未定义库存告警定义：" + stringObjectEntry.getKey());
                continue;
            }
            if ("true".equals(stringObjectEntry.getValue().toString()) || Double.parseDouble(stringObjectEntry.getValue().toString()) == Constant.KAFKA_COMMON_DEVICE_ALARM_OCCUR) {

                if (!CollectionUtils.isEmpty(this.getDefinitionAlarm(alarmDefinitionEntity.getAlarmDefinitionCode()))) {
                    continue;
                }
                //告警分类
                AlarmClassifyEntity classifyEntity = alarmClassifyService.getById(alarmDefinitionEntity.getAlarmClassifyId());
                //告警聚合码 告警分类 + 设备id + 告警描述转换成的字符串
                String aggregateCode = Constant.DEVICE_ALARM + ParserSensorDataUtil.ELFHash(alarmDefinitionEntity.getAlarmDefinitionCode());
                // 告警流水号
                String serialNumber = codeFactory.getOrderNumber(workProperties.getAlarmHeader());
                //判断告警流水是否重复
                judgeSerialNumberRepeat(serialNumber);
                AlarmEntity alarmEntity = AlarmEntity.builder()
                        .aggregateCode(aggregateCode)
                        .alarmCodeId(serialNumber)
                        .alarmDes(alarmDefinitionEntity.getAlarmDefinitionName())
                        .alarmTime(now)
                        .alarmReportTime(jsonDataEntity.getDate())
                        .alarmAddType(AlarmAddTypeEnum.AUTO.getCode())
                        .alarmClassifyId(alarmDefinitionEntity.getAlarmClassifyId())
                        .alarmClassifyCode(classifyEntity.getAlarmClassifyCode())
                        .alarmClassifyName(classifyEntity.getAlarmClassifyName())
                        .alarmDefinitionCode(alarmDefinitionEntity.getAlarmDefinitionCode())
                        .alarmLevel(alarmDefinitionEntity.getAlarmLevel())
                        .alarmLevelName(alarmDefinitionEntity.getAlarmLevelName())
                        .alarmReportPersonnel(AlarmDataEnum.SYSTEM_GENERATION.getCode())
                        .alarmType(AlarmTypesEnum.FAULT_ALARM.getCode())
                        .createTime(now)
                        .updateTime(now)
                        .build();
                alarmService.save(alarmEntity);
                //告警指示灯
                if (OVER_THRESHOLD.equals(stringObjectEntry.getKey())) {
                    //库位紧张
                    lightDTO = LightDTO.builder()
                            .ledR(1)
                            .build();
                } else if (AVAILABLE_LOC.equals(stringObjectEntry.getKey())) {
                    //库位不可用报警
                    lightDTO = LightDTO.builder()
                            .ledP(1)
                            .build();
                }
                lightInterface.controlTricolor(lightDTO);
            } else {
                //处理恢复告警
                List<AlarmEntity> list = this.getDefinitionAlarm(alarmDefinitionEntity.getAlarmDefinitionCode());
                for (AlarmEntity alarmEntity : list) {
                    alarmEntity.setAlarmType(AlarmTypesEnum.RECOVERY_ALARM.getCode());
                    alarmEntity.setAlarmUpdateTime(now);
                    alarmEntity.setAlarmRecoveryTime(now);
                    alarmEntity.setAlarmRecoveryType(AlarmRecoveryTypeEnum.AUTOMATIC_RECOVERY.getCode());
                    alarmService.updateById(alarmEntity);
                }
                //恢复告警指示灯
                if (OVER_THRESHOLD.equals(stringObjectEntry.getKey())) {
                    //库位紧张
                    lightDTO = LightDTO.builder()
                            .ledR(0)
                            .build();
                } else if (AVAILABLE_LOC.equals(stringObjectEntry.getKey())) {
                    //库位紧张
                    lightDTO = LightDTO.builder()
                            .ledP(0)
                            .build();
                }
                lightInterface.controlTricolor(lightDTO);
            }
        }

    }


    /**
     * 库存告警处理
     *
     * @param jsonDataEntity
     * @author huangxiaocheng
     */
    private void occurData(JsonObjectEntity jsonDataEntity) {
        JSONObject params = jsonDataEntity.getParams();
        for (Map.Entry<String, Object> stringObjectEntry : params.entrySet()) {
            //任务完成
            if (TASK.equals(stringObjectEntry.getKey())) {
                log.info("任务状态刷新" + stringObjectEntry.getValue());
                JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(stringObjectEntry.getValue()));
                Integer state = Integer.valueOf(jsonObject.get(STATE).toString());
                String taskId = jsonObject.get(TASK_NO).toString();
                completionTask(taskId, state);
                continue;
            }

        }

    }

    protected void judgeSerialNumberRepeat(String serialNumber) {
        //判断流水号是否重复
        LambdaQueryWrapper<AlarmEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AlarmEntity::getAlarmCodeId, serialNumber);
        AlarmEntity alarmEntity = alarmService.getOne(queryWrapper);
        if (alarmEntity != null) {
            throw new ResponseException(RespCodeEnum.ALARM_AGGREGATE_CODE_ID_ADD_REPEAT);
        }
    }


    /**
     * 获取相同告警定义的未恢复告警列表
     *
     * @param dfsAlarmDefinition
     * @return
     */
    private List<AlarmEntity> getDefinitionAlarm(String dfsAlarmDefinition) {
        LambdaQueryWrapper<AlarmEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(AlarmEntity::getAlarmDefinitionCode, dfsAlarmDefinition)
                .eq(AlarmEntity::getAlarmType, AlarmTypesEnum.FAULT_ALARM.getCode());
        return alarmService.list(lambdaQueryWrapper);
    }

    /**
     * 任务完成的操作
     */
    private void completionTask(String taskId, Integer state) {
        // 失败情况还未考虑
        ResponseData responseData = dispatchOutInterface.inputCompleted(taskId, state);
        Integer reportLineId = Integer.valueOf(responseData.getData().toString());
        //修改产线报工的入库状态
        ReportLineEntity reportLineEntity = reportLineService.getById(reportLineId);
        reportLineEntity.setStoreState(state);
        reportLineService.updateById(reportLineEntity);
    }

}



