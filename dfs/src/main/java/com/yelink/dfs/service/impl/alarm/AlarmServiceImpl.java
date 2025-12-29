package com.yelink.dfs.service.impl.alarm;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.common.CodeFactory;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.constant.AppendixTypeEnum;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.alarm.AlarmAddTypeEnum;
import com.yelink.dfs.constant.alarm.AlarmClassifyDescEnum;
import com.yelink.dfs.constant.alarm.AlarmClassifyEnum;
import com.yelink.dfs.constant.alarm.AlarmDataEnum;
import com.yelink.dfs.constant.alarm.AlarmDealStateEnum;
import com.yelink.dfs.constant.alarm.AlarmRecoveryTypeEnum;
import com.yelink.dfs.constant.alarm.AlarmTypesEnum;
import com.yelink.dfs.constant.alarm.DefaultAlarmClassifyEnum;
import com.yelink.dfs.constant.alarm.DefaultAlarmDefinitionEnum;
import com.yelink.dfs.constant.alarm.ExceptionManagerEnum;
import com.yelink.dfs.constant.alarm.IotAlarmEnum;
import com.yelink.dfs.constant.alarm.SystemAlarmEnum;
import com.yelink.dfs.constant.device.DevicesStateEnum;
import com.yelink.dfs.constant.screen.ScreenShowTypeEnum;
import com.yelink.dfs.constant.target.OldTargetAlarmTypeEnum;
import com.yelink.dfs.constant.target.TargetAlarmLevelEnum;
import com.yelink.dfs.entity.alarm.AlarmClassifyEntity;
import com.yelink.dfs.entity.alarm.AlarmDefinitionEntity;
import com.yelink.dfs.entity.alarm.AlarmEntity;
import com.yelink.dfs.entity.alarm.dto.AlarmAddDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmAssignDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmCycleDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmDealDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmDetailDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmDetailNameDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmDetailTempDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmExcelDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmExcelHistoryDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmInsertDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmPageDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmUpdateDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmVo;
import com.yelink.dfs.entity.alarm.dto.ExceptionManagerDetailVO;
import com.yelink.dfs.entity.alarm.dto.ExceptionManagerListDTO;
import com.yelink.dfs.entity.alarm.dto.MaintenanceOrderDto;
import com.yelink.dfs.entity.alarm.dto.PadAddAlarmDTO;
import com.yelink.dfs.entity.alarm.dto.PadUpdateAlarmDTO;
import com.yelink.dfs.entity.alarm.dto.PadUpdateAlarmExtendDTO;
import com.yelink.dfs.entity.common.TableEntity;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.model.ModelSnapshot;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.ShowExtraNameDTO;
import com.yelink.dfs.entity.order.dto.WorkOrderWrapperDTO;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.vo.TargetAlarmVO;
import com.yelink.dfs.entity.target.wrapper.VmTargetWrapper;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.event.PerMinute;
import com.yelink.dfs.event.listener.PerMinuteListener;
import com.yelink.dfs.mapper.alarm.AlarmMapper;
import com.yelink.dfs.mapper.manufacture.ProductionLineMapper;
import com.yelink.dfs.mapper.model.AreaMapper;
import com.yelink.dfs.mapper.model.CompanyMapper;
import com.yelink.dfs.mapper.model.FacSensorMapper;
import com.yelink.dfs.mapper.model.FacilitiesMapper;
import com.yelink.dfs.mapper.model.GridMapper;
import com.yelink.dfs.mapper.sensor.SensorMapper;
import com.yelink.dfs.open.v1.alarm.dto.AlarmDTO;
import com.yelink.dfs.open.v1.alarm.dto.BatchRecoveryAlarmDTO;
import com.yelink.dfs.open.v1.alarm.dto.UpdateAlarmDTO;
import com.yelink.dfs.open.v2.alarm.dto.AlarmQueryDTO;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.alarm.AlarmAndEventExtendService;
import com.yelink.dfs.service.alarm.AlarmClassifyService;
import com.yelink.dfs.service.alarm.AlarmDefinitionService;
import com.yelink.dfs.service.alarm.AlarmNoticeService;
import com.yelink.dfs.service.alarm.AlarmNotificationService;
import com.yelink.dfs.service.alarm.AlarmRecordService;
import com.yelink.dfs.service.alarm.AlarmService;
import com.yelink.dfs.service.app.JingZhiService;
import com.yelink.dfs.service.common.AppendixService;
import com.yelink.dfs.service.common.RedisCallBackService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.notice.InfoNoticeConfigService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.sensor.SensorAlarmConfigService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.CommonUtil;
import com.yelink.dfs.utils.SqlUtil;
import com.yelink.dfscommon.api.maintain.MaintenanceInterface;
import com.yelink.dfscommon.cache.RedisCache;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.notice.NoticeTypeEnum;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.dto.AppMessageDataV2DTO;
import com.yelink.dfscommon.dto.dfs.NoticeConfigBuilder;
import com.yelink.dfscommon.entity.AppendixEntity;
import com.yelink.dfscommon.entity.AppendixInsertDTO;
import com.yelink.dfscommon.entity.CommonType;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.CommonUtils;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.MathUtil;
import com.yelink.dfscommon.utils.ParserSensorDataUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-03 10:59
 */
@Slf4j
@Service
public class AlarmServiceImpl extends ServiceImpl<AlarmMapper, AlarmEntity> implements AlarmService, PerMinuteListener {
    @Autowired
    protected SensorMapper sensorMapper;
    @Autowired
    protected AlarmRecordService alarmRecordService;
    @Autowired
    protected ModelService modelService;
    @Autowired
    protected ProductionLineMapper lineMapper;
    @Autowired
    protected AlarmNoticeService alarmNoticeService;
    @Autowired
    protected AlarmNotificationService alarmNotificationService;
    @Autowired
    private MaintenanceInterface maintenanceInterface;
    @Autowired
    protected FacSensorMapper facSensorMapper;
    @Autowired
    protected SensorAlarmConfigService sensorAlarmConfigService;
    @Autowired
    protected DeviceService deviceService;
    @Autowired
    protected CodeFactory codeFactory;
    @Autowired
    protected RedisTemplate redisTemplate;
    @Autowired
    protected AlarmDefinitionService alarmDefinitionService;
    @Autowired
    protected AlarmClassifyService alarmClassifyService;
    @Autowired
    protected WorkPropertise workProperties;
    @Autowired
    protected SysUserService sysUserService;
    @Autowired
    protected AlarmMapper alarmMapper;
    @Autowired
    protected GridMapper gridMapper;
    @Autowired
    protected CompanyMapper companyMapper;
    @Autowired
    protected AreaMapper areaMapper;
    @Autowired
    protected FacilitiesMapper facilitiesMapper;
    @Autowired
    private AlarmAndEventExtendService alarmAndEventExtendService;
    @Autowired
    private MessagePushToKafkaService messagePushToKafkaService;
    @Autowired
    private RedisCallBackService redisCallBackService;
    @Resource
    private UserAuthenService userAuthenService;
    @Autowired
    private AppendixService appendixService;
    @Autowired
    private WorkOrderService workOrderService;
    @Autowired
    private InfoNoticeConfigService infoNoticeConfigService;
    @Autowired
    private MaterialService materialService;
    @Autowired
    private JingZhiService jingZhiService;

    private static final String TABLE_NAME = "AlarmFile";
    private static final String SHEET_NAME = "AlarmSheet";


    /**
     * @param number  告警状态码(可筛选告警类型)
     * @param code    告警聚合码
     * @param state   处理状态
     * @param type    传感器类型
     * @param current
     * @param size
     * @return
     */
    @Override
    public Page<AlarmEntity> getList(String number, String code, String state, Integer type,
                                     Integer lineId, Integer fid, String modelType,
                                     Integer current, Integer size, String deviceCode, String alarmType) {
        QueryWrapper<AlarmEntity> wrapper = new QueryWrapper<>();
        LambdaQueryWrapper<AlarmEntity> lambda = wrapper.lambda();
        WrapperUtil.eq(lambda, AlarmEntity::getAlarmTypeNumber, number);
        WrapperUtil.eq(lambda, AlarmEntity::getAggregateCode, code);
        WrapperUtil.eq(lambda, AlarmEntity::getStype, type);
        WrapperUtil.eq(lambda, AlarmEntity::getDealState, state);
        WrapperUtil.eq(lambda, AlarmEntity::getProductionLineId, lineId);
        WrapperUtil.eq(lambda, AlarmEntity::getFid, fid);
        WrapperUtil.eq(lambda, AlarmEntity::getModelType, modelType);
        WrapperUtil.eq(lambda, AlarmEntity::getDeviceCode, deviceCode);
        WrapperUtil.eq(lambda, AlarmEntity::getAlarmType, alarmType);
        lambda.orderByAsc(AlarmEntity::getDealState)
                .orderByDesc(AlarmEntity::getAlarmId);

        // 分页查询
        Page<AlarmEntity> page;
        if (current == null || size == null) {
            List<AlarmEntity> list = this.list(wrapper);
            page = new Page<>(1, list.size(), list.size());
            page.setRecords(list);
        } else {
            // 分页查询
            page = this.page(new Page<>(current, size), wrapper);
        }
        // 获取累计时间、告警相关字段对应的名称
        this.setNameAndTimeByList(page.getRecords());
        return page;
    }

    @Override
    public void deal(AlarmEntity entity) {
        if (entity.getDealResult() == null) {
            throw new ParamException("处理结果不能为空");
        }
        entity.setDealState(AlarmDealStateEnum.DEALED_ALARM.getStateCode());
        this.updateById(entity);
    }

    /**
     * 新增/更新告警
     *
     * @param alarmEntity
     */
    private void aggregateAlarm(AlarmEntity alarmEntity) {
        //查询是否有已存在的告警
        AlarmEntity aggregateAlarm = getAlarmEntity(alarmEntity);
        //多模块考虑并发的问题只能插入一个主告警
        synchronized (this) {
            try {
                //构建告警信息
                if (StringUtils.isNotBlank(alarmEntity.getAlarmDetail())) {
                    //首先将json字符串转换为list
                    JSONArray alarmDetailList = JSON.parseArray(alarmEntity.getAlarmDetail());
                    //遍历list  构建告警信息
                    StringBuilder alarmInfo = new StringBuilder();
                    alarmDetailList.forEach(a -> {
                        Map<String, Object> map = JSON.parseObject(a.toString(), Map.class);
                        alarmInfo.append(map.get("name")).append(":").append(map.get("value")).append("\n");
                    });
                    alarmEntity.setAlarmInfo(alarmInfo.toString());
                }
            }catch(Exception e){
                log.error("alarmDetail json转换失败,alarmDetail:{}", alarmEntity.getAlarmDetail(), e);
            }
            if (aggregateAlarm != null) {
                //聚合更新 告警内容、告警变更时间
                aggregateAlarm.setAlarmUpdateTime(new Date());
                aggregateAlarm.setAlarmDes(alarmEntity.getAlarmDes());
                aggregateAlarm.setAlarmInfo(alarmEntity.getAlarmInfo());
                this.updateById(aggregateAlarm);
            } else {
                this.save(alarmEntity);
                // 删除掉当前的
                String reportRedisKey = CommonUtils.getAlarmKey(alarmEntity.getAggregateCode(), Constant.TEMP);
                redisTemplate.delete(reportRedisKey);
                //插入一个key到redis中 并设置一个过期时间  （便于后续恢复告警处理）
                String recoveryRedisKey = CommonUtils.getAlarmKey(alarmEntity.getAggregateCode(), Constant.REAL);
                Object o = redisTemplate.opsForValue().get(recoveryRedisKey);
                if (o == null) {
                    //获取该等级到下一等级的过期时间
                    int time = alarmNoticeService.getUpgradeDurationByLevelCode(alarmEntity.getAlarmLevel());
                    redisTemplate.opsForValue().set(recoveryRedisKey, 0, time, TimeUnit.SECONDS);
                    redisCallBackService.saveOrUpdateByKey(recoveryRedisKey, String.valueOf(0), time, TimeUnit.SECONDS);
                }
                //告警通知
                pushNewNotice(alarmEntity);
                //发送kafka消息
                messagePushToKafkaService.pushNewMessage(alarmEntity, Constants.KAFKA_ALARM_TOPIC, KafkaMessageTypeEnum.ALARM_ORDER_ADD_MESSAGE);
            }
        }
    }

    /**
     * 查询是否有已存在的告警
     *
     * @param alarmEntity
     * @return
     */
    protected AlarmEntity getAlarmEntity(AlarmEntity alarmEntity) {
        QueryWrapper<AlarmEntity> queryWrapper = new QueryWrapper<>();
        LambdaQueryWrapper<AlarmEntity> lambda = queryWrapper.lambda();
        lambda.eq(AlarmEntity::getAggregateCode, alarmEntity.getAggregateCode());
        lambda.eq(AlarmEntity::getAlarmType, AlarmTypesEnum.FAULT_ALARM.getCode());
        lambda.last("limit 1");
        return this.getOne(queryWrapper);
    }

    /**
     * 告警通知逻辑处理
     * 这个方法中后续可以加入告警规则的配置进行相应的告警
     *
     * @param alarmEntity
     */
    private void pushNewNotice(AlarmEntity alarmEntity) {
        try {
            if (SystemAlarmEnum.getByCode(alarmEntity.getAlarmTypeNumber()) != null) {
                alarmNoticeService.pushSystemNotice(alarmEntity);
            } else {
                alarmNotificationService.pushNotice(alarmEntity);
            }
        } catch (Exception e) {
            log.error("Push new notice is error", e);
        }
    }


    /**
     * 车间指标告警
     */
    @Async
    @Override
    public void dealGridAlarm(VmTargetWrapper vm) {
        ModelSnapshot fobSnapshot = modelService.getModel(ModelSnapshot.builder().gid(vm.getInstanceId()).build());
        dealAlarm(vm, fobSnapshot);
    }

