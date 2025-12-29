package com.yelink.dfs.service.impl.target.device.yangzj;

/**
 * @author Shawn
 * @description: 一次灯检总数(灯检机)
 * @time 2021/5/26 17:08
 */
/*@Slf4j
@AllArgsConstructor
@Service(MethodConst.LAMP_INSPECTION_TOTAL_AUTO_COLLECT)
@ConditionalOnProperty(value = "factory", havingValue = "yzj", matchIfMissing = true)
public class LampInspectionTotalImpl implements MethodService {

    private static final String TARGET = "target";
    private static final String ALARM = "alarm";
    private DeviceMapper deviceMapper;
    private DeviceSensorMapper deviceSensorMapper;
    private IndicatorService indicatorService;
    private TargetThresholdCommonService targetThresholdCommonService;
    private TargetModelService targetModelService;
    private RedisService redisService;
    private FacilitiesService facilitiesService;
    private WorkOrderService workOrderService;
    private IotService iotService;
    private RedisTemplate<String, Object> redisTemplate;
    private AlarmService alarmService;
    private WorkPropertise workPropertise;
    private IotJobService iotJobService;


    @Async
    @Override
    public void deal(TargetModelEntity targetModel) {
        log.debug("lampInspectionTotalAutoCollect开始");
        //拿到对应模块下的所有设备
        QueryWrapper<DeviceEntity> qw = new QueryWrapper<>();
        qw.lambda().eq(DeviceEntity::getModelId, targetModel.getModelId());
        List<DeviceEntity> list = deviceMapper.selectList(qw);
        // 获取token
        String token;
        // 获取token
        try {
            token = iotService.getToken();
        } catch (Exception e) {
            log.error("获取iot的token失败", e);
            return;
        }
        // 获取该设备类型下的所有任务
        List<IotTask> allTask = iotService.getAllTask(token, workPropertise.getLampExaminersTopic());
        List<Integer> idList = allTask.stream().map(IotTask::getJobId).collect(Collectors.toList());

        for (DeviceEntity entity : list) {
            // 如果不存在任务，则在IOT平台上创建IOT设备，产品名称相同则不重复创建
            if (CollectionUtils.isEmpty(allTask)) {
                iotService.addIotDeviceData(token, workPropertise.getLampExaminersTopic(), entity.getDeviceCode());
            }
            dealDeviceCurrent(entity, token, idList);
        }

        // 删除移除操作后剩下的任务
        String joinIds = StringUtils.join(idList.toArray(), ",");
        try {
            iotService.removeTask(joinIds, token);
        } catch (Exception e) {
            log.error("kafka删除事件失败", e);
        }

    }

    *//**
     * 将设备记录数据插入各个指标记录表
     *
     * @param entity
     *//*
    private void dealDeviceCurrent(DeviceEntity entity, String token, List<Integer> idList) {
        // 查询设备是否关联工单，关联的工单是否为发放/投入状态
        List<WorkOrderEntity> workOrderEntities = getRunningWorkOrderList(entity);
        if (CollectionUtils.isEmpty(workOrderEntities)) {
            return;
        }
        workOrderEntities.forEach(workOrderEntity -> {

            String redisTargetKey = RedisKeyPrefix.WORK_ORDER_TARGET_TASK + workOrderEntity.getWorkOrderNumber();
            String redisAlarmKey = RedisKeyPrefix.WORK_ORDER_ALARM_TASK + workOrderEntity.getWorkOrderNumber();
            // 查询是否在任务中已经存在
            // 判断工单是否存在任务，不存在则添加任务
            try {
                QueryWrapper<IotJobEntity> queryWrapper = new QueryWrapper<>();
                queryWrapper.lambda().eq(IotJobEntity::getWorkOrderNumber, workOrderEntity.getWorkOrderNumber())
                        .eq(IotJobEntity::getDeviceCode, entity.getDeviceCode());
                List<IotJobEntity> list = iotJobService.list(queryWrapper);
                List<IotJobEntity> targetCollect = list.stream().filter(a -> a.getType().equals(TARGET)).collect(Collectors.toList());
                List<IotJobEntity> alarmCollect = list.stream().filter(a -> a.getType().equals(ALARM)).collect(Collectors.toList());
                log.debug("targetCollect:{}", targetCollect);
                log.debug("alarmCollect:{}", alarmCollect);
                if (CollectionUtils.isEmpty(targetCollect)) {
                    //没有任务，则创建任务
                    addTask(token, workOrderEntity, true, entity);
                } else {
                    // 判断Redis存在的任务状态是否未未启用状态，启用状态则更新工单任务ID，否则报警
                    updateWorkOrderTaskOrDealAlarm(token, redisTargetKey, entity, workOrderEntity, targetCollect.get(0).getJobId(), true);
                }
                if (CollectionUtils.isEmpty(alarmCollect)) {
                    //没有任务，则创建任务
                    addTask(token, workOrderEntity, false, entity);
                } else {
                    updateWorkOrderTaskOrDealAlarm(token, redisAlarmKey, entity, workOrderEntity, alarmCollect.get(0).getJobId(), false);
                }
                List<Integer> runningJobIdList = list.stream().map(IotJobEntity::getJobId).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(idList) && !CollectionUtils.isEmpty(runningJobIdList)) {
                    idList.removeAll(runningJobIdList);
                }
            } catch (IOException e) {
                log.error("调取IOT远程服务错误", e);
            }
        });

        String key = null;
        // 查到设备关联的采集设备
        List<SensorEntity> sensorEntities = deviceSensorMapper.getSensorByDeviceId(entity.getDeviceId());
        for (SensorEntity sensorEntity : sensorEntities) {
            if (sensorEntity != null && sensorEntity.getSensorType().equals(SensorTypeCodeEnum.LAMP_EXAMINERS.getCode())) {
                key = RedisKeyPrefix.DEVICE_SENSOR_VALUE + sensorEntity.getEui() + "_" + entity.getDeviceId();
            }
        }
        // 从Redis中获取采集数据
        String sensorValue = redisService.popData(key);
        if (StringUtils.isEmpty(sensorValue)) {
            return;
        }
        // 拿到需要处理的数据
        List<SensorValueTemplate> sensorValueTemplates = JSON.parseArray(sensorValue, SensorValueTemplate.class);
        for (SensorValueTemplate template : sensorValueTemplates) {
            String enName = template.getEname();
            IndicatorEntityDTO dto = indicatorService.getFieldNameAndTableName(enName);
            String fieldName = dto.getFieldName();
            String tableName = dto.getTableName();
            String dataVal = template.getValue();
            String batch = template.getBatch();
            Date time = new Date();
            try {
                // 插入数据
                indicatorService.addIndicator(tableName, entity.getDeviceId(), dataVal, time, batch);
                // 阈值判断
                LambdaQueryWrapper<TargetModelEntity> qw = new LambdaQueryWrapper<>();
                qw.eq(TargetModelEntity::getTargetName, template.getEname());
                TargetModelEntity one = targetModelService.getOne(qw);
                targetThresholdCommonService.judgeThreshold(one, dataVal, entity.getDeviceId(), entity.getDeviceCode());
            } catch (Exception e) {
                log.error("", e);
            }
        }
    }

    private void addTask(String token, WorkOrderEntity workOrderEntity, boolean addTargetJob, DeviceEntity deviceEntity) throws IOException {
        String path;
        String fileName = deviceEntity.getDeviceCode().replace(" ", "");
        if (addTargetJob) {
            // 去掉空格
            path = PathUtils.getAbsolutePath(this.getClass()) + "/" + fileName + "/LampTarget.json";
        } else {
            path = PathUtils.getAbsolutePath(this.getClass()) + "/" + fileName + "/LampAlarm.json";
        }
        //获取数据库前缀
        String databasePrefix = getDatabasePrefix(workOrderEntity, deviceEntity);
        Integer jobId = iotService.addTask(100, deviceEntity.getDeviceCode(), workPropertise.getLampExaminersTopic(), path, token, workOrderEntity.getWorkOrderName(), databasePrefix);
        if (jobId == null) {
            return;
        }
        IotJobEntity build = IotJobEntity.builder()
                .jobId(jobId)
                .deviceCode(deviceEntity.getDeviceCode())
                .workOrderNumber(workOrderEntity.getWorkOrderNumber())
                .type(addTargetJob ? TARGET : ALARM)
                .createTime(new Date())
                .build();
        //删除旧记录
        QueryWrapper<IotJobEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(IotJobEntity::getWorkOrderNumber, workOrderEntity.getWorkOrderNumber())
                .eq(IotJobEntity::getDeviceCode, deviceEntity.getDeviceCode())
                .eq(IotJobEntity::getType, addTargetJob ? TARGET : ALARM);
        iotJobService.remove(queryWrapper);
        iotJobService.save(build);
    }

    *//**
     * 解析备注，备注格式如：自动灯检机:2ml-zuoke,灯检一体机:2ml-zuoke szc
     * 将冒号前部分作为key，冒号后部分作为value
     * 兼容中英文逗号、冒号
     *
     * @param workOrderEntity
     * @param deviceEntity
     * @return
     *//*
    private static String getDatabasePrefix(WorkOrderEntity workOrderEntity, DeviceEntity deviceEntity) {
        String remark = workOrderEntity.getRemark();
        String[] split;
        if (remark.contains(Constant.CN_COMMA)) {
            split = remark.split(Constant.CN_COMMA);
        } else {
            split = remark.split(Constant.SEP);
        }
        Map<String, String> map = new HashMap<>(5);
        for (String s : split) {
            String[] pair;
            if (s.contains(Constant.CN_COLON)) {
                pair = s.split(Constant.CN_COLON);
            } else {
                pair = s.split(Constant.COLON);
            }
            if (pair.length > 1) {
                map.put(pair[0], pair[1]);
            }
        }
        String databasePrefix = map.get(deviceEntity.getDeviceName());
        if (StringUtils.isBlank(databasePrefix)) {
            return "";
        }
        return databasePrefix;
    }

    *//**
     * 查询设备是否关联工单，关联的工单是否为发放/投入状态
     *//*
    private List<WorkOrderEntity> getRunningWorkOrderList(DeviceEntity entity) {
        LambdaQueryWrapper<FacilitiesEntity> facWrapper = new LambdaQueryWrapper<>();
        facWrapper.eq(FacilitiesEntity::getFid, entity.getFid());
        FacilitiesEntity facEntity = facilitiesService.getOne(facWrapper);
        if (facEntity == null) {
            return null;
        }
        LambdaQueryWrapper<WorkOrderEntity> workOrderWrapper = new LambdaQueryWrapper<>();
        workOrderWrapper.eq(WorkOrderEntity::getLineId, facEntity.getProductionLineId());
        workOrderWrapper.and(wrapper -> wrapper.eq(WorkOrderEntity::getState, WorkOrderStateEnum.RELEASED.getCode())
                .or().eq(WorkOrderEntity::getState, WorkOrderStateEnum.INVESTMENT.getCode()));
        return workOrderService.list(workOrderWrapper);
    }

    *//**
     * 更新工单任务或者处理异常告警
     *//*
    private void updateWorkOrderTaskOrDealAlarm(String token, String redisKey, DeviceEntity deviceEntity,
                                                WorkOrderEntity workOrderEntity, Integer targetJobIdOrAlarmId, boolean addTargetJob) throws IOException {
        IotTask task = iotService.getTaskByJobId(targetJobIdOrAlarmId, token);
        log.info("请求iot查询任务状态,批次号：{}任务详情：{}", workOrderEntity.getWorkOrderNumber(), task);
        if (task == null) {
            addTask(token, workOrderEntity, addTargetJob, deviceEntity);
            return;
        }
        //如果不是开始状态
        if (!task.getStatus().equals(Constant.IOT_DEVICE_START)) {
            Object o = redisTemplate.opsForValue().get(redisKey);
            if (o != null) {
                if (addTargetJob) {
                    //第二次获取设备数据失败则报告警，重新添加新任务
                    List<SensorValueTemplate> list = new ArrayList<>();
                    list.add(SensorValueTemplate.builder().name("设备").ename("device").value(deviceEntity.getDeviceName()).unit("").build());
                    list.add(SensorValueTemplate.builder().name("批次").ename("batch").value(workOrderEntity.getWorkOrderName()).unit("").build());
                    // 状态未未启用状态，则报警
                    deviceEntity.setAlarmDesc("设备获数据失败，请检查物料号和批次号");
                    alarmService.dealKafkaAlarm(JSON.toJSONString(list), deviceEntity);
                }
                addTask(token, workOrderEntity, addTargetJob, deviceEntity);
            } else {
                redisTemplate.opsForValue().set(redisKey, targetJobIdOrAlarmId);
            }
        } else {
            redisTemplate.delete(redisKey);
        }
    }
}*/