    protected void judgeSerialNumberRepeat(String serialNumber) {
        //判断流水号是否重复
        LambdaQueryWrapper<AlarmEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AlarmEntity::getAlarmCodeId, serialNumber);
        AlarmEntity alarmEntity = this.getOne(queryWrapper);
        if (alarmEntity != null) {
            throw new ResponseException(RespCodeEnum.ALARM_AGGREGATE_CODE_ID_ADD_REPEAT);
        }
    }

    /**
     * 产线指标告警
     */
    @Async
    @Override
    public void dealLineAlarm(VmTargetWrapper vm) {
        ModelSnapshot fobSnapshot = modelService.getModel(ModelSnapshot.builder().productionLineId(vm.getInstanceId()).build());
        dealAlarm(vm, fobSnapshot);


    }

    /**
     * 厂区指标告警
     */
    @Async
    @Override
    public void dealAreaAlarm(VmTargetWrapper vm) {
        ModelSnapshot fobSnapshot = modelService.getModel(ModelSnapshot.builder().aid(vm.getInstanceId()).build());
        dealAlarm(vm, fobSnapshot);
    }

    /**
     * 工位指标告警
     */
    @Async
    @Override
    public void dealFacilityAlarm(VmTargetWrapper vm) {
        ModelSnapshot fobSnapshot = modelService.getModel(ModelSnapshot.builder().fid(vm.getInstanceId()).build());
        dealAlarm(vm, fobSnapshot);
    }

    /**
     * 设备指标告警
     */
    @Async
    @Override
    public void dealDeviceAlarm(VmTargetWrapper vm) {
        DeviceEntity device = deviceService.getById(vm.getInstanceId());
        ModelSnapshot fobSnapshot = ModelSnapshot.builder()
                .fid(device.getFid())
                .gid(device.getGid())
                .deviceId(device.getDeviceId())
                .deviceCode(device.getDeviceCode())
                .deviceName(device.getDeviceName())
                .devicePlace(device.getPlace())
                .deviceMagName(device.getMagName())
                .deviceMagNickName(device.getMagNickname())
                .deviceMagPhone(device.getMagPhone())
                .deviceModelId(device.getModelId())
                .build();
        fobSnapshot = modelService.getModel(fobSnapshot);

        dealAlarm(vm, fobSnapshot);
    }

    @Async
    @Override
    public void dealWorkOrderAlarm(VmTargetWrapper vm) {
        ModelSnapshot fobSnapshot = modelService.getModel(ModelSnapshot.builder().workOrderId(vm.getInstanceId()).build());
        dealAlarm(vm, fobSnapshot);
    }

    @Override
    public void dealAbstractModelAlarm(VmTargetWrapper vm) {
        ModelSnapshot fobSnapshot = modelService.getModel(ModelSnapshot.builder().cid(vm.getInstanceId()).build());
        dealAlarm(vm, fobSnapshot);
    }

    /**
     * 处理指标阈值上报的的告警
     */
    private void dealAlarm(VmTargetWrapper vm, ModelSnapshot fobSnapshot) {
        TargetModelEntity targetModelEntity = vm.getTargetModel();
        AlarmDefinitionEntity alarmDefinitionEntity = vm.getActualAlarmDefinition();
        if (alarmDefinitionEntity == null) {
            log.warn("实际告警定义未赋予, 无法进行告警. detail:{}", vm);
            return;
        }

        //告警分类详情
        String alarmDetail = alarmClassifyService.getAlarmClassifyDetail(alarmDefinitionEntity.getAlarmClassifyId(), fobSnapshot, vm.getAbnormalInformation());
        AlarmClassifyEntity classifyEntity = alarmClassifyService.getById(alarmDefinitionEntity.getAlarmClassifyId());
        // 告警流水号
        String serialNumber = codeFactory.getOrderNumber(workProperties.getAlarmHeader());
        //判断告警流水是否重复
        judgeSerialNumberRepeat(serialNumber);
        Date now = new Date();
        AlarmEntity alarmEntity = AlarmEntity.builder()
                .aggregateCode(vm.getAggregateCode())
                .alarmCodeId(serialNumber)
                .alarmDes(alarmDefinitionEntity.getAlarmDefinitionName())
                .alarmTime(now)
                .alarmReportTime(now)
                .alarmAddType(AlarmAddTypeEnum.AUTO.getCode())
                .alarmClassifyId(alarmDefinitionEntity.getAlarmClassifyId())
                .alarmClassifyCode(classifyEntity.getAlarmClassifyCode())
                .alarmClassifyName(classifyEntity.getAlarmClassifyName())
                .alarmDefinitionCode(alarmDefinitionEntity.getAlarmDefinitionCode())
                .alarmLevel(alarmDefinitionEntity.getAlarmLevel())
                .alarmLevelName(alarmDefinitionEntity.getAlarmLevelName())
                .alarmReportPersonnel(AlarmDataEnum.SYSTEM_GENERATION.getCode())
                .alarmDetail(alarmDetail)
                .alarmType(AlarmTypesEnum.FAULT_ALARM.getCode())
                .targetModelId(targetModelEntity.getId())
                .targetCnname(targetModelEntity.getTargetCnname())
                .targetName(targetModelEntity.getTargetName())
                .createTime(now)
                .updateTime(now)
                .abnormalInformation(vm.getAbnormalInformation())
                .build();
        copyModelSnapshotInfo(alarmEntity, fobSnapshot);
        //告警聚合判断
        aggregateAlarm(alarmEntity);
        // V1.12.1 推送消息到设备管理模块
        ModelEntity modelEntity = modelService.getById(fobSnapshot.getDeviceModelId());
        if (modelEntity != null) {
            alarmEntity.setDeviceTypeCode(modelEntity.getCode());
        }
        // 超出阈值的kafka消息
        messagePushToKafkaService.pushNewMessage(alarmEntity, Constants.KAFKA_METRICS_TOPIC, KafkaMessageTypeEnum.METRICS_DEVICE_MESSAGE);
    }


    /**
     * 处理设备自动上报的告警
     *
     * @param deviceEntity
     * @param alarmValue
     * @param alarmReportTime
     * @param eui
     * @param alarmDefinitionEntity
     */
    @Override
    public void dealDeviceAutoReportAlarm(DeviceEntity deviceEntity, String alarmValue, Date alarmReportTime, String eui, AlarmDefinitionEntity alarmDefinitionEntity) {
        //设备模型相关信息
        ModelSnapshot fobSnapshot = modelService.getModel(ModelSnapshot.builder().deviceId(deviceEntity.getDeviceId()).build());
        //告警分类详情
        String alarmDetail = alarmClassifyService.getAlarmClassifyDetail(alarmDefinitionEntity.getAlarmClassifyId(), fobSnapshot, alarmDefinitionEntity.getAbnormalInformation());
        AlarmClassifyEntity classifyEntity = alarmClassifyService.getById(alarmDefinitionEntity.getAlarmClassifyId());

        //告警聚合码 告警分类 + 设备id + 告警描述转换成的字符串
        String abnormalInformation = alarmDefinitionEntity.getAbnormalInformation();
        String elfHash = StringUtils.isNotBlank(abnormalInformation) ? abnormalInformation : alarmDefinitionEntity.getAlarmDefinitionCode();
        String aggregateCode = Constant.DEVICE_ALARM + deviceEntity.getDeviceId() + ParserSensorDataUtil.ELFHash(elfHash);
        // 告警流水号
        String serialNumber = codeFactory.getOrderNumber(workProperties.getAlarmHeader());
        //判断告警流水是否重复
        judgeSerialNumberRepeat(serialNumber);
        Date now = new Date();
        AlarmEntity alarmEntity = AlarmEntity.builder()
                .aggregateCode(aggregateCode)
                .alarmCodeId(serialNumber)
                .alarmDes(alarmDefinitionEntity.getAlarmDefinitionName())
                .alarmTime(deviceEntity.getAlarmTime() == null ? now : deviceEntity.getAlarmTime())
                .alarmReportTime(alarmReportTime == null ? now : alarmReportTime)
                .alarmAddType(AlarmAddTypeEnum.AUTO.getCode())
                .alarmClassifyId(alarmDefinitionEntity.getAlarmClassifyId())
                .alarmClassifyCode(classifyEntity.getAlarmClassifyCode())
                .alarmClassifyName(classifyEntity.getAlarmClassifyName())
                .alarmDefinitionCode(alarmDefinitionEntity.getAlarmDefinitionCode())
                .alarmLevel(alarmDefinitionEntity.getAlarmLevel())
                .alarmLevelName(alarmDefinitionEntity.getAlarmLevelName())
                .alarmReportPersonnel(AlarmDataEnum.SYSTEM_GENERATION.getCode())
                .alarmType(AlarmTypesEnum.FAULT_ALARM.getCode())
                .alarmDetail(alarmDetail)
                .eui(eui)
                .createTime(now)
                .updateTime(now)
                .build();
        copyModelSnapshotInfo(alarmEntity, fobSnapshot);
        // V1.12.1 推送消息到设备管理模块
        ModelEntity modelEntity = modelService.getById(deviceEntity.getModelId());
        if (modelEntity != null) {
            alarmEntity.setDeviceTypeCode(modelEntity.getCode());
        }
        //告警聚合判断
        aggregateAlarm(alarmEntity);
    }

    @Override
    public void dealDiskCapacityAlarm(String alarmValue) {
        //告警聚合码 由发生告警的类型字符串转为数字
        String aggregateCode = String.valueOf(ParserSensorDataUtil.ELFHash(SystemAlarmEnum.CAPACITY_ALARM.name()));
        // 告警流水号
        String serialNumber = codeFactory.getOrderNumber(workProperties.getAlarmHeader());
        //判断告警流水是否重复
        judgeSerialNumberRepeat(serialNumber);
        //查询告警类型码
        Date now = new Date();
        AlarmEntity alarmEntity = AlarmEntity.builder()
                .aggregateCode(aggregateCode)
                .alarmCodeId(serialNumber)
                .alarmValue(alarmValue)
                .alarmDes(SystemAlarmEnum.CAPACITY_ALARM.getDes())
                .alarmTime(now).alarmReportTime(now)
                .alarmTypeNumber(SystemAlarmEnum.CAPACITY_ALARM.getCode())
                .alarmTypeName(SystemAlarmEnum.CAPACITY_ALARM.getName())
                .dealState(AlarmDealStateEnum.NOT_DEAL_ALARM.getStateCode())
                .updateTime(now).createTime(now)
                .alarmLevel(TargetAlarmLevelEnum.COMMONLY_ALARM.getLevelCode())
                .alarmLevelName(TargetAlarmLevelEnum.COMMONLY_ALARM.getLevelName())
                .build();
        //1、告警聚合判断
        aggregateAlarm(alarmEntity);
    }

    /**
     * 处理指定描述告警
     *
     * @param alarmDes
     */
    @Override
    public void dealDesAlarm(String alarmDes, OldTargetAlarmTypeEnum oldTargetAlarmTypeEnum, ModelSnapshot fobSnapshot) {

        //告警聚合码 由发生告警的类型字符串转为数字
        String aggregateCode = String.valueOf(ParserSensorDataUtil.ELFHash(oldTargetAlarmTypeEnum.name()));
        // 告警流水号
        String serialNumber = codeFactory.getOrderNumber(workProperties.getAlarmHeader());
        //判断告警流水是否重复
        judgeSerialNumberRepeat(serialNumber);
        //查询告警类型码
        Date now = new Date();
        AlarmEntity alarmEntity = AlarmEntity.builder()
                .aggregateCode(aggregateCode)
                .alarmCodeId(serialNumber)
                .alarmValue(null)
                .alarmDes(alarmDes)
                .alarmType(AlarmTypesEnum.FAULT_ALARM.getCode())
                .alarmTime(now).alarmReportTime(now)
                .alarmTypeNumber(oldTargetAlarmTypeEnum.getTypeCode())
                .alarmTypeName(oldTargetAlarmTypeEnum.getTypeName())
                .dealState(AlarmDealStateEnum.NOT_DEAL_ALARM.getStateCode())
                .updateTime(now).createTime(now)
                .alarmLevel(TargetAlarmLevelEnum.COMMONLY_ALARM.getLevelCode())
                .alarmLevelName(TargetAlarmLevelEnum.COMMONLY_ALARM.getLevelName())
                .alarmClassifyId(1)
                .alarmClassifyCode(AlarmClassifyEnum.EQUIPMENT_ALARM.getCode())
                .alarmClassifyName(AlarmClassifyEnum.EQUIPMENT_ALARM.getCode())
                .build();
        copyModelSnapshotInfo(alarmEntity, fobSnapshot);
        //1、告警聚合判断
        aggregateAlarm(alarmEntity);
    }

    @Override
    public Page<AlarmEntity> getFaultAlarmList(String reportStartTime, String reportEndTime, String alarmDefinitionCode,
                                               String alarmCodeId, String alarmDes, Integer deviceId, Integer currentPage,
                                               Integer size, Boolean isAlarmInProgress) {
        LambdaQueryWrapper<AlarmEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNotNull(AlarmEntity::getDeviceId);
        WrapperUtil.eq(wrapper, AlarmEntity::getDeviceId, deviceId);
        if (StringUtils.isNotBlank(alarmDefinitionCode)) {
            wrapper.eq(AlarmEntity::getAlarmDefinitionCode, alarmDefinitionCode);
        }
        WrapperUtil.like(wrapper, AlarmEntity::getAlarmCodeId, alarmCodeId);
        WrapperUtil.like(wrapper, AlarmEntity::getAlarmDes, alarmDes);
        if (StringUtils.isNotBlank(reportStartTime) && StringUtils.isNotBlank(reportEndTime)) {
            wrapper.between(AlarmEntity::getAlarmReportTime, reportStartTime, reportEndTime);
        }
        wrapper.orderByAsc(AlarmEntity::getDealState).orderByDesc(AlarmEntity::getAlarmId);
        if (isAlarmInProgress) {
            wrapper.isNull(AlarmEntity::getAlarmRecoveryTime);
        }
        // 分页查询
        Page<AlarmEntity> page;
        if (currentPage == null || size == null) {
            //查询前30条告警
            wrapper.last("limit 30");
            List<AlarmEntity> list = this.list(wrapper);
            page = new Page<>(1, list.size(), list.size());
            // 获取处理状态名称
            page.setRecords(list);
        } else {
            // 分页查询
            page = this.page(new Page<>(currentPage, size), wrapper);
        }
        // 获取累计时间、告警相关字段对应的名称
        List<AlarmEntity> records = page.getRecords();
        showStateAndName(records);
        return page;
    }

    @Override
    public void dealKafkaAlarm(String alarmValue, DeviceEntity deviceEntity) {
        //设备模型相关信息
        ModelSnapshot fobSnapshot = modelService.getModel(ModelSnapshot.builder().deviceId(deviceEntity.getDeviceId()).build());
        //告警聚合码 由发生告警的类型字符串转为数字
        String aggregateCode = String.valueOf(ParserSensorDataUtil.ELFHash(deviceEntity.getAlarmDesc()));
        // 告警流水号
        String serialNumber = codeFactory.getOrderNumber(workProperties.getAlarmHeader());
        //判断告警流水是否重复
        judgeSerialNumberRepeat(serialNumber);
        //查询告警类型码
        Date now = new Date();
        AlarmEntity alarmEntity = AlarmEntity.builder()
                .aggregateCode(aggregateCode)
                .alarmCodeId(serialNumber)
                .alarmValue(alarmValue)
                .alarmDes(IotAlarmEnum.DOCKING_ALARM.getDes())
                .alarmTime(now).alarmReportTime(now)
                .alarmTypeNumber(OldTargetAlarmTypeEnum.MANUFACTURE_ALARM.getTypeCode())
                .alarmTypeName(OldTargetAlarmTypeEnum.MANUFACTURE_ALARM.getTypeName())
                .dealState(AlarmDealStateEnum.NOT_DEAL_ALARM.getStateCode())
                .updateTime(now).createTime(now)
                .alarmLevel(TargetAlarmLevelEnum.COMMONLY_ALARM.getLevelCode())
                .alarmLevelName(TargetAlarmLevelEnum.COMMONLY_ALARM.getLevelName())
                .deviceId(deviceEntity.getDeviceId())
                .deviceCode(deviceEntity.getDeviceCode())
                .deviceMagName(deviceEntity.getMagName())
                .deviceMagNickName(deviceEntity.getMagNickname())
                .deviceMagPhone(deviceEntity.getMagPhone())
                .devicePlace(deviceEntity.getPlace())
                .deviceName(deviceEntity.getDeviceName())
                .build();
        copyModelSnapshotInfo(alarmEntity, fobSnapshot);
        //1、告警聚合判断
        aggregateAlarm(alarmEntity);
    }


    @Override
    public Page<AlarmEntity> listByPage(AlarmPageDTO dto) {
        // 转换
        dto.setCurrent(dto.getCurrentPage());
        dto.setSize(dto.getPageSize());
        dto.setCurrentPage(null);
        dto.setPageSize(null);
        Page<AlarmEntity> page = dto.limitPage(AlarmEntity.class);
        // 先查工单
        List<String> workOrderNumbers = null;
        if (!StringUtils.isEmpty(dto.getWorkCenterIds()) || !StringUtils.isEmpty(dto.getProcedureIds())
                || !StringUtils.isEmpty(dto.getTeamIds()) || !StringUtils.isEmpty(dto.getProductOrderNumber())
        ) {
            LambdaQueryWrapper<WorkOrderEntity> workOrderWrapper = new LambdaQueryWrapper<>();
            workOrderService.buildWrapper(workOrderWrapper, WorkOrderWrapperDTO.builder()
                    .workCenterIds(dto.getWorkCenterIds())
                    .procedureIds(dto.getProcedureIds())
                    .teamIds(dto.getTeamIds())
                    .productOrderNumber(dto.getProductOrderNumber())
                    .build()
            );
            List<WorkOrderEntity> workOrderEntities = workOrderService.list(workOrderWrapper);
            if (CollectionUtils.isEmpty(workOrderEntities)) {
                return page;
            }
            workOrderNumbers = workOrderEntities.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
        }
        // 入参转换
        List<Integer> lineIds = WorkOrderWrapperDTO.parseIdToList(dto.getLineIds());
        List<Integer> deviceIds = WorkOrderWrapperDTO.parseIdToList(dto.getDeviceIds());
        LambdaQueryWrapper<AlarmEntity> lambda = new LambdaQueryWrapper<>();
        lambda.in(!CollectionUtils.isEmpty(dto.getAlarmClassifyName()), AlarmEntity::getAlarmClassifyId, dto.getAlarmClassifyName());
        lambda.in(!CollectionUtils.isEmpty(dto.getAlarmLevelName()), AlarmEntity::getAlarmLevel, dto.getAlarmLevelName());
        lambda.in(!CollectionUtils.isEmpty(dto.getDealNickName()), AlarmEntity::getDealName, dto.getDealNickName());
        lambda.in(!CollectionUtils.isEmpty(dto.getAlarmReportPersonnelNickName()), AlarmEntity::getAlarmReportPersonnel, dto.getAlarmReportPersonnelNickName());
        lambda.in(!CollectionUtils.isEmpty(dto.getAlarmDefinitionCode()), AlarmEntity::getAlarmDefinitionCode, dto.getAlarmDefinitionCode());
        lambda.in(!CollectionUtils.isEmpty(dto.getDealState()), AlarmEntity::getDealState, dto.getDealState());
        lambda.in(!CollectionUtils.isEmpty(dto.getAlarmRecoveryTypeName()), AlarmEntity::getAlarmRecoveryType, dto.getAlarmRecoveryTypeName());
        lambda.in(!CollectionUtils.isEmpty(workOrderNumbers), AlarmEntity::getWorkOrderNumber, workOrderNumbers);
        lambda.in(!CollectionUtils.isEmpty(lineIds), AlarmEntity::getProductionLineId, lineIds);
        lambda.in(!CollectionUtils.isEmpty(deviceIds), AlarmEntity::getDeviceId, deviceIds);
        WrapperUtil.like(lambda, AlarmEntity::getAlarmCodeId, dto.getAlarmCodeId());
        WrapperUtil.eq(lambda, AlarmEntity::getDeviceCode, dto.getDeviceCode());
        WrapperUtil.eq(lambda, AlarmEntity::getAlarmType, dto.getAlarmType());
        WrapperUtil.eq(lambda, AlarmEntity::getWorkOrderNumber, dto.getWorkOrderNumber());
        WrapperUtil.eq(lambda, AlarmEntity::getAlarmClassifyCode, dto.getAlarmClassifyCode());
        WrapperUtil.eq(lambda, AlarmEntity::getAlarmExtendFieldFour, dto.getAlarmExtendFieldFour());
        if (StringUtils.isNotEmpty(dto.getAlarmReportStartTime()) && StringUtils.isNotBlank(dto.getAlarmReportEndTime())) {
            lambda.between(AlarmEntity::getAlarmReportTime, dto.getAlarmReportStartTime(), dto.getAlarmReportEndTime());
        }
        if (StringUtils.isNotEmpty(dto.getAlarmRecoveryStartTime()) && StringUtils.isNotBlank(dto.getAlarmRecoveryEndTime())) {
            lambda.between(AlarmEntity::getAlarmRecoveryTime, dto.getAlarmRecoveryStartTime(), dto.getAlarmRecoveryEndTime());
        }
        if(StringUtils.isNotBlank(dto.getDetailName())) {
            lambda.apply(
                    "JSON_CONTAINS(alarm_detail, JSON_OBJECT('name', {0}), '$')",
                    dto.getDetailName()
            );
        }
        if(StringUtils.isNotBlank(dto.getDetailKey())) {
            lambda.apply(
                    "JSON_SEARCH(alarm_detail, 'all', {0}, NULL, '$[*].value') IS NOT NULL ",
                    "%" + dto.getDetailKey() + "%"
            );
        }
        lambda.orderByDesc(AlarmEntity::getAlarmReportTime)
                .orderByDesc(AlarmEntity::getAlarmId);
        this.page(page, lambda);
        //前端展示
        showStateAndName(page.getRecords());
        getMaintainOrder(page.getRecords());
        // 获取json里的备注信息
        setRemark(page.getRecords());
        setWorkOrderInfo(page.getRecords());
        return page;
    }

    private void setWorkOrderInfo(List<AlarmEntity> records) {
        Set<String> workOrderNumbers = records.stream().map(AlarmEntity::getWorkOrderNumber).collect(Collectors.toSet());
        if (CollectionUtils.isEmpty(workOrderNumbers)) {
            return;
        }
        List<WorkOrderEntity> workOrders = workOrderService.lambdaQuery().in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers).list();
        workOrderService.showWorkOrdersExtraName(workOrders, ShowExtraNameDTO.builder().team(true).procedure(true).build());
        // 按工单分
        Map<String, WorkOrderEntity> workOrderNumberMap = workOrders.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, Function.identity()));
        for (AlarmEntity record : records) {
            WorkOrderEntity workOrder = workOrderNumberMap.get(record.getWorkOrderNumber());
            if (workOrder == null) {
                continue;
            }
            record.setProductOrderNumber(workOrder.getProductOrderNumber());
            // id + 名称的
            record.setWorkCenterId(workOrder.getWorkCenterId());
            record.setWorkCenterName(workOrder.getWorkCenterName());
            record.setTeamId(workOrder.getTeamsIdStr());
            record.setTeamName(workOrder.getTeamsNameStr());
            record.setProcedureName(workOrder.getProcedureName());
        }
    }

    /**
     * 获取json里的备注信息
     */
    private void setRemark(List<AlarmEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return;
        }
        for (AlarmEntity entity : records) {
            String detail = entity.getAlarmDetail();
            if (StringUtils.isBlank(detail)) {
                continue;
            }
            List<AlarmDetailDTO> classifyDescArray = JSON.parseArray(detail, AlarmDetailDTO.class);
            Map<String, String> map = classifyDescArray.stream().filter(o -> StringUtils.isNotBlank(o.getValue()))
                    .collect(Collectors.toMap(AlarmDetailDTO::getEname, AlarmDetailDTO::getValue, (v1, v2) -> v1));
            if (map.containsKey(AlarmClassifyDescEnum.REMARK.getEname())) {
                entity.setRemark(map.get(AlarmClassifyDescEnum.REMARK.getEname()));
            }
        }
    }

    @Override
    public List<String> getAlarmId() {
        List<AlarmEntity> list = this.list();
        List<String> strings = new ArrayList<>();
        for (AlarmEntity alarmEntity : list) {
            String alarmDefinitionCode = alarmEntity.getAlarmDefinitionCode();
            strings.add(alarmDefinitionCode);
        }
        return strings;
    }

    @Override
    public void exportAlarmList(String alarmType, String[] alarmCodeId, HttpServletResponse response) throws IOException {
        List<String> alarmCodes = Arrays.asList(alarmCodeId);
        if (CollectionUtils.isEmpty(alarmCodes)) {
            EasyExcelUtil.export(response, TABLE_NAME, SHEET_NAME, new ArrayList<>(), AlarmExcelDTO.class);
            return;
        }
        LambdaQueryWrapper<AlarmEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(AlarmEntity::getAlarmCodeId, alarmCodes);
        List<AlarmEntity> list = this.list(wrapper);
        showStateAndNameByList(list);
        List<AlarmExcelDTO> alarmExcelDTOList = JSON.parseArray(JSON.toJSONString(list), AlarmExcelDTO.class);
        if (alarmExcelDTOList.size() > Constant.FIFTY_THOUSAND) {
            throw new ResponseException(RespCodeEnum.NOT_EXPORT_NUMBER_OVER_LIMIT);
        }
        EasyExcelUtil.export(response, TABLE_NAME, SHEET_NAME, alarmExcelDTOList, AlarmExcelDTO.class);
    }

    @Override
    public void exportAlarmLists(HttpServletResponse response, AlarmPageDTO dto) throws IOException {
        Page<AlarmEntity> alarmEntityPage = listByPage(dto);
        List<AlarmEntity> entityList = alarmEntityPage.getRecords();
        showStateAndNameByList(entityList);
        List<AlarmExcelHistoryDTO> alarmExcelHistoryDTOList = JSON.parseArray(JSON.toJSONString(entityList), AlarmExcelHistoryDTO.class);
        int size = alarmExcelHistoryDTOList.size();
        if (size > Constant.FIFTY_THOUSAND) {
            throw new ResponseException(RespCodeEnum.NOT_EXPORT_NUMBER_OVER_LIMIT);
        }
        EasyExcelUtil.export(response, TABLE_NAME, SHEET_NAME, alarmExcelHistoryDTOList, AlarmExcelHistoryDTO.class);

    }


    @Override
    public AlarmEntity updateByAlarmId(AlarmEntity alarmEntity) {
        LambdaUpdateWrapper<AlarmEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(AlarmEntity::getAlarmId, alarmEntity.getAlarmId())
                .set(AlarmEntity::getDealName, alarmEntity.getDealNickName());
        update(updateWrapper);
        //发送kafka消息
        messagePushToKafkaService.pushNewMessage(alarmEntity, Constants.KAFKA_ALARM_TOPIC, KafkaMessageTypeEnum.ALARM_ORDER_UPDATE_MESSAGE);
        return alarmEntity;
    }

    @Override
    public void showStateAndName(Collection<AlarmEntity> entities) {
        if (CollectionUtils.isEmpty(entities)) {
            return;
        }
        // 用户
        List<SysUserEntity> sysUserEntities = sysUserService.selectList();
        Map<String, String> nickNames = sysUserEntities.stream().collect(Collectors.toMap(SysUserEntity::getUsername, SysUserEntity::getNickname));
        // alarm定义
        Set<String> definitionCodes = entities.stream().map(AlarmEntity::getAlarmDefinitionCode).collect(Collectors.toSet());
        List<AlarmDefinitionEntity> alarmDefinitionEntities = CollectionUtils.isEmpty(definitionCodes) ?
                Collections.emptyList() : alarmDefinitionService.lambdaQuery().in(AlarmDefinitionEntity::getAlarmDefinitionCode, definitionCodes).list();
        Map<String, AlarmDefinitionEntity> alarmDefinitionMap = alarmDefinitionEntities.stream().collect(Collectors.toMap(AlarmDefinitionEntity::getAlarmDefinitionCode, Function.identity()));
        for (AlarmEntity entity : entities) {
            entity.setDealStateName(AlarmDealStateEnum.getNameByCode(entity.getDealState()));
            //告警分类
            entity.setAlarmDefinitionEntity(alarmDefinitionMap.get(entity.getAlarmDefinitionCode()));
            //告警恢复类型
            entity.setAlarmRecoveryTypeName(entity.getAlarmRecoveryType() == null ? null : AlarmRecoveryTypeEnum.getNameByCode(entity.getAlarmRecoveryType()));
            //告警处理人
            entity.setDealNickName(nickNames.get(entity.getDealName()) == null ? entity.getDealName() : nickNames.get(entity.getDealName()));
            // 告警恢复人
            entity.setAlarmRecoveryNickName(nickNames.get(entity.getAlarmRecoveryUsername()) == null ? entity.getAlarmRecoveryUsername() : nickNames.get(entity.getAlarmRecoveryUsername()));
            //添加类型
            AlarmAddTypeEnum alarmAddTypeEnum = AlarmAddTypeEnum.getNameByCode(entity.getAlarmAddType());
            entity.setAlarmAddTypeName(alarmAddTypeEnum == null ? null : alarmAddTypeEnum.getName());
            //告警上报人
            if (entity.getAlarmReportPersonnel() != null) {
                if (entity.getAlarmReportPersonnel().equals(AlarmDataEnum.SYSTEM_GENERATION.getCode())) {
                    entity.setAlarmReportPersonnelNickName(AlarmDataEnum.getNameByCode(entity.getAlarmReportPersonnel()));
                } else {
                    entity.setAlarmReportPersonnelNickName(nickNames.get(entity.getAlarmReportPersonnel()));
                }
            } else {
                entity.setAlarmReportPersonnelNickName(nickNames.get(entity.getAlarmReportPersonnel()));
            }
            // 获取告警时长(分钟)
            Date alarmReportTime = entity.getAlarmReportTime();
            Date alarmRecoveryTime = entity.getAlarmRecoveryTime();
            if (alarmReportTime != null && alarmRecoveryTime != null) {
                Double aDouble = MathUtil.divideDouble((alarmRecoveryTime.getTime() - alarmReportTime.getTime()), 1000 * 60, 2, RoundingMode.HALF_UP);
                entity.setDuration(String.valueOf(aDouble));
            }
            entity.setAlarmTypeCode(AlarmTypesEnum.getNameByCode(entity.getAlarmType()));
            if (StringUtils.isNotBlank(entity.getHigherNotification())) {
                String usernamesNick = Arrays.stream(entity.getHigherNotification().split(Constant.SEP)).map(nickNames::get).filter(Objects::nonNull).collect(Collectors.joining(Constant.SEP));
                entity.setHigherNotificationNick(usernamesNick);
            }
        }
    }

    /**
     * 设置状态和名称
     *
     * @param list
     */
    private void showStateAndNameByList(List<AlarmEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        //用户名
        List<String> userNames = Stream.concat(list.stream().map(AlarmEntity::getDealName),
                        list.stream().map(AlarmEntity::getAlarmReportPersonnel))
                .filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
        List<SysUserEntity> userEntities = sysUserService.getListByUserNames(userNames);
        Map<String, String> nickNames = userEntities.stream().collect(Collectors.toMap(SysUserEntity::getUsername, SysUserEntity::getNickname));
        nickNames.put(AlarmDataEnum.SYSTEM_GENERATION.getCode(), AlarmDataEnum.SYSTEM_GENERATION.getName());
        //告警分类
        List<Integer> alarmClassifyIds = list.stream().map(AlarmEntity::getAlarmClassifyId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Integer, String> classifyMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(alarmClassifyIds)) {
            List<AlarmClassifyEntity> classifyEntities = alarmClassifyService.listByIds(alarmClassifyIds);
            classifyEntities.forEach(o -> classifyMap.put(o.getAlarmClassifyId(), o.getAlarmClassifyName()));
        }
        for (AlarmEntity entity : list) {
            //处理状态
            entity.setDealStateName(AlarmDealStateEnum.getNameByCode(entity.getDealState()));
            //告警恢复类型
            entity.setAlarmRecoveryTypeName(AlarmRecoveryTypeEnum.getNameByCode(entity.getAlarmRecoveryType()));
            //告警分类
            entity.setAlarmClassifyName(classifyMap.get(entity.getAlarmClassifyId()));
            //告警处理人
            entity.setDealNickName(nickNames.get(entity.getDealName()));
            //告警上报人
            entity.setAlarmReportPersonnelNickName(nickNames.get(entity.getAlarmReportPersonnel()));
            // 获取告警时长(分钟)
            long newTime = entity.getAlarmRecoveryTime() == null ? System.currentTimeMillis() : entity.getAlarmRecoveryTime().getTime();
            Date alarmReportTime = entity.getAlarmReportTime();
            if (alarmReportTime != null) {
                long time = alarmReportTime.getTime();
                entity.setDuration(String.valueOf((newTime - time) / 1000 / 60));
            }
        }
    }

    @Override
    public List<CommonType> getAlarmRecoveryTypes() {
        CommonType.CommonTypeBuilder builder = CommonType.builder();
        return Arrays.stream(AlarmRecoveryTypeEnum.values()).map(item ->
                builder.code(String.valueOf(item.getCode())).name(item.getName()).build()).collect(Collectors.toList());
    }

    @Override
    public AlarmEntity getDetail(String alarmDefinitionCode, String targetName) {
        LambdaQueryWrapper<AlarmEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AlarmEntity::getTargetName, targetName)
                .eq(AlarmEntity::getAlarmType, AlarmTypesEnum.FAULT_ALARM)
                .eq(AlarmEntity::getAlarmDefinitionCode, alarmDefinitionCode);
        return this.getOne(wrapper);

    }

    @Override
    public AlarmEntity getDetail(String aggregateCode) {
        LambdaQueryWrapper<AlarmEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AlarmEntity::getAggregateCode, aggregateCode)
                .eq(AlarmEntity::getAlarmType, AlarmTypesEnum.FAULT_ALARM.getCode())
                .orderByDesc(AlarmEntity::getAlarmReportTime)
                .orderByDesc(AlarmEntity::getAlarmId)
                .last("limit 1");
        return this.getOne(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<AlarmEntity> batchRecoveryAlarm(List<AlarmEntity> list, String username) {
        List<AlarmEntity> alarmEntities = new ArrayList<>();
        if (CollectionUtils.isEmpty(list)) {
            // 获取所有未处理的历史告警
            QueryWrapper<AlarmEntity> wrapper = new QueryWrapper<>();
            wrapper.lambda().eq(AlarmEntity::getDealState, AlarmDealStateEnum.NOT_DEAL_ALARM.getStateCode())
                    .eq(AlarmEntity::getAlarmType, AlarmTypesEnum.FAULT_ALARM.getCode());
            list = this.list(wrapper);
        }
        innerRecoveryAlarm(list, username);
        return alarmEntities;
    }

    private void innerRecoveryAlarm(List<AlarmEntity> list, String username) {
        List<String> keys = new ArrayList<>();
        Date now = new Date();
        for (AlarmEntity alarmEntity : list) {
            if (StringUtils.isBlank(alarmEntity.getDealName())) {
                throw new ResponseException("恢复失败！告警流水码：" + alarmEntity.getAlarmCodeId() + "存在未指定的处理人");
            }
            //修改告警信息
            alarmEntity.setAlarmType(AlarmTypesEnum.RECOVERY_ALARM.getCode());
            alarmEntity.setAlarmRecoveryType(AlarmRecoveryTypeEnum.MANUAL_RECOVERY.getCode());
            alarmEntity.setDealState(AlarmDealStateEnum.DEALED_ALARM.getStateCode());
            alarmEntity.setAlarmRecoveryTime(now);
            alarmEntity.setAlarmUpdateTime(now);
            alarmEntity.setUpdateTime(now);
            alarmEntity.setDealTime(now);
            alarmEntity.setUpdateBy(username);
            //删除缓存信息
            String key = RedisKeyPrefix.ALARM + alarmEntity.getAggregateCode();
            keys.add(key);
        }
        // 批量删除缓存信息
        redisTemplate.delete(keys);
        this.updateBatchById(list);
        for (AlarmEntity alarmEntity : list) {
            //发送kafka消息
            messagePushToKafkaService.pushNewMessage(alarmEntity, Constants.KAFKA_ALARM_TOPIC, KafkaMessageTypeEnum.ALARM_ORDER_UPDATE_MESSAGE);
        }
    }

    @Override
    public void batchRecoveryAlarm2(BatchRecoveryAlarmDTO dto) {
        List<AlarmEntity> alarms = lambdaQuery().in(AlarmEntity::getAlarmCodeId, dto.getAlarmCodeIds()).list();
        String dealName = Optional.ofNullable(dto.getDealName()).orElse(userAuthenService.getUsername());
        alarms.forEach(e -> e.setDealName(dealName));
        innerRecoveryAlarm(alarms, dealName);
    }

    @Override
    public List<AlarmVo> getDeviceFaultAlarmList(Integer deviceId) {
        LambdaQueryWrapper<AlarmEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(AlarmEntity::getAlarmDes, AlarmEntity::getDealName, AlarmEntity::getProductionLineId,
                        AlarmEntity::getAlarmReportTime, AlarmEntity::getAlarmLevel, AlarmEntity::getAlarmLevelName, AlarmEntity::getAlarmDetail)
                .eq(AlarmEntity::getAlarmType, AlarmTypesEnum.FAULT_ALARM.getCode())
                .eq(AlarmEntity::getDeviceId, deviceId);
        List<AlarmEntity> list = this.list(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList<>();
        }
        setNameAndTimeByList(list);
        AlarmVo.AlarmVoBuilder builder = AlarmVo.builder();
        List<AlarmVo> vos = list.stream().map(o ->
                {
                    String abnormalInformation = getAbnormalInformation(o);
                    return builder.lineName(o.getProductionLineName())
                            .alarmLevel(Integer.valueOf(o.getAlarmLevel()))
                            .alarmLevelName(o.getAlarmLevelName())
                            .reportTime(o.getAlarmReportTime())
                            .alarmName(StringUtils.isNotBlank(abnormalInformation) ? abnormalInformation : o.getAlarmDes())
                            .dealNickName(o.getDealNickName())
                            .duration(o.getDuration()).build();
                }
        ).collect(Collectors.toList());
        return vos;
    }

    /**
     * 通过alarmDesc获取不良信息
     *
     * @param o
     * @return
     */
    private String getAbnormalInformation(AlarmEntity o) {
        String abnormalInformation = null;
        List<AlarmDetailNameDTO> alarmDetailNameDTOList = JSON.parseArray(o.getAlarmDetail(), AlarmDetailNameDTO.class);
        if (!CollectionUtils.isEmpty(alarmDetailNameDTOList)) {
            List<AlarmDetailNameDTO> collect = alarmDetailNameDTOList.stream().filter(a -> a.getEname().equals(AlarmClassifyDescEnum.ABNORMAL_INFORMATION.getEname())).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(collect)) {
                abnormalInformation = collect.get(0).getValue();
            }
        }
        return abnormalInformation;
    }

    @Override
    public void setNameAndTimeByList(List<AlarmEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        Date now = new Date();
        //产线名称，处理人， 告警名称 ， 持续时长
        String[] array = list.stream().map(AlarmEntity::getDealName).filter(StringUtils::isNotBlank).distinct().toArray(String[]::new);
        Map<String, String> nameMap = sysUserService.selectByUsernames(array).stream().collect(Collectors.toMap(SysUserEntity::getUsername, SysUserEntity::getNickname));
        List<Integer> lineIds = list.stream().map(AlarmEntity::getProductionLineId).filter(Objects::nonNull)
                .distinct().collect(Collectors.toList());
        List<ProductionLineEntity> lineEntities = new ArrayList<>();
        if (!CollectionUtils.isEmpty(lineIds)) {
            lineEntities = lineMapper.selectBatchIds(lineIds);
        }
        Map<Integer, String> lineNameMap = lineEntities.stream().collect(Collectors.toMap(ProductionLineEntity::getProductionLineId, ProductionLineEntity::getName));
        for (AlarmEntity entity : list) {
            entity.setDealNickName(nameMap.get(entity.getDealName()));
            entity.setProductionLineName(lineNameMap.get(entity.getProductionLineId()));
            //告警时长计算:当前时间-报警时间
            Date reportTime = entity.getAlarmReportTime();
            String timeMinute = DateUtil.getTimeMinute(reportTime, now);
            entity.setDuration(timeMinute);
        }
        list.sort(Comparator.comparing(AlarmEntity::getAlarmLevel, Comparator.reverseOrder()).thenComparing(AlarmEntity::getAlarmReportTime));
    }

    @Override
    public AlarmEntity getAlarmByCode(Integer alarmId) {
        AlarmEntity alarmEntity = alarmMapper.selectById(alarmId);
        showStateAndName(Collections.singletonList(alarmEntity));
        setAlarmAppendix(alarmEntity);
        return alarmEntity;
    }

    @Override
    public List<SysUserEntity> getAlarmReportPersonnel() {
        List<SysUserEntity> userList = sysUserService.selectList();
        if (CollectionUtils.isEmpty(userList)) {
            userList = new ArrayList<>();
        }
        userList.add(SysUserEntity.builder().username(AlarmDataEnum.SYSTEM_GENERATION.getCode())
                .nickname(AlarmDataEnum.SYSTEM_GENERATION.getName()).build());
        return userList;
    }

    @Override
    public List<AlarmVo> getAlarmTopEight(Integer type, Integer deviceId) {
        List<AlarmVo> vos = new ArrayList<>();
        List<AlarmEntity> list;
        List<AlarmVo> voList = new ArrayList<>();
        if (ScreenShowTypeEnum.DAY_ALARM_TOP_EIGHT.getCode().equals(type)) {
            // 获取当天的告警时长TOP8
            list = alarmMapper.getDayAlarmTopEight(deviceId);
        } else if (ScreenShowTypeEnum.MONTH_ALARM_TOP_EIGHT.getCode().equals(type)) {
            // 获取当月的告警时长TOP8
            list = alarmMapper.getMonthAlarmTopEight(deviceId);
        } else {
            // 获取当周的告警时长TOP8
            list = alarmMapper.getWeekAlarmTopEight(deviceId);
        }
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        Map<String, List<AlarmEntity>> alarmDesMap = list.stream().collect(Collectors.groupingBy(AlarmEntity::getAlarmDes));
        for (Map.Entry<String, List<AlarmEntity>> listEntry : alarmDesMap.entrySet()) {
            List<AlarmEntity> alarmList = listEntry.getValue();
            long durationSum = 0L;
            for (AlarmEntity alarmEntity : alarmList) {
                // 获取告警时长
                long time = alarmEntity.getAlarmReportTime().getTime();
                long newTime = alarmEntity.getAlarmRecoveryTime() == null ? System.currentTimeMillis()
                        : alarmEntity.getAlarmRecoveryTime().getTime();
                durationSum += newTime - time;
            }
            // 组装对象
            long minutes = durationSum / 1000 / 60;
            AlarmVo vo = AlarmVo.builder()
                    .alarmName(listEntry.getKey())
                    .alarmTimes(alarmList.size())
                    .duration(String.valueOf(minutes))
                    .minutes((double) minutes)
                    .build();
            vos.add(vo);
        }
        if (!CollectionUtils.isEmpty(vos)) {
            // 获取时长最长的Top8
            voList = vos.stream().sorted(Comparator.comparing(AlarmVo::getMinutes).reversed()).limit(8).collect(Collectors.toList());
        }
        return voList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(AlarmEntity alarmEntity) {
        log.debug("用户手动添加告警，参数为{}", alarmEntity);
        DeviceEntity deviceEntity = deviceService.getById(alarmEntity.getDeviceId());
        Integer fid = null;
        if (Objects.nonNull(deviceEntity)) {
            FacilitiesEntity facilitiesEntity = facilitiesMapper.selectById(deviceEntity.getFid());
            fid = facilitiesEntity != null ? facilitiesEntity.getFid() : null;
        }
        ModelSnapshot fobSnapshot = modelService.getModel(ModelSnapshot.builder()
                .cid(alarmEntity.getCid())
                .aid(alarmEntity.getAid())
                .fid(fid).deviceId(deviceEntity == null ? null : deviceEntity.getDeviceId()).build());
        //3、快照信息错误，查询的对象不存在（数据被删除）
        if (fobSnapshot == null) {
            log.info("Sensor snapshot information error, the query object does not exist.");
//            return;
        }
        copyModelSnapshotInfo(alarmEntity, fobSnapshot);
        // 设置告警分类
        initAlarmClassify(alarmEntity);
        // 自动生成告警编码
        String orderNumber = codeFactory.getOrderNumber(workProperties.getAlarmHeader());
        alarmEntity.setAlarmCodeId(orderNumber);
        // 生成聚合码
        StringBuilder aggregateCode = new StringBuilder();
        aggregateCode.append(Constant.MANUAL_ALARM);
        if (alarmEntity.getDeviceId() == null) {
            aggregateCode.append(ParserSensorDataUtil.ELFHash(alarmEntity.getAlarmDefinitionCode()));
        } else {
            aggregateCode.append(alarmEntity.getDeviceId());
            aggregateCode.append(ParserSensorDataUtil.ELFHash(alarmEntity.getAlarmDefinitionCode()));
            initFacility(fobSnapshot, alarmEntity);
        }
        // 设置告警的聚合码
        alarmEntity.setAggregateCode(aggregateCode.toString());
        // 故障告警
        alarmEntity.setAlarmType(AlarmTypesEnum.FAULT_ALARM.getCode());
        // 手动添加
        alarmEntity.setAlarmAddType(AlarmAddTypeEnum.MANUAL.getCode());
        alarmEntity.setAlarmTime(new Date());
        alarmEntity.setAlarmReportTime(new Date());
        alarmEntity.setDealState(AlarmDealStateEnum.NOT_DEAL_ALARM.getStateCode());
        alarmEntity.setAlarmValue(JSON.toJSONString(alarmEntity));
        this.alarmMapper.insert(alarmEntity);
        //通知处理人
        alarmNotificationService.pushNoticeAsync(alarmEntity);
        //发送kafka消息
        messagePushToKafkaService.pushNewMessage(alarmEntity, Constants.KAFKA_ALARM_TOPIC, KafkaMessageTypeEnum.ALARM_ORDER_ADD_MESSAGE);
    }

    /**
     * 初始化告警定义
     *
     * @param alarmEntity
     */
    private void initAlarmClassify(AlarmEntity alarmEntity) {
        QueryWrapper<AlarmDefinitionEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(AlarmDefinitionEntity::getAlarmDefinitionCode, alarmEntity.getAlarmDefinitionCode());
        AlarmDefinitionEntity alarmDefinitionEntity = alarmDefinitionService.getOne(queryWrapper);
        if (alarmDefinitionEntity != null) {
            AlarmClassifyEntity classifyEntity = alarmClassifyService.getById(alarmDefinitionEntity.getAlarmClassifyId());
            alarmEntity.setAlarmClassifyName(alarmDefinitionEntity.getAlarmClassifyName());
            alarmEntity.setAlarmClassifyCode(classifyEntity.getAlarmClassifyCode());
            alarmEntity.setAlarmDefinitionCode(alarmDefinitionEntity.getAlarmDefinitionCode());
            alarmEntity.setAlarmClassifyId(alarmDefinitionEntity.getAlarmClassifyId());
            alarmEntity.setAlarmDes(alarmDefinitionEntity.getAlarmDefinitionName());
            alarmEntity.setAlarmLevel(alarmDefinitionEntity.getAlarmLevel());
            alarmEntity.setAlarmLevelName(alarmDefinitionEntity.getAlarmLevelName());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(AlarmAddDTO dto) {
        // 设置告警分类
        AlarmEntity alarmEntity = initAlarm(dto);
        this.alarmMapper.insert(alarmEntity);
        //通知处理人
        alarmNotificationService.pushNotice(alarmEntity);
        //发送kafka消息
        messagePushToKafkaService.pushNewMessage(alarmEntity, Constants.KAFKA_ALARM_TOPIC, KafkaMessageTypeEnum.ALARM_ORDER_ADD_MESSAGE);
    }

    @Override
    public AlarmEntity getEntityByWorkOrder(String workOrderNumber, String alarmType) {
        QueryWrapper<AlarmEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(AlarmEntity::getWorkOrderNumber, workOrderNumber)
                .eq(AlarmEntity::getAlarmType, alarmType);
        return this.getOne(wrapper);
    }

    @Override
    public List<AlarmEntity> getAlarmsByWorkOrders(List<String> orderNumbers) {
        if (CollectionUtils.isEmpty(orderNumbers)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<AlarmEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(AlarmEntity::getWorkOrderNumber, orderNumbers);
        return this.list(wrapper);
    }

    /**
     * 初始化告警
     */
    private AlarmEntity initAlarm(AlarmAddDTO dto) {
        // 告警定义
        QueryWrapper<AlarmDefinitionEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(AlarmDefinitionEntity::getAlarmDefinitionCode, dto.getAlarmDefinitionCode());
        AlarmDefinitionEntity alarmDefinition = alarmDefinitionService.getOne(queryWrapper);
        AlarmEntity alarm = new AlarmEntity();
        if (alarmDefinition == null) {
            throw new ResponseException("告警定义id不存在");
        }
        AlarmClassifyEntity classifyEntity = alarmClassifyService.getById(alarmDefinition.getAlarmClassifyId());
        if (classifyEntity == null) {
            throw new ResponseException("告警定义对应的类型不存在");
        }
        alarm.setAlarmClassifyName(alarmDefinition.getAlarmClassifyName());
        alarm.setAlarmClassifyCode(classifyEntity.getAlarmClassifyCode());
        alarm.setAlarmDefinitionCode(alarmDefinition.getAlarmDefinitionCode());
        alarm.setAlarmClassifyId(alarmDefinition.getAlarmClassifyId());
        alarm.setAlarmDes(alarmDefinition.getAlarmDefinitionName());
        // 告警级别
        String inputAlarmLevel = dto.getAlarmLevel();
        if (StringUtils.isNotBlank(inputAlarmLevel)) {
            String levelName = TargetAlarmLevelEnum.getNameByCode(inputAlarmLevel);
            if (levelName == null) {
                throw new ResponseException("输入的告警级别错误");
            }
            alarm.setAlarmLevel(inputAlarmLevel);
            alarm.setAlarmLevelName(levelName);
        } else {
            alarm.setAlarmLevel(alarmDefinition.getAlarmLevel());
            alarm.setAlarmLevelName(alarmDefinition.getAlarmLevelName());
        }
        ModelSnapshot fobSnapshot = null;
        // 设备告警
        if (classifyEntity.getAlarmClassifyCode().equals(AlarmClassifyEnum.EQUIPMENT_ALARM.getCode())) {
            if (dto.getDeviceId() == null) {
                throw new ResponseException("告警类型为[设备告警]时，设备不能为空");
            }
            if (deviceService.getById(dto.getDeviceId()) == null) {
                throw new ResponseException(String.format("设备id:%s 对应的设备不存在", dto.getDeviceId()));
            }

            fobSnapshot = modelService.getModel(ModelSnapshot.builder()
                    .deviceId(dto.getDeviceId())
                    .build()
            );
            // 快照信息错误，查询的对象不存在（数据被删除）
            if (fobSnapshot == null) {
                log.info("Sensor snapshot information error, the query object does not exist.");
            }
            copyModelSnapshotInfo(alarm, fobSnapshot);
        }
        // 自动生成告警编码
        String orderNumber = codeFactory.getOrderNumber(workProperties.getAlarmHeader());
        alarm.setAlarmCodeId(orderNumber);
        // 生成聚合码
        StringBuilder aggregateCode = new StringBuilder();
        aggregateCode.append(Constant.MANUAL_ALARM);
        if (dto.getDeviceId() == null) {
            aggregateCode.append(ParserSensorDataUtil.ELFHash(alarmDefinition.getAlarmDefinitionCode()));
        } else {
            aggregateCode.append(dto.getDeviceId());
            aggregateCode.append(ParserSensorDataUtil.ELFHash(alarmDefinition.getAlarmDefinitionCode()));
        }
        String alarmDetail;
        if (CollectionUtils.isEmpty(dto.getDetails())) {
            alarmDetail = alarmClassifyService.getAlarmClassifyDetail(alarmDefinition.getAlarmClassifyId(), fobSnapshot, null);
        } else {
            alarmDetail = JSON.toJSONString(dto.getDetails());
        }
        Date now = new Date();
        // 设置告警的聚合码
        alarm.setAggregateCode(aggregateCode.toString());
        // 故障告警
        alarm.setAlarmType(AlarmTypesEnum.FAULT_ALARM.getCode());
        // 手动添加
        alarm.setAlarmAddType(AlarmAddTypeEnum.MANUAL.getCode());
        alarm.setAlarmTime(now);
        alarm.setAlarmReportTime(now);
        alarm.setDealState(AlarmDealStateEnum.NOT_DEAL_ALARM.getStateCode());
        alarm.setAlarmValue(JSON.toJSONString(alarm));
        alarm.setAlarmDetail(alarmDetail);
        alarm.setCreateTime(now);
        alarm.setCreateBy(userAuthenService.getUsername());
        alarm.setAlarmReportPersonnel(userAuthenService.getUsername());

        // 兼容旧数据
        String applicationId = dto.getApplicationId();
        AppMessageDataV2DTO businessPrincipal = dto.getBusinessPrincipal();
        if (businessPrincipal == null && applicationId != null) {
            businessPrincipal = AppMessageDataV2DTO.builder()
                    .applicationId(applicationId)
                    .build();
            Map<String, String> urlParam = dto.getUrlParam();
            if (!CollectionUtils.isEmpty(urlParam)) {
                businessPrincipal.setData(
                        urlParam.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue()).collect(Collectors.joining("&"))
                );
            }
        }
        // 消息通知相关
        alarm.setBusinessPrincipal(businessPrincipal);
        alarm.setApps(dto.getApps());
        alarm.setHideDefaultApps(dto.getHideDefaultApps());
        return alarm;
    }

    /**
     * 如果设备添加时有设备详情有告警
     *
     * @param modelSnapshot
     */
    private void initFacility(ModelSnapshot modelSnapshot, AlarmEntity alarmEntity) {
        alarmEntity.setFid(modelSnapshot.getFid());
        alarmEntity.setFcode(modelSnapshot.getFcode());
        alarmEntity.setFmagName(modelSnapshot.getFmagName());
        alarmEntity.setFmagNickName(modelSnapshot.getFmagNickname());
        alarmEntity.setFmagPhone(modelSnapshot.getFmagPhone());
        alarmEntity.setFname(modelSnapshot.getFname());
        alarmEntity.setFimgUrl(modelSnapshot.getFimgUrl());
        alarmEntity.setFaddr(modelSnapshot.getFplace());
        alarmEntity.setFlat(modelSnapshot.getFlat());
        alarmEntity.setFlng(modelSnapshot.getFlng());
    }


    /**
     * pad新增告警
     *
     * @param entity
     */
    @Override
    public AlarmEntity addAlarmRecordAtPad(PadAddAlarmDTO entity) {
        List<AlarmDetailDTO> details = getAlarmDetails(entity.getDetailTemps());
        AlarmClassifyEntity classifyEntity = alarmClassifyService.getById(entity.getAlarmClassifyId());
        Date now = new Date();
        // 自动生成告警编码
        String eventCodeId = codeFactory.getOrderNumber(workProperties.getAlarmHeader());
        String aggregateCode = Constant.MANUAL_ALARM + eventCodeId;
        AlarmEntity alarmEntity = AlarmEntity.builder()
                .alarmCodeId(eventCodeId)
                .aggregateCode(aggregateCode)
                .alarmLevel(entity.getAlarmLevel())
                .alarmLevelName(entity.getAlarmLevelName())
                .alarmClassifyId(entity.getAlarmClassifyId())
                .alarmClassifyCode(Optional.ofNullable(classifyEntity).map(AlarmClassifyEntity::getAlarmClassifyCode).orElse(null))
                .alarmClassifyName(entity.getAlarmClassifyName())
                .alarmDefinitionCode(entity.getAlarmDefinitionCode())
                .alarmDes(entity.getAlarmDefinitionName())
                .alarmDetail(JSON.toJSONString(details))
                .alarmAddType(AlarmAddTypeEnum.MANUAL.getCode())
                .alarmType(AlarmTypesEnum.FAULT_ALARM.getCode())
                .alarmReportPersonnel(entity.getReportPerson())
                .createBy(entity.getCreateBy())
                .photoUrl(entity.getPhotoUrl())
                .alarmReportTime(now)
                .alarmExplain(entity.getAlarmExplain())
                .alarmTime(now)
                .alarmExtendFieldOne(entity.getAlarmExtendFieldOne())
                .alarmExtendFieldTwo(entity.getAlarmExtendFieldTwo())
                .alarmExtendFieldThree(entity.getAlarmExtendFieldThree())
                .alarmExtendFieldFour(entity.getAlarmExtendFieldFour())
                .createTime(now)
                .build();
        if(!CollectionUtils.isEmpty(details)){
            StringBuilder alarmInfo = new StringBuilder();
            details.forEach(detail -> alarmInfo.append(detail.getName()).append("：").append(detail.getValue()).append("\n"));
            alarmEntity.setAlarmInfo(alarmInfo.toString());
        }
        ModelSnapshot snapshot = alarmAndEventExtendService.getSnapshot(details);
        copyModelSnapshotInfo(alarmEntity, snapshot);
        this.save(alarmEntity);
        // 保存告警附件
        saveAppendix(alarmEntity.getAlarmId(), false, JacksonUtil.convertArray(entity.getAppendixList(), AppendixInsertDTO.class));
        //告警通知
        pushNewNotice(alarmEntity);
        // V1.12.1 添加告警时根据告警id进行查询告警转工单数据，如果查到生效的告警转工单数据规则配置，则发生告警后进行生成维修单
        messagePushToKafkaService.pushNewMessage(alarmEntity, Constants.KAFKA_ALARM_TOPIC, KafkaMessageTypeEnum.ALARM_ORDER_ADD_MESSAGE);
        return alarmEntity;
    }

    private List<AlarmDetailDTO> getAlarmDetails(List<AlarmDetailTempDTO> temps) {
        if (CollectionUtils.isEmpty(temps)) {
            return Collections.emptyList();
        }
        return temps.stream().map(o -> AlarmDetailDTO.builder()
                .model(o.getModel())
                .ename(o.getEname())
                .name(o.getName())
                .value(o.getValue())
                .build()).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void editAlarmRecordAtPad(PadUpdateAlarmDTO dto) {
        AlarmEntity alarm = getById(dto.getAlarmId());
        List<AlarmDetailDTO> details = getAlarmDetails(dto.getDetailTemps());
        alarm.setAlarmDetail(JSON.toJSONString(details));
        // 其他的赋值
        ModelSnapshot snapshot = alarmAndEventExtendService.getSnapshot(details);
        copyModelSnapshotInfo(alarm, snapshot);
        alarm.setAlarmExplain(dto.getAlarmExplain());
        alarm.setAlarmExtendFieldOne(dto.getAlarmExtendFieldOne());
        alarm.setAlarmExtendFieldTwo(dto.getAlarmExtendFieldTwo());
        alarm.setAlarmExtendFieldThree(dto.getAlarmExtendFieldThree());
        alarm.setAlarmExtendFieldFour(dto.getAlarmExtendFieldFour());
        this.updateById(alarm);
        saveAppendix(dto.getAlarmId(), true, JacksonUtil.convertArray(dto.getAppendixList(), AppendixInsertDTO.class));
    }

    @Override
    public void editEventRecordExtendAtPad(PadUpdateAlarmExtendDTO dto) {
        this.lambdaUpdate().eq(AlarmEntity::getAlarmId, dto.getAlarmId())
                .set(dto.getAlarmExtendFieldOne() != null, AlarmEntity::getAlarmExtendFieldOne, dto.getAlarmExtendFieldOne())
                .set(dto.getAlarmExtendFieldTwo() != null, AlarmEntity::getAlarmExtendFieldTwo, dto.getAlarmExtendFieldTwo())
                .set(dto.getAlarmExtendFieldThree() != null, AlarmEntity::getAlarmExtendFieldThree, dto.getAlarmExtendFieldThree())
                .set(dto.getAlarmExtendFieldFour() != null, AlarmEntity::getAlarmExtendFieldFour, dto.getAlarmExtendFieldFour())
                .update();
    }

    @Override
    public List<AlarmEntity> getAlarmByCodeId(String alarmCodeId) {
        QueryWrapper<AlarmEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(AlarmEntity::getAlarmCodeId, alarmCodeId);
        return this.list(wrapper);
    }

    @Override
    public void dealAlarmExpiredKey(String expiredKey) {
        //通过key截取出告警聚合码
        String aggregateCode = expiredKey.substring(11);
        //双机情况加锁
        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.ALARM_UPGRADE_LOCK + aggregateCode, new Date(), 3, TimeUnit.SECONDS);
        if (lockStatus == null || !lockStatus) {
            log.info("告警升级获取redis同步锁失败");
            return;
        }
        try {
            //处理告警等级升级
            dealUpgradeAlarm(expiredKey, aggregateCode);
        } catch (Exception e) {
            log.error("告警升级处理异常:", e);
            redisTemplate.delete(RedisKeyPrefix.ALARM_UPGRADE_LOCK + aggregateCode);
        }
    }

    /**
     * 处理升级告警
     *
     * @param expiredKey
     * @param aggregateCode
     */
    private void dealUpgradeAlarm(String expiredKey, String aggregateCode) {
        //找出未恢复的告警
        AlarmEntity entity = this.getDetail(aggregateCode);
        //如果告警等级有下一个等级 则升入下一等级
        if (entity == null || entity.getAlarmLevel() == null) {
            return;
        }
        Integer alarmLevel = TargetAlarmLevelEnum.getLevelByCode(entity.getAlarmLevel());
        if (alarmLevel == null) {
            return;
        }
        Date now = new Date();
        List<TargetAlarmLevelEnum> targetAlarmLevelEnums = Arrays.asList(TargetAlarmLevelEnum.values());
        TargetAlarmLevelEnum maxAlarmLevel = targetAlarmLevelEnums.stream().max(Comparator.comparingInt(TargetAlarmLevelEnum::getLevel)).get();
        if (alarmLevel < maxAlarmLevel.getLevel()) {
            //修改告警等级为下一等级
            //获取下一等级的升级时间
            int upgradeTime = alarmNoticeService.getUpgradeDurationByLevelCode(entity.getAlarmLevel());
            if (entity.getLastUpgradeTime() != null) {
                long minutes = ChronoUnit.SECONDS.between(Instant.ofEpochMilli(entity.getLastUpgradeTime().getTime()), Instant.ofEpochMilli(now.getTime()));
                //双击情况下 如果上次告警时间和当前时间的差值大于告警升级时长则升级告警
                if (minutes > upgradeTime) {
                    upgradeLevel(expiredKey, entity, alarmLevel, now, upgradeTime);
                }
            } else {
                upgradeLevel(expiredKey, entity, alarmLevel, now, upgradeTime);
            }
            return;
        }
        //如果是相同等级 则不做处理 只需将此告警再次set到redis中
        redisTemplate.opsForValue().set(expiredKey, 0);
    }

    private void upgradeLevel(String expiredKey, AlarmEntity entity, Integer alarmLevel, Date now, int upgradeTime) {
        entity.setAlarmLevel(TargetAlarmLevelEnum.getCodeByLevel(alarmLevel + 1));
        entity.setAlarmLevelName(TargetAlarmLevelEnum.getNameByLevel(alarmLevel + 1));
        entity.setLastUpgradeTime(now);
        redisTemplate.opsForValue().set(expiredKey, 0, upgradeTime, TimeUnit.SECONDS);
        //发送更新消息
        messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_ALARM_TOPIC, KafkaMessageTypeEnum.ALARM_ORDER_UPDATE_MESSAGE);
        this.updateById(entity);
    }


    @Override
    public Page<AlarmEntity> getListForApp(String dealName, Integer current, Integer size, String alarmClassifyCode) {
        LambdaQueryWrapper<AlarmEntity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(dealName)) {
            //待当前用户处理的告警
            wrapper.eq(AlarmEntity::getDealName, dealName);
            wrapper.in(AlarmEntity::getDealState, AlarmDealStateEnum.NOT_DEAL_ALARM.getStateCode(),
                    AlarmDealStateEnum.DEALING_ALARM.getStateCode());
        }
//        wrapper.isNotNull(AlarmEntity::getDeviceId).isNotNull(AlarmEntity::getDeviceName);
        // 告警类型
        if (StringUtils.isNotBlank(alarmClassifyCode)) {
            wrapper.eq(AlarmEntity::getAlarmClassifyCode, alarmClassifyCode);
            // 类型为设备，则要过滤掉没有设备的告警
            if (AlarmClassifyEnum.EQUIPMENT_ALARM.getCode().equals(alarmClassifyCode)) {
                wrapper.isNotNull(AlarmEntity::getDeviceId);
            }
        }
        wrapper.orderByDesc(AlarmEntity::getAlarmReportTime)
                .orderByDesc(AlarmEntity::getAlarmId);
        Page<AlarmEntity> page = this.page(new Page<>(current, size), wrapper);
        List<AlarmEntity> records = page.getRecords();
        if (!CollectionUtils.isEmpty(records)) {
            // 查附件
            List<String> alarmIdStrings = records.stream().map(e -> e.getAlarmId().toString()).collect(Collectors.toList());
            List<AppendixEntity> files = appendixService.getFiles(AppendixTypeEnum.ALARM_APPENDIX.getCode(), alarmIdStrings);
            Map<String, List<AppendixEntity>> idGroup = files.stream().collect(Collectors.groupingBy(AppendixEntity::getRelateId));
            for (AlarmEntity record : records) {
                record.setAppendixEntities(idGroup.get(record.getAlarmId().toString()));
            }
            showStateAndName(records);
            getMaintainOrder(records);
        }
        return page;
    }


    /**
     * 获取维修工单
     *
     * @param list
     */
    private void getMaintainOrder(List<AlarmEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        String alarmIds = list.stream().map(o -> o.getAlarmId().toString()).collect(Collectors.joining(","));
        List<MaintenanceOrderDto> maintenanceOrders = new ArrayList<>();
        try {
            ResponseData data = maintenanceInterface.getMaintenanceOrdersByAlarmIds(alarmIds);
            maintenanceOrders = JacksonUtil.getResponseArray(data, MaintenanceOrderDto.class);
        } catch (Exception e) {
            log.error("告警访问maintain服务出现错误", e);
        }
        List<String> deviceCodes = maintenanceOrders.stream().map(MaintenanceOrderDto::getDeviceCode).filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
        Map<String, String> deviceMap = new HashMap<>();
        //查询设备名称
        if (!CollectionUtils.isEmpty(deviceCodes)) {
            List<DeviceEntity> deviceEntities = deviceService.lambdaQuery()
                    .select(DeviceEntity::getDeviceCode, DeviceEntity::getDeviceName)
                    .in(DeviceEntity::getDeviceCode, deviceCodes).list();
            deviceMap = deviceEntities.stream().collect(Collectors.toMap(DeviceEntity::getDeviceCode, DeviceEntity::getDeviceName));
        }
        //负责人
        Stream<String> stream = Stream.concat(maintenanceOrders.stream().map(MaintenanceOrderDto::getCreateBy),
                maintenanceOrders.stream().map(MaintenanceOrderDto::getUpdateBy));
        List<String> strings = Stream.concat(stream, maintenanceOrders.stream().map(MaintenanceOrderDto::getDirector))
                .filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
        List<SysUserEntity> userEntities = sysUserService.getListByUserNames(strings);
        Map<String, String> userMap = userEntities.stream().collect(Collectors.toMap(SysUserEntity::getUsername, SysUserEntity::getNickname));
        HashMap<Integer, MaintenanceOrderDto> map = new HashMap<>();
        for (MaintenanceOrderDto order : maintenanceOrders) {
            order.setDeviceName(deviceMap.get(order.getDeviceCode()));
            //处理人
            order.setDirectorName(userMap.get(order.getDirector()));
            order.setCreateByName(userMap.get(order.getCreateBy()));
            order.setUpdateByName(userMap.get(order.getUpdateBy()));
            map.put(order.getAlarmId(), order);
        }
        list.forEach(o -> o.setMaintenanceOrder(map.get(o.getAlarmId())));
    }


    /**
     * 告警设为开始处理状态
     *
     * @param alarmId
     * @param username
     * @return
     */
    @Override
    public AlarmEntity dealAlarm(Integer alarmId, String username) {
        AlarmEntity alarmEntity = this.getById(alarmId);
        if (alarmEntity == null) {
            return alarmEntity;
        }
        //非本条数据得处理人则不可进行恢复操作
        String dealName = alarmEntity.getDealName();
        if (StringUtils.isNotBlank(dealName) && !username.equals(dealName)) {
            throw new ResponseException("非告警处理人不可进行恢复操作");
        }
        //修改告警信息
        Date now = new Date();
        alarmEntity.setDealName(username);
        alarmEntity.setDealNickName(sysUserService.getNicknameByUsername(dealName));
        alarmEntity.setDealState(AlarmDealStateEnum.DEALING_ALARM.getStateCode());
        alarmEntity.setStartDealTime(now);
        alarmEntity.setAlarmUpdateTime(now);
        alarmEntity.setUpdateBy(username);
        alarmEntity.setUpdateTime(now);
        this.updateById(alarmEntity);
        messagePushToKafkaService.pushNewMessage(alarmEntity, Constants.KAFKA_ALARM_TOPIC, KafkaMessageTypeEnum.ALARM_ORDER_UPDATE_MESSAGE);
        return alarmEntity;
    }

    /**
     * 手动恢复告警
     * 需求:告警上报和恢复都会产生通知
     *
     * @param alarmId
     * @param username
     * @return
     */
    @Override
    public AlarmEntity recoveryAlarm(Integer alarmId, String username) {
        AlarmEntity alarmEntity = this.getById(alarmId);
        if (alarmEntity == null) {
            return alarmEntity;
        }
        //非本条数据得处理人则不可进行恢复操作
//        String dealName = alarmEntity.getDealName();
//        if (StringUtils.isNotBlank(dealName) && !username.equals(dealName)) {
//            throw new ResponseException("非告警处理人不可进行恢复操作");
//        }
        //修改告警信息
        Date now = new Date();
        // 注释原因：恢复告警和处理人不是同个人
//        alarmEntity.setDealName(username);
        alarmEntity.setAlarmType(AlarmTypesEnum.RECOVERY_ALARM.getCode());
        alarmEntity.setAlarmRecoveryType(AlarmRecoveryTypeEnum.MANUAL_RECOVERY.getCode());
        alarmEntity.setDealState(AlarmDealStateEnum.DEALED_ALARM.getStateCode());
        alarmEntity.setAlarmRecoveryTime(now);
        alarmEntity.setAlarmUpdateTime(now);
        alarmEntity.setDealTime(now);
        alarmEntity.setUpdateBy(username);
        alarmEntity.setAlarmRecoveryUsername(username);
        alarmEntity.setAlarmRecoveryNickName(sysUserService.getNicknameByUsername(username));
        //删除缓存信息
        String key = RedisKeyPrefix.ALARM + alarmEntity.getAggregateCode();
        redisTemplate.delete(key);
        this.updateById(alarmEntity);
        messagePushToKafkaService.pushNewMessage(alarmEntity, Constants.KAFKA_ALARM_TOPIC, KafkaMessageTypeEnum.ALARM_ORDER_UPDATE_MESSAGE);
        //通知处理人
        alarmNotificationService.recoveryAlarmSendMessage(alarmEntity);
        return alarmEntity;
    }

    /**
     * 指定处理人
     * 需求:当已存在告警处理人时不能修改告警处理人，并且指定告警处理人时需要在精制APP中向告警处理人发送通知
     *
     * @param alarmId
     * @param dealName
     * @param username
     * @return
     */
    @Override
    public AlarmEntity appointHandledBy(Integer alarmId, String dealName, String username) {
        AlarmEntity alarmEntity = this.getById(alarmId);
        if (alarmEntity == null) {
            return null;
        }
        if (StringUtils.isNotBlank(alarmEntity.getDealName())) {
            throw new ResponseException("处理中断！告警流水号:" + alarmEntity.getAlarmCodeId() + "已存在处理人");
        }
        Date now = new Date();
        alarmEntity.setDealName(dealName);
        alarmEntity.setDealNickName(sysUserService.getNicknameByUsername(dealName));
        alarmEntity.setAlarmUpdateTime(now);
        alarmEntity.setUpdateBy(username);
        alarmEntity.setUpdateTime(now);
        this.updateById(alarmEntity);
        //通知处理人
        alarmNotificationService.recoveryAlarmSendMessage(alarmEntity);
        return alarmEntity;
    }


    @Override
    public Page<AlarmEntity> alarmOpenList(AlarmDTO dto) {

        String alarmClassifyCodes = dto.getAlarmClassifyCodes();

        LambdaQueryWrapper<AlarmEntity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(alarmClassifyCodes)) {
            wrapper.in(AlarmEntity::getAlarmClassifyCode, alarmClassifyCodes.split(Constant.SEP));
        }
        String alarmCodeId = dto.getAlarmCodeId();
        wrapper.eq(StringUtils.isNotBlank(alarmCodeId), AlarmEntity::getAlarmCodeId, alarmCodeId)
                .orderByDesc(AlarmEntity::getAlarmId);
        wrapper.eq(dto.getDealState() != null, AlarmEntity::getDealState, dto.getDealState());
        wrapper.eq(dto.getLineId() != null, AlarmEntity::getProductionLineId, dto.getLineId());
        wrapper.eq(dto.getFid() != null, AlarmEntity::getFid, dto.getFid());
        wrapper.eq(StringUtils.isNotBlank(dto.getDeviceCode()), AlarmEntity::getDeviceCode, dto.getDeviceCode());
        wrapper.eq(StringUtils.isNotBlank(dto.getEui()), AlarmEntity::getEui, dto.getEui());
        wrapper.eq(StringUtils.isNotBlank(dto.getAlarmExtendFieldOne()), AlarmEntity::getAlarmExtendFieldOne, dto.getAlarmExtendFieldOne());
        wrapper.eq(StringUtils.isNotBlank(dto.getAlarmExtendFieldTwo()), AlarmEntity::getAlarmExtendFieldTwo, dto.getAlarmExtendFieldTwo());
        wrapper.eq(StringUtils.isNotBlank(dto.getAlarmExtendFieldThree()), AlarmEntity::getAlarmExtendFieldThree, dto.getAlarmExtendFieldThree());

        if (StringUtils.isNotBlank(dto.getGridCode())) {
            //查询车间id
            LambdaQueryWrapper<GridEntity> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(GridEntity::getGcode, dto.getGridCode());
            GridEntity gridEntity = gridMapper.selectOne(queryWrapper);
            //查询车间下所有工位id
            List<Integer> facIds = facilitiesMapper.getFidsByGid(gridEntity.getGid());
            wrapper.and(
                    o -> o.in(AlarmEntity::getGid, gridEntity.getGid()).or().in(AlarmEntity::getFid, facIds)
            );
        }
        AlarmDTO.AlarmDetail matcher = dto.getDetailMatcher();
        if(matcher != null) {
            if(StringUtils.isNotBlank(matcher.getName())) {
                wrapper.apply(
                        "JSON_CONTAINS(alarm_detail, JSON_OBJECT('name', {0}), '$')",
                        matcher.getName()
                );
            }
            if(StringUtils.isNotBlank(matcher.getKey())) {
                wrapper.apply(
                        "JSON_SEARCH(alarm_detail, 'all', {0}, NULL, '$[*].value') IS NOT NULL ",
                        "%" + matcher.getKey() + "%"
                );
            }
        }
        Page<AlarmEntity> results = this.page(new Page<>(dto.getCurrent(), dto.getSize()), wrapper);
        showStateAndName(results.getRecords());
        return results;    }

    @Override
    public List<AlarmEntity> getAlarmListByDeviceId(Integer deviceId) {
        //[机加钻取大屏]未处理的所有告警+当天已恢复的告警
        SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATETIME_FORMAT_ZERO);
        String dateStr = format.format(new Date());
        List<AlarmEntity> list = this.lambdaQuery()
                .eq(AlarmEntity::getDeviceId, deviceId)
                .and(wp -> wp.eq(AlarmEntity::getAlarmType, AlarmTypesEnum.FAULT_ALARM.getCode())
                        .or(wp1 -> wp1.eq(AlarmEntity::getAlarmType, AlarmTypesEnum.RECOVERY_ALARM.getCode())
                                .ge(AlarmEntity::getAlarmRecoveryTime, dateStr)))
                .list();
        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList<>();
        }
        setNameAndTimeByList(list);
        return list;
    }

    @Override
    public void batchAppointHandledBy(List<Integer> alarmIds, String dealName, String username) {
        List<AlarmEntity> list = new ArrayList<>();
        List<AlarmEntity> alarmEntities;
        String nickname = sysUserService.getNicknameByUsername(dealName);
        if (CollectionUtils.isEmpty(alarmIds)) {
            // 获取所有未处理的历史告警
            QueryWrapper<AlarmEntity> wrapper = new QueryWrapper<>();
            wrapper.lambda().eq(AlarmEntity::getDealState, AlarmDealStateEnum.NOT_DEAL_ALARM.getStateCode())
                    .eq(AlarmEntity::getAlarmType, AlarmTypesEnum.FAULT_ALARM.getCode());
            alarmEntities = this.list(wrapper);
        } else {
            alarmEntities = this.listByIds(alarmIds);
        }
        if (CollectionUtils.isEmpty(alarmEntities)) {
            return;
        }
        for (AlarmEntity alarmEntity : alarmEntities) {
            // 如果存在指定处理人则跳过，保留原处理人
            if (StringUtils.isNotBlank(alarmEntity.getDealName())) {
                continue;
            }
            // 如果选择的告警已经恢复，则无需操作该告警
            if (!alarmEntity.getDealState().equals(AlarmDealStateEnum.NOT_DEAL_ALARM.getStateCode())) {
                alarmEntities.remove(alarmEntity);
            }
            Date now = new Date();
            alarmEntity.setDealName(dealName);
            alarmEntity.setDealNickName(nickname);
            alarmEntity.setAlarmUpdateTime(now);
            alarmEntity.setUpdateBy(username);
            alarmEntity.setUpdateTime(now);
            list.add(alarmEntity);
        }
        this.updateBatchById(list);
        // 通知处理人
        alarmNotificationService.batchRecoveryAlarmSendMessage(list, dealName);
    }

    @Override
    public Boolean judgeAppointHandledBy(List<Integer> alarmIds) {
        List<AlarmEntity> alarmEntities;
        if (CollectionUtils.isEmpty(alarmIds)) {
            // 获取所有未处理的历史告警
            QueryWrapper<AlarmEntity> wrapper = new QueryWrapper<>();
            wrapper.lambda().eq(AlarmEntity::getDealState, AlarmDealStateEnum.NOT_DEAL_ALARM.getStateCode())
                    .eq(AlarmEntity::getAlarmType, AlarmTypesEnum.FAULT_ALARM.getCode());
            alarmEntities = this.list(wrapper);
        } else {
            alarmEntities = this.listByIds(alarmIds);
        }
        if (CollectionUtils.isEmpty(alarmEntities)) {
            return false;
        }
        long count = alarmEntities.stream().filter(o -> StringUtils.isNotBlank(o.getDealName())).count();
        return count > 0;
    }

    /**
     * 智能恢复告警
     */
    private void smartRecoveryAlarm() {
        // 获取判定时间
        AlarmCycleDTO smartRecoverAlarm = alarmNoticeService.getSmartRecoverAlarm();
        Integer cycleMin = smartRecoverAlarm.getCycle();
        // 获取未恢复的告警
        List<AlarmEntity> alarmEntities = lambdaQuery()
                .eq(AlarmEntity::getAlarmType, AlarmTypesEnum.FAULT_ALARM.getCode())
                .eq(AlarmEntity::getAlarmAddType, AlarmAddTypeEnum.AUTO.getCode())
                .list();
        // 过滤时间： now - `告警更新时间`(不存在则取`上报时间`) > smartRecoveryMin
        Date now = new Date();
        List<AlarmEntity> recoveryAlarmEntities = alarmEntities.stream().filter(alarm -> {
            Date alarmTime = alarm.getAlarmUpdateTime() != null ? alarm.getAlarmUpdateTime() : alarm.getAlarmReportTime();
            return now.getTime() - alarmTime.getTime() > cycleMin * 60 * 1000;
        }).collect(Collectors.toList());

        for (AlarmEntity alarmEntity : recoveryAlarmEntities) {
            // 恢复
            alarmEntity.setAlarmType(AlarmTypesEnum.RECOVERY_ALARM.getCode());
            alarmEntity.setAlarmUpdateTime(now);
            alarmEntity.setAlarmRecoveryTime(now);
            alarmEntity.setAlarmRecoveryType(AlarmRecoveryTypeEnum.SMART_RECOVERY.getCode());
            alarmEntity.setDealState(AlarmDealStateEnum.DEALED_ALARM.getStateCode());
            updateById(alarmEntity);
            // 把对应告警的redis删除
            String alarmKey1 = CommonUtil.getAlarmKey(alarmEntity.getAggregateCode(), Constant.REAL);
            String alarmKey2 = CommonUtil.getAlarmKey(alarmEntity.getAggregateCode(), Constant.TEMP);
            redisTemplate.delete(alarmKey1);
            redisTemplate.delete(alarmKey2);
            //通知处理人
            alarmNotificationService.pushNotice(alarmEntity);
        }


    }

    private void copyModelSnapshotInfo(AlarmEntity alarm, ModelSnapshot fobSnapshot) {
        if (fobSnapshot == null) {
            return;
        }
        // 工单
        alarm.setWorkOrderNumber(fobSnapshot.getWorkOrderNumber());
        alarm.setWorkOrderId(fobSnapshot.getWorkOrderId());
        // 设备
        alarm.setDeviceId(fobSnapshot.getDeviceId());
        alarm.setDeviceCode(fobSnapshot.getDeviceCode());
        alarm.setDeviceName(fobSnapshot.getDeviceName());
        // 工位
        alarm.setFid(fobSnapshot.getFid());
        alarm.setFcode(fobSnapshot.getFcode());
        alarm.setFname(fobSnapshot.getFname());
        alarm.setFmagName(fobSnapshot.getFmagName());
        alarm.setFmagNickName(fobSnapshot.getFmagNickname());
        alarm.setFmagPhone(fobSnapshot.getFmagPhone());
        alarm.setFimgUrl(fobSnapshot.getFimgUrl());
        alarm.setFaddr(fobSnapshot.getFplace());
        alarm.setFlat(fobSnapshot.getFlat());
        alarm.setFlng(fobSnapshot.getFlng());
        // 产线
        alarm.setProductionLineId(fobSnapshot.getProductionLineId());
        alarm.setProductionLineCode(fobSnapshot.getProductionLineCode());
        alarm.setProductionLineName(fobSnapshot.getProductionLineName());
        // 车间
        alarm.setGid(fobSnapshot.getGid());
        alarm.setGcode(fobSnapshot.getGcode());
        alarm.setGname(fobSnapshot.getGname());
        // 厂区
        alarm.setAid(fobSnapshot.getAid());
        alarm.setAname(fobSnapshot.getAname());
        alarm.setAcode(fobSnapshot.getAcode());
        alarm.setAaddr(fobSnapshot.getAplace());
        alarm.setAmagName(fobSnapshot.getAmagName());
        alarm.setAmagNickName(fobSnapshot.getAmagName());
        alarm.setAmagPhone(fobSnapshot.getAmagPhone());
        // 公司
        alarm.setCid(fobSnapshot.getCid());
        alarm.setCname(fobSnapshot.getCname());
        alarm.setCaddr(fobSnapshot.getCplace());
        alarm.setCmagName(fobSnapshot.getCmagName());
        alarm.setCmagNickName(fobSnapshot.getCmagNickname());
        alarm.setCmagPhone(fobSnapshot.getCmagPhone());
        // 查人名字
        List<String> originUsernames = Collections.singletonList(fobSnapshot.getDeviceMagName());
        List<String> usernames = originUsernames.stream().distinct().filter(Objects::nonNull).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(usernames)) {
            Map<String, String> userNameNickMap = sysUserService.getUserNameNickMap(usernames);
            alarm.setDeviceMagNickName(userNameNickMap.get(fobSnapshot.getDeviceMagName()));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AlarmEntity addByExceptionManager(AlarmInsertDTO dto) {
        initExceptionManagerDTO(dto);
        AlarmDefinitionEntity definition = checkAndGetDefinition(dto);
        // 类型
        AlarmClassifyEntity classifyEntity = alarmClassifyService.getById(definition.getAlarmClassifyId());
        //模型相关信息
        ModelSnapshot fobSnapshot = modelService.getModel(
                ModelSnapshot.builder()
                        .workOrderNumber(dto.getWorkOrderNumber())
                        .deviceId(dto.getDeviceId())
                        .build()
        );
        fobSnapshot.setInfluenceWorkHour(dto.getInfluenceWorkHour());
        //告警分类详情
        String alarmDetail = alarmClassifyService.getAlarmClassifyDetail(definition.getAlarmClassifyId(), fobSnapshot, null);
        Date now = new Date();
        // 自动生产告警编码
        String eventCodeId = codeFactory.getOrderNumber(workProperties.getAlarmHeader());
        String aggregateCode = Constant.MANUAL_ALARM + eventCodeId;
        String username = userAuthenService.getUsername();
        // 告警
        AlarmEntity alarmEntity = AlarmEntity.builder()
                // 定义
                .alarmLevel(definition.getAlarmLevel())
                .alarmLevelName(definition.getAlarmLevelName())
                .alarmDefinitionCode(definition.getAlarmDefinitionCode())
                .alarmDes(definition.getAlarmDefinitionName())
                // 类型
                .alarmClassifyId(classifyEntity.getAlarmClassifyId())
                .alarmClassifyName(classifyEntity.getAlarmClassifyName())
                .alarmClassifyCode(classifyEntity.getAlarmClassifyCode())
                // 其他
                .alarmCodeId(eventCodeId)
                .aggregateCode(aggregateCode)
                .alarmDetail(alarmDetail)
                .alarmAddType(AlarmAddTypeEnum.MANUAL.getCode())
                .alarmType(AlarmTypesEnum.FAULT_ALARM.getCode())
                .alarmReportPersonnel(username)
                .createBy(username)
                .alarmReportTime(now)
                .alarmTime(now)
                .createTime(now)
                // 用户传的
                .alarmExplain(dto.getExplain())
                .influenceWorkHour(dto.getInfluenceWorkHour())
                .isStopLine(dto.getIsStopLine())
                .dealName(dto.getDealName())
                .workOrderNumber(dto.getWorkOrderNumber())
                // 由于指定了处理人：告警状态为'处理中'
                .dealState(AlarmDealStateEnum.DEALING_ALARM.getStateCode())
                .startDealTime(now)
                // 这里其实是模板传递来的
                .improvementMeasure(dto.getImprovementMeasure())
                .build();
        copyModelSnapshotInfo(alarmEntity, fobSnapshot);

        // 入库
        save(alarmEntity);
        // 附件
        saveAppendix(alarmEntity.getAlarmId(), false, dto.getAppendixList());
        alarmNotificationService.pushNotice(alarmEntity);
        return alarmEntity;
    }

    private void noticeUser(String username, String dealName, AlarmEntity alarmEntity) {
        // 处理人为当前操作者时，不发消息
        if (StringUtils.isEmpty(dealName) || Objects.equals(username, dealName)) {
            return;
        }
        infoNoticeConfigService.sendMessage(
                Collections.singletonList(dealName),
                "发生异常[" + getExceptionInfo(alarmEntity) + "], 已指派给" + sysUserService.getNicknameByUsername(dealName),
                this.getAlarmListAppId(),
                defaultUrlParam(alarmEntity),
                null
        );
    }

    private String getExceptionInfo(AlarmEntity alarm) {
        if (alarm == null) {
            return null;
        }
        return alarm.getAlarmClassifyName() + "_" + alarm.getAlarmDes() + "_" + alarm.getAlarmCodeId();
    }

    @Override
    public void updateByExceptionManager(AlarmUpdateDTO dto) {
        initExceptionManagerDTO(dto);
        AlarmEntity alarm = getById(dto.getId());
        if (alarm == null) {
            throw new ResponseException("id：" + dto.getId() + "的告警记录未找到");
        }
        String preDealName = alarm.getDealName();
        AlarmDefinitionEntity definition = checkAndGetDefinition(dto);
        // 类型
        AlarmClassifyEntity classifyEntity = alarmClassifyService.getById(definition.getAlarmClassifyId());
        //模型相关信息
        ModelSnapshot fobSnapshot = modelService.getModel(ModelSnapshot.builder().workOrderNumber(dto.getWorkOrderNumber()).build());
        fobSnapshot.setInfluenceWorkHour(dto.getInfluenceWorkHour());
        //告警分类详情
        String alarmDetail = alarmClassifyService.getAlarmClassifyDetail(definition.getAlarmClassifyId(), fobSnapshot, null);
        // 定义
        alarm.setAlarmLevel(definition.getAlarmLevel());
        alarm.setAlarmLevelName(definition.getAlarmLevelName());
        alarm.setAlarmDefinitionCode(definition.getAlarmDefinitionCode());
        alarm.setAlarmDes(definition.getAlarmDefinitionName());
        // 类型
        alarm.setAlarmClassifyId(classifyEntity.getAlarmClassifyId());
        alarm.setAlarmClassifyName(classifyEntity.getAlarmClassifyName());
        alarm.setAlarmClassifyCode(classifyEntity.getAlarmClassifyCode());
        // 其他
        Date now = new Date();
        String username = userAuthenService.getUsername();
        alarm.setAlarmDetail(alarmDetail);
        alarm.setUpdateBy(username);
        alarm.setUpdateTime(now);
        alarm.setAlarmUpdateTime(now);
        // 用户传的
        alarm.setAlarmExplain(dto.getExplain());
        alarm.setInfluenceWorkHour(dto.getInfluenceWorkHour());
        alarm.setIsStopLine(dto.getIsStopLine());
        alarm.setDealName(dto.getDealName());
        // 由于指定了处理人：告警状态为'处理中'
        alarm.setDealState(AlarmDealStateEnum.DEALING_ALARM.getStateCode());
        alarm.setStartDealTime(now);
        // 这里其实是模板传递来的
        alarm.setImprovementMeasure(dto.getImprovementMeasure());
        this.updateById(alarm);
        saveAppendix(alarm.getAlarmId(), true, dto.getAppendixList());
    }

    private static void initExceptionManagerDTO(AlarmInsertDTO dto) {
        if (dto.getIsStopLine() == null) {
            dto.setIsStopLine(false);
        }
        if (dto.getInfluenceWorkHour() == null || dto.getInfluenceWorkHour() < 0) {
            dto.setInfluenceWorkHour(0d);
        }
    }

    private AlarmDefinitionEntity checkAndGetDefinition(AlarmInsertDTO dto) {
        // 传了工单时，需要检测
        if (!StringUtils.isEmpty(dto.getWorkOrderNumber())) {
            WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(dto.getWorkOrderNumber());
            if (workOrderEntity == null) {
                throw new ResponseException("工单号：" + dto.getWorkOrderNumber() + "不存在");
            }
        }
        SysUserEntity dealUser = sysUserService.selectByUsername(dto.getDealName());
        if (dealUser == null) {
            throw new ResponseException("处理人：" + dto.getDealName() + "不存在");
        }
        // 定义
        AlarmDefinitionEntity definition;
        if (StringUtils.isEmpty(dto.getDefinitionCode())) {
            definition = alarmDefinitionService.getDefaultDefinition(DefaultAlarmDefinitionEnum.UNKNOWN);
        } else {
            definition = alarmDefinitionService.getDefinitionByCode(dto.getDefinitionCode());
            if (definition == null) {
                throw new ResponseException(RespCodeEnum.EVENT_DEFINITION_NOT_FOUND);
            }
        }
        return definition;
    }

    private void saveAppendix(Integer alarmId, boolean deleteOld, List<AppendixInsertDTO> appendixList) {
        String relateId = String.valueOf(alarmId);
        String appendixType = AppendixTypeEnum.ALARM_APPENDIX.getCode();
        if (deleteOld) {
            appendixService.removeByRelateId(relateId, appendixType);
        }
        if (!CollectionUtils.isEmpty(appendixList)) {
            String username = userAuthenService.getUsername();
            List<AppendixEntity> appendixEntities = appendixList.stream().map(appendixDTO -> AppendixEntity.builder()
                    .fileName(appendixDTO.getFileName())
                    .filePath(appendixDTO.getFilePath())
                    .fileSize(appendixDTO.getFileSize())
                    .build()
            ).collect(Collectors.toList());
            appendixService.addAppendix(appendixEntities, AppendixTypeEnum.ALARM_APPENDIX, relateId, null, username);
        }
    }

    @Override
    public ExceptionManagerDetailVO exceptionDetail(Integer id) {
        AlarmEntity alarm = getById(id);
        if (alarm == null) {
            throw new ResponseException("未找到告警");
        }
        showStateAndName(Collections.singletonList(alarm));
        setAlarmAppendix(alarm);
        return buildExceptionManagerDetailVO(alarm);
    }

    private void setAlarmAppendix(AlarmEntity alarm) {
        alarm.setAppendixEntities(
                appendixService.listByRelateId(String.valueOf(alarm.getAlarmId()), AppendixTypeEnum.ALARM_APPENDIX.getCode())
        );
    }

    private ExceptionManagerDetailVO buildExceptionManagerDetailVO(AlarmEntity alarm) {
        return ExceptionManagerDetailVO.builder()
                .id(alarm.getAlarmId())
                .dealName(alarm.getDealName())
                .dealNickName(alarm.getDealNickName())
                .dealState(alarm.getDealState())
                .dealStateName(AlarmDealStateEnum.getNameByCode(alarm.getDealState()))
                .dealTime(alarm.getDealTime())
                .definitionCode(alarm.getAlarmDefinitionCode())
                .definitionName(Optional.ofNullable(alarm.getAlarmDefinitionEntity()).map(AlarmDefinitionEntity::getAlarmDefinitionName).orElse(null))
                .classifyName(alarm.getAlarmClassifyName())
                .classifyId(alarm.getAlarmClassifyId())
                .influenceWorkHour(alarm.getInfluenceWorkHour())
                .explain(alarm.getAlarmExplain())
                .isStopLine(alarm.getIsStopLine())
                .workOrderNumber(alarm.getWorkOrderNumber())
                .appendixList(alarm.getAppendixEntities())
                .reportTime(alarm.getAlarmTime())
                .type(ExceptionManagerEnum.ALARM.getName())
                .alarmReportPersonnel(alarm.getAlarmReportPersonnel())
                .alarmReportPersonnelNickName(alarm.getAlarmReportPersonnelNickName())
                .improvementMeasure(alarm.getImprovementMeasure())
                .principal(alarm.getPrincipal())
                .deviceId(alarm.getDeviceId())
                .deviceName(alarm.getDeviceName())
                .deviceCode(alarm.getDeviceCode())
                .productOrderNumber(alarm.getProductOrderNumber())
                .build();
    }

    @Override
    public List<ExceptionManagerDetailVO> listByExceptionManager(ExceptionManagerListDTO dto) {
        List<AlarmEntity> alarms = lambdaQuery()
                .eq(!StringUtils.isEmpty(dto.getWorkOrderNumber()), AlarmEntity::getWorkOrderNumber, dto.getWorkOrderNumber())
                .in(!CollectionUtils.isEmpty(dto.getWorkOrderNumberList()), AlarmEntity::getWorkOrderNumber, dto.getWorkOrderNumberList())
                .in(!CollectionUtils.isEmpty(dto.getClassifyIdList()), AlarmEntity::getAlarmClassifyId, dto.getClassifyIdList())
                .in(!CollectionUtils.isEmpty(dto.getDefinitionCodeList()), AlarmEntity::getAlarmDefinitionCode, dto.getDefinitionCodeList())
                .in(!CollectionUtils.isEmpty(dto.getDealStateList()), AlarmEntity::getDealState, dto.getDealStateList())
                .eq(Boolean.TRUE.equals(dto.getIsSelf()), AlarmEntity::getDealName, userAuthenService.getUsername())
                .eq(AlarmEntity::getAlarmAddType, AlarmAddTypeEnum.MANUAL.getCode())
                .list();
        showStateAndName(alarms);
        return alarms.stream()
                .map(this::buildExceptionManagerDetailVO)
                .collect(Collectors.toList());
    }

    private LambdaQueryWrapper<AlarmEntity> getWrapper(ExceptionManagerListDTO dto) {
        Date todayStart = DateUtil.formatToDate(new Date(), DateUtil.DATETIME_FORMAT_ZERO);
        Date todayEnd = DateUtil.addDate(todayStart, 1);
        LambdaQueryWrapper<AlarmEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .eq(dto.getWorkOrderNumber() != null, AlarmEntity::getWorkOrderNumber, dto.getWorkOrderNumber())
                .in(!CollectionUtils.isEmpty(dto.getClassifyIdList()), AlarmEntity::getAlarmClassifyId, dto.getClassifyIdList())
                .in(!CollectionUtils.isEmpty(dto.getDefinitionCodeList()), AlarmEntity::getAlarmDefinitionCode, dto.getDefinitionCodeList())
                .in(!CollectionUtils.isEmpty(dto.getDealStateList()), AlarmEntity::getDealState, dto.getDealStateList())
                .eq(Boolean.TRUE.equals(dto.getIsSelf()), AlarmEntity::getDealName, userAuthenService.getUsername())
                .eq(AlarmEntity::getAlarmAddType, AlarmAddTypeEnum.MANUAL.getCode())
                // 处理中 | 当日处理完成的
                .and(w -> w
                        .eq(AlarmEntity::getDealState, AlarmDealStateEnum.DEALING_ALARM.getStateCode())
                        .or(o -> o
                                .eq(AlarmEntity::getDealState, AlarmDealStateEnum.DEALED_ALARM.getStateCode())
                                .between(AlarmEntity::getDealTime, todayStart, todayEnd)
                        )
                )
                // 这里只有处理中-1, 处理完-2. (需求：处理中的优先展示)
                .orderByAsc(AlarmEntity::getDealState)
                .orderByAsc(AlarmEntity::getAlarmId);
        return wrapper;
    }

    @Override
    public Page<ExceptionManagerDetailVO> pageByExceptionManager(ExceptionManagerListDTO dto) {
        LambdaQueryWrapper<AlarmEntity> wrapper = getWrapper(dto);
        Page<AlarmEntity> page = this.page(dto.sortPage(), wrapper);
        List<AlarmEntity> alarms = page.getRecords();
        showStateAndName(alarms);
        List<ExceptionManagerDetailVO> record = alarms.stream()
                .map(this::buildExceptionManagerDetailVO)
                .collect(Collectors.toList());
        Page<ExceptionManagerDetailVO> resultPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        resultPage.setRecords(record);
        return resultPage;
    }

    @Override
    public void dealByExceptionManager(AlarmDealDTO dto) {
        AlarmEntity alarm = getById(dto.getId());
        if (alarm == null) {
            throw new ResponseException("未找到id:" + dto.getId() + "的告警记录");
        }
        if (AlarmDealStateEnum.DEALED_ALARM.getStateCode().equals(alarm.getDealState())) {
            throw new ResponseException("当前记录已处理");
        }

        String username = userAuthenService.getUsername();
        Date now = new Date();
        if (!Objects.equals(username, alarm.getDealName())) {
            throw new ResponseException("当前用户非指定处理人");
        }
        if (StringUtils.isEmpty(dto.getImprovementMeasure())) {
            throw new ResponseException("处理措施不可为空");
        }
        alarm.setImprovementMeasure(dto.getImprovementMeasure());
        // 负责人
        alarm.setPrincipal(dto.getPrincipal());
        // 其他状态
        alarm.setDealState(AlarmDealStateEnum.DEALED_ALARM.getStateCode());
        alarm.setAlarmType(AlarmTypesEnum.RECOVERY_ALARM.getCode());
        alarm.setAlarmRecoveryType(AlarmRecoveryTypeEnum.MANUAL_RECOVERY.getCode());
        alarm.setAlarmRecoveryTime(now);
        alarm.setUpdateTime(now);
        alarm.setDealTime(now);
        alarm.setUpdateBy(username);

        // 更新数据
        updateById(alarm);
        // 群发：流转通知
        String exceptionCost = DateUtil.getDatePoorDayHourMin(now, alarm.getAlarmReportTime());
        NoticeConfigBuilder noticeConfigBuilder = NoticeConfigBuilder.builder()
                .sendUsername(username)
                .workOrderNumber(alarm.getWorkOrderNumber())
                .lineId(alarm.getProductionLineId())
                .lineName(alarm.getProductionLineName())
                .exceptionDealName(alarm.getDealName())
                .exceptionExplain(alarm.getAlarmExplain())
                .exceptionInfo(getExceptionInfo(alarm))
                .exceptionCost(exceptionCost)
                .noticeType(NoticeTypeEnum.ALARM_DEAL_NOTICE.getCode())
                .build();
        infoNoticeConfigService.sendInfoNotice(noticeConfigBuilder);
    }

    @Override
    public void assignByExceptionManager(AlarmAssignDTO dto) {
        AlarmEntity alarm = getById(dto.getId());
        if (alarm == null) {
            throw new ResponseException("未找到id:" + dto.getId() + "的告警记录");
        }
        String dealName = dto.getDealName();
        SysUserEntity dealUser = sysUserService.selectByUsername(dealName);
        if (dealUser == null) {
            throw new ResponseException("处理人：" + dealName + "不存在");
        }
        String preDealName = alarm.getDealName();
        // 其他
        Date now = new Date();
        String username = userAuthenService.getUsername();
        alarm.setUpdateBy(username);
        alarm.setUpdateTime(now);
        alarm.setAlarmUpdateTime(now);
        // 用户传的
        alarm.setDealName(dealName);
        this.updateById(alarm);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handDeviceAlarm(DeviceEntity device, Integer state, WorkOrderEntity workOrder) {
        List<DefaultAlarmDefinitionEnum> alarmDefinitionEnums = new ArrayList<>();
        if (workOrder == null || !WorkOrderStateEnum.INVESTMENT.getCode().equals(workOrder.getState())) {
            // 生产设备为运行，但无生产工单在投产，进行发告警
            if (DevicesStateEnum.RUNNING.getCode() == state) {
                alarmDefinitionEnums.add(DefaultAlarmDefinitionEnum.DEVICE_RUN_NO_ORDER);
            }
        } else {
            if (DevicesStateEnum.STOP.getCode() == state) {
                // 生产设备为停机，但有生产工单在投产，进行发告警
                alarmDefinitionEnums.add(DefaultAlarmDefinitionEnum.DEVICE_STOP_HAS_ORDER);
            } else if (DevicesStateEnum.SUSPEND.getCode() == state) {
                // 生产设备为待机，但有生产工单在投产，进行发告警
                alarmDefinitionEnums.add(DefaultAlarmDefinitionEnum.DEVICE_SUSPEND_HAS_ORDER);
            }
            // 工单处于投产状态 && 工单完成率 > (工单对应物料的损耗率 + 105%),
            MaterialEntity material = materialService.getMaterialEntityByCode(workOrder.getMaterialCode());
            double loseRate = Math.min(Optional.ofNullable(material).map(MaterialEntity::getLoseRate).orElse(0d), 1);
            double progress = Optional.ofNullable(workOrder.getProgress()).orElse(0d);
            if (progress > loseRate + 1.05d) {
                alarmDefinitionEnums.add(DefaultAlarmDefinitionEnum.DEVICE_WORK_ORDER_OVERPRODUCTION);
            }
        }
        Date now = new Date();
        String workOrderNumber = Optional.ofNullable(workOrder).map(WorkOrderEntity::getWorkOrderNumber).orElse(null);
        // 每个设备唯一聚合码
        String aggregateCodeLeft = Constant.DEVICE_ORDER_ALARM + device.getDeviceCode();
        List<AlarmEntity> oldAlarms = lambdaQuery()
                .likeRight(AlarmEntity::getAggregateCode, aggregateCodeLeft)
                .eq(AlarmEntity::getAlarmType, AlarmTypesEnum.FAULT_ALARM.getCode())
                .orderByDesc(AlarmEntity::getAlarmId)
                .last("for update")
                .list();

        Map<String, DefaultAlarmDefinitionEnum> definitionCodeAlarmEnumMap = alarmDefinitionEnums.stream().collect(Collectors.toMap(DefaultAlarmDefinitionEnum::getDefinitionCode, Function.identity()));

        // 1. 旧告警包含在当前告警集合中
        //      1.1 工单一致, 更新时间
        //      1.2 工单不一致, 关闭旧的, 增加新的
        // 2. 旧告警不包含在当前告警集合中 -> 关闭旧告警
        // 3. 新出现的告警(旧的包含的), 新增
        for (AlarmEntity oldAlarm : oldAlarms) {
            oldAlarm.setUpdateTime(now);
            if (definitionCodeAlarmEnumMap.containsKey(oldAlarm.getAlarmDefinitionCode())) {
                if (!Objects.equals(oldAlarm.getWorkOrderNumber(), workOrderNumber)) {
                    // 工单改变了
                    closeOldAlarm(now, oldAlarm);
                    DefaultAlarmDefinitionEnum alarmDefinitionEnum = definitionCodeAlarmEnumMap.get(oldAlarm.getAlarmDefinitionCode());
                    addNewAlarm(device, now, workOrderNumber, aggregateCodeLeft, alarmDefinitionEnum);
                }
            } else {
                closeOldAlarm(now, oldAlarm);
            }
            updateById(oldAlarm);
        }
        Set<String> oldDefinitionCodeSet = oldAlarms.stream().map(AlarmEntity::getAlarmDefinitionCode).collect(Collectors.toSet());
        alarmDefinitionEnums.stream().filter(e -> !oldDefinitionCodeSet.contains(e.getDefinitionCode())).forEach(e -> {
            addNewAlarm(device, now, workOrderNumber, aggregateCodeLeft, e);
        });

    }

    private void addNewAlarm(DeviceEntity device, Date now, String workOrderNumber, String aggregateCodeLeft, DefaultAlarmDefinitionEnum alarmDefinitionEnum) {
        AlarmDefinitionEntity definition = alarmDefinitionService.getDefaultDefinition(alarmDefinitionEnum);
        DefaultAlarmClassifyEnum classifyEnum = alarmDefinitionEnum.getDefaultClassifyEnum();
        TargetAlarmLevelEnum alarmLevelEnum = alarmDefinitionEnum.getDefaultAlarmLevelEnum();
        // 自动生产告警编码
        String eventCodeId = codeFactory.getOrderNumber(workProperties.getAlarmHeader());
        String aggregateCode = aggregateCodeLeft + eventCodeId;
        // 告警
        AlarmEntity alarmEntity = AlarmEntity.builder()
                // 定义
                .alarmLevel(definition.getAlarmLevel())
                .alarmLevelName(definition.getAlarmLevelName())
                .alarmDefinitionCode(definition.getAlarmDefinitionCode())
                .alarmDes(definition.getAlarmDefinitionName())
                // 类型
                .alarmClassifyId(definition.getAlarmClassifyId())
                .alarmClassifyName(classifyEnum.getClassifyName())
                .alarmClassifyCode(classifyEnum.getClassifyCode())
                // 级别
                .alarmLevel(alarmLevelEnum.getLevelCode())
                .alarmLevelName(alarmLevelEnum.getLevelName())
                // 其他
                .alarmCodeId(eventCodeId)
                .aggregateCode(aggregateCode)
                .alarmAddType(AlarmAddTypeEnum.AUTO.getCode())
                .alarmType(AlarmTypesEnum.FAULT_ALARM.getCode())
                .alarmReportTime(now)
                .alarmTime(now)
                .createTime(now)
                .dealState(AlarmDealStateEnum.NOT_DEAL_ALARM.getStateCode())
                // 模型信息
                .workOrderNumber(workOrderNumber)
                .deviceId(device.getDeviceId())
                .fid(device.getFid())
                .productionLineId(device.getProductionLineId())
                .gid(device.getGid())
                .aid(device.getAid())
                .cid(device.getCid())
                .build();
        save(alarmEntity);
        alarmNotificationService.pushNotice(alarmEntity);
    }

    private void closeOldAlarm(Date now, AlarmEntity oldAlarm) {
        oldAlarm.setAlarmType(AlarmTypesEnum.RECOVERY_ALARM.getCode());
        oldAlarm.setAlarmRecoveryType(AlarmRecoveryTypeEnum.AUTOMATIC_RECOVERY.getCode());
        oldAlarm.setDealState(AlarmDealStateEnum.DEALED_ALARM.getStateCode());
        oldAlarm.setAlarmRecoveryTime(now);
        oldAlarm.setAlarmUpdateTime(now);
        alarmNotificationService.pushNotice(oldAlarm);
    }

    @Override
    public void dealAlarm(TargetModelEntity targetModel, TargetAlarmVO targetAlarm, Map<String, Object> targetData,
                          String aggregateCode, Map<String, TableEntity> fileCodeMap) {
        AlarmDefinitionEntity alarmDefinition = alarmDefinitionService.lambdaQuery().eq(AlarmDefinitionEntity::getAlarmDefinitionCode, targetAlarm.getAlarmDefinitionCode()).one();
        if (alarmDefinition == null) {
            log.warn("告警定义不存在，告警定义编码：{}. 本次不上报.", targetAlarm.getAlarmDefinitionCode());
            return;
        }
        // 类型
        AlarmClassifyEntity alarmClassify = alarmClassifyService.getById(alarmDefinition.getAlarmClassifyId());
        if (alarmClassify == null) {
            log.warn("告警分类不存在，告警分类名称：{}. 本次不上报.", alarmDefinition.getAlarmDefinitionName());
            return;
        }
        // 告警流水号
        String serialNumber = codeFactory.getOrderNumber(workProperties.getAlarmHeader());
        //判断告警流水是否重复
        judgeSerialNumberRepeat(serialNumber);
        Date now = new Date();
        // 告警
        AlarmEntity alarm = AlarmEntity.builder()
                // 定义
                .alarmLevel(alarmDefinition.getAlarmLevel())
                .alarmLevelName(alarmDefinition.getAlarmLevelName())
                .alarmDefinitionCode(alarmDefinition.getAlarmDefinitionCode())
                .alarmDes(alarmDefinition.getAlarmDefinitionName())
                .alarmCodeId(serialNumber)
                // 类型
                .alarmClassifyId(alarmClassify.getAlarmClassifyId())
                .alarmClassifyName(alarmClassify.getAlarmClassifyName())
                .alarmClassifyCode(alarmClassify.getAlarmClassifyCode())
                // 其他
                .aggregateCode(aggregateCode)
                .alarmAddType(AlarmAddTypeEnum.AUTO.getCode())
                .alarmType(AlarmTypesEnum.FAULT_ALARM.getCode())
                .alarmReportTime(now)
                .alarmTime(now)
                .createTime(now)
                // 用户传的
                .dealState(AlarmDealStateEnum.NOT_DEAL_ALARM.getStateCode())
                // 一些指标相关信息
                .alarmExplain("超出指标的阈值")
                .alarmValue(JacksonUtil.toJSONString(targetData))
                .build();
        //组装告警相关信息
        if (CollUtil.isNotEmpty(targetAlarm.getAlarmDetailList())) {
            List<Map<String, Object>> alarmDetailList = new ArrayList<>();
            targetAlarm.getAlarmDetailList().forEach(a -> {
                if (fileCodeMap.get(a) != null) {
                    Map<String, Object> alarmDetail = new HashMap<>();
                    alarmDetail.put("ename", fileCodeMap.get(a).getFieldCode());
                    alarmDetail.put("name", fileCodeMap.get(a).getFieldName());
                    alarmDetail.put("value", targetData.get(a) == null ? "无" : targetData.get(a));
                    alarmDetailList.add(alarmDetail);
                } else {
                    log.error("table_config表中告警字段不存在，告警定义编码：{}, 告警字段编码：{}", targetAlarm.getAlarmDefinitionCode(), a);
                }
            });
            alarm.setAlarmDetail(JSON.toJSONString(alarmDetailList));
        }
        aggregateAlarm(alarm);
        messagePushToKafkaService.pushNewMessage(alarm, Constants.KAFKA_METRICS_TOPIC, KafkaMessageTypeEnum.METRICS_GROUP_MESSAGE);
    }

    @Override
    public void perMinuteTrigger(PerMinute event) {
        // 当发现告警在一段时间内没有上报时，告警将被自动恢复
        this.smartRecoveryAlarm();
    }

    @Override
    @RedisCache(timeUnit = TimeUnit.MINUTES)
    public String getAlarmListAppId() {
        return jingZhiService.getAppid(AlarmService.ALARM_LIST_APPLICATION_ID);
    }

    @Override
    public Page<ExceptionManagerDetailVO> exceptionList(AlarmQueryDTO dto) {
        String sql = SqlUtil.getSql(dto);
        Page<AlarmEntity> page = this.baseMapper.getList(sql, dto.getPage());
        showStateAndName(page.getRecords());
        // 转换成VO
        List<ExceptionManagerDetailVO> list = page.getRecords().stream()
                .map(this::buildExceptionManagerDetailVO)
                .collect(Collectors.toList());
        Page<ExceptionManagerDetailVO> result = new Page<>();
        result.setCurrent(page.getCurrent());
        result.setSize(page.getSize());
        result.setTotal(page.getTotal());
        result.setPages(page.getPages());
        result.setRecords(list);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<Integer> batchAddExceptions(List<AlarmInsertDTO> list) {
        List<Integer> ids = new ArrayList<>();
        for (AlarmInsertDTO dto : list) {
            AlarmEntity alarmEntity = this.addByExceptionManager(dto);
            ids.add(alarmEntity.getAlarmId());
        }
        return ids;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateExceptions(List<AlarmUpdateDTO> list) {
        for (AlarmUpdateDTO dto : list) {
            this.updateByExceptionManager(dto);
        }
    }

    @Override
    public void updateAlarm(UpdateAlarmDTO dto) {
        if (StringUtils.isNotBlank(dto.getAlarmLevel())) {
            String alarmLevelName = TargetAlarmLevelEnum.getNameByCode(dto.getAlarmLevel());
            if (alarmLevelName == null) {
                throw new ResponseException("告警级别有误");
            }
            dto.setAlarmLevelName(alarmLevelName);
        }
        AlarmEntity alarm = this.getById(dto.getAlarmId());
        if (alarm == null) {
            throw new ResponseException("找不到该告警");
        }
        if (StringUtils.isNotBlank(dto.getHigherNotification())) {
            List<String> usernames = Arrays.stream(dto.getHigherNotification().split(Constant.SEP)).map(String::trim).collect(Collectors.toList());
            Map<String, String> userNameNickMap = sysUserService.getUserNameNickMap(usernames);
            for (String username : usernames) {
                if (!userNameNickMap.containsKey(username)) {
                    throw new ResponseException(String.format("用户:%s找不到", username));
                }
            }
            // 可能会去掉空格
            dto.setHigherNotification(usernames.stream().collect(Collectors.joining(Constant.SEP)));
        }
        Date now = new Date();
        this.lambdaUpdate().eq(AlarmEntity::getAlarmId, alarm.getAlarmId())
                .set(AlarmEntity::getUpdateBy, userAuthenService.getUsername())
                .set(AlarmEntity::getAlarmUpdateTime, now)
                .set(AlarmEntity::getUpdateTime, now)
                .set(StringUtils.isNotBlank(dto.getHigherNotification()), AlarmEntity::getHigherNotification, dto.getHigherNotification())
                .set(StringUtils.isNotBlank(dto.getAlarmLevel()), AlarmEntity::getAlarmLevel, dto.getAlarmLevel())
                .set(StringUtils.isNotBlank(dto.getAlarmLevel()), AlarmEntity::getAlarmLevelName, dto.getAlarmLevelName())
                .set(StringUtils.isNotBlank(dto.getAlarmLevel()), AlarmEntity::getLastUpgradeTime, now)
                .update();
    }

}
