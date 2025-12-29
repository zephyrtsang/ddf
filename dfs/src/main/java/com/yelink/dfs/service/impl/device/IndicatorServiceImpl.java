package com.yelink.dfs.service.impl.device;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.CycleEnum;
import com.yelink.dfs.constant.ImportTypeEnum;
import com.yelink.dfs.constant.device.DevicesStateEnum;
import com.yelink.dfs.constant.mongodb.OperatorEnum;
import com.yelink.dfs.constant.mongodb.SortEnum;
import com.yelink.dfs.constant.product.CraftStateEnum;
import com.yelink.dfs.constant.screen.ScreenConstant;
import com.yelink.dfs.constant.target.TargetConst;
import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.DeviceMetricsDocument;
import com.yelink.dfs.entity.device.dto.DeviceMetricsQueueDTO;
import com.yelink.dfs.entity.device.dto.IndicatorDataDTO;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.device.dto.MetricsDocument;
import com.yelink.dfs.entity.energy.manage.DeviceEnergyConsumptionEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.CraftEntity;
import com.yelink.dfs.entity.product.ProcedureDeviceTargetReferenceEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.TargetThresholdEntity;
import com.yelink.dfs.entity.target.metrics.MetricsDeviceOeeEntity;
import com.yelink.dfs.entity.target.record.RecordDevicePauseEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceRunEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceStateEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceStopEntity;
import com.yelink.dfs.mapper.device.DeviceMapper;
import com.yelink.dfs.mapper.device.IndicatorMapper;
import com.yelink.dfs.mapper.model.FacilitiesMapper;
import com.yelink.dfs.mapper.order.WorkOrderMapper;
import com.yelink.dfs.mapper.product.CraftMapper;
import com.yelink.dfs.mapper.product.ProcedureDeviceTargetReferenceMapper;
import com.yelink.dfs.mapper.target.TargetThresholdMapper;
import com.yelink.dfs.open.v1.mongodb.dto.ConditionDTO;
import com.yelink.dfs.open.v1.mongodb.dto.SortDTO;
import com.yelink.dfs.service.common.ImportDataRecordService;
import com.yelink.dfs.service.common.ImportProgressService;
import com.yelink.dfs.service.common.RedisService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.device.IndicatorService;
import com.yelink.dfs.service.mongodb.MongodbService;
import com.yelink.dfs.service.order.OrderExecuteSeqService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfs.service.target.metrics.MetricsDeviceOeeService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RedisKeyPrefix;
import com.yelink.dfscommon.utils.ColumnUtil;
import com.yelink.dfscommon.utils.DataConversionUtil;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.inner.data.access.SensorValueTemplate;
import jakarta.annotation.PreDestroy;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.StopWatch;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.ArithmeticOperators;
import org.springframework.data.mongodb.core.aggregation.ConvertOperators;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.groupingBy;

/**
 * Service
 *
 * @author HuangXiaoCheng
 * @Date 2021-05-26 09:36
 */
@Slf4j
@Service
public class IndicatorServiceImpl implements IndicatorService, ApplicationRunner {

    public static final String DEVICE_METRICS_QUEUE = "DEVICE_METRICS_QUEUE";
    @Resource
    private IndicatorMapper indicatorMapper;
    @Resource
    private RedisService redisService;
    @Resource
    private RedisTemplate redisTemplate;
    @Resource
    private DeviceMapper deviceMapper;
    @Resource
    private FacilitiesMapper facilitiesMapper;
    @Resource
    private WorkOrderMapper workOrderMapper;
    @Resource
    private CraftMapper craftMapper;
    @Resource
    private ProcedureDeviceTargetReferenceMapper procedureDeviceTargetReferenceMapper;
    @Resource
    private TargetThresholdMapper targetThresholdMapper;
    @Resource
    private MongodbService mongodbService;
    @Resource
    private MetricsDeviceOeeService metricsDeviceOeeService;
    @Resource
    private MongoTemplate mongoTemplate;
    @Resource
    private OrderExecuteSeqService orderExecuteSeqService;
    @Resource
    private ImportProgressService importProgressService;
    @Resource
    private ImportDataRecordService importDataRecordService;
    @Resource
    private DeviceService deviceService;
    @Resource
    private TargetModelService targetModelService;
    @Lazy
    @Resource
    private WorkOrderService workOrderService;

    private static final String TIME = ColumnUtil.getField(MetricsDocument::getTime);
    private static final String BATCH = ColumnUtil.getField(MetricsDocument::getBatch);
    private static final String DEVICE_ID = ColumnUtil.getField(MetricsDocument::getDeviceId);
    private static final String DATA_VAL = ColumnUtil.getField(DeviceMetricsDocument::getVal);
    private static CopyOnWriteArrayList<String> collections = new CopyOnWriteArrayList<>();
    private volatile Boolean isRunning = true;

    /*@Override
    public Page<IndicatorEntityDTO> getDateList(Page page, String tableName, String fieldName, Integer deviceId, String startDate, String endDate, String workOrderNumber, String materialName) {
        return indicatorMapper.getListData(page, tableName, fieldName, deviceId, startDate, endDate, workOrderNumber, materialName);
    }*/

    @Override
    public Page<IndicatorEntityDTO> getDateList(Page page, String tableName, Integer deviceId, Date startDate, Date endDate, String workOrderNumber, String materialName) {
        List<ConditionDTO> conditions = new ArrayList<>();
        if (deviceId != null) {
            conditions.add(ConditionDTO.builder().field(DEVICE_ID).operator(OperatorEnum.is.name()).value(deviceId).build());
        }
        if (startDate != null) {
            conditions.add(ConditionDTO.builder().field(TIME).operator(OperatorEnum.gt.name()).value(startDate).build());
        }
        if (endDate != null) {
            conditions.add(ConditionDTO.builder().field(TIME).operator(OperatorEnum.lt.name()).value(endDate).build());
        }
        if (StringUtils.isNotBlank(workOrderNumber)) {
            conditions.add(ConditionDTO.builder().field(BATCH).operator(OperatorEnum.is.name()).value(workOrderNumber).build());
        }
        SortDTO sortDTO = SortDTO.builder().field(TIME).method(SortEnum.desc.name()).build();

        Page<Map> page1 = mongodbService.page(conditions, sortDTO, tableName, Long.valueOf(page.getCurrent()).intValue(), Long.valueOf(page.getSize()).intValue());
        //转成dto
        Page<IndicatorEntityDTO> page2 = new Page<>(page.getCurrent(), page.getSize(), page1.getTotal());
        List<IndicatorEntityDTO> indicatorEntityDTOS = JSON.parseArray(JSON.toJSONString(page1.getRecords()), IndicatorEntityDTO.class);
        for (IndicatorEntityDTO dto : indicatorEntityDTOS) {
            dto.setTime(DateUtil.formatDateTime(new Date(Long.parseLong(dto.getTime()))));
        }
        page2.setRecords(indicatorEntityDTOS);
        return page2;
    }


    /**
     * 通过指标名查询指标记录（按设备建表）
     *
     * @param page
     * @param tableName
     * @param targetName
     * @param startDate
     * @param endDate
     * @param workOrderNumber
     * @param materialName
     * @return
     */
    @Override
    public Page<IndicatorEntityDTO> getListByDeviceTable(Page page, String tableName, String targetName, String startDate, String endDate, String workOrderNumber, String materialName) {
        List<ConditionDTO> conditions = new ArrayList<>();
        if (StringUtils.isNotBlank(startDate)) {
            conditions.add(ConditionDTO.builder().field(TIME).operator(OperatorEnum.gt.name()).value(DateUtil.parseDateTime(startDate)).build());
        }
        if (StringUtils.isNotBlank(endDate)) {
            conditions.add(ConditionDTO.builder().field(TIME).operator(OperatorEnum.lt.name()).value(DateUtil.parseDateTime(endDate)).build());
        }
        if (StringUtils.isNotBlank(targetName)) {
            conditions.add(ConditionDTO.builder().field(ColumnUtil.getField(DeviceMetricsDocument::getKey))
                    .operator(OperatorEnum.is.name()).value(targetName).build());
        }
        if (StringUtils.isNotBlank(workOrderNumber)) {
            conditions.add(ConditionDTO.builder().field(ColumnUtil.getField(DeviceMetricsDocument::getWorkOrderNumber))
                    .operator(OperatorEnum.is.name()).value(workOrderNumber).build());
        }
        SortDTO sortDTO = SortDTO.builder().field(TIME).method(SortEnum.desc.name()).build();

        Page<Map> page1 = mongodbService.page(conditions, sortDTO, tableName, Long.valueOf(page.getCurrent()).intValue(), Long.valueOf(page.getSize()).intValue());
        //转成dto
        Page<IndicatorEntityDTO> page2 = new Page<>(page.getCurrent(), page.getSize(), page1.getTotal());

        List<DeviceMetricsDocument> deviceMetricsDocuments = JacksonUtil.convertArray(page1.getRecords(), DeviceMetricsDocument.class);
        List<IndicatorEntityDTO> indicatorEntityDTOS = deviceMetricsDocuments.stream().map(deviceMetricsDocument -> IndicatorEntityDTO.builder()
                .deviceId(deviceMetricsDocument.getDeviceId())
                .targetName(deviceMetricsDocument.getKey())
                .dataVal(deviceMetricsDocument.getVal())
                .time(DateUtil.formatDateTime(new Date(deviceMetricsDocument.getTime().getTime())))
                .batch(deviceMetricsDocument.getWorkOrderNumber())
                .build()
        ).collect(Collectors.toList());

        page2.setRecords(indicatorEntityDTOS);
        return page2;
    }

    /*@Override
    public int addIndicator(String tableName, String fieldName, Integer deviceId, String dataVal, Date time, String batch) {
        if (!this.tableIsExist(tableName)) {
            return 0;
        }
        int i;
        try {
            i = indicatorMapper.addIndicator(tableName, fieldName, deviceId, dataVal, time, batch);
        } catch (UncategorizedSQLException e) {
            //无分区时创建分区
            indicatorMapper.addPartition(tableName);
            i = indicatorMapper.addIndicator(tableName, fieldName, deviceId, dataVal, time, batch);
        }

        return i;
    }*/

    /*@Override
    public void addIndicator(String tableName, Integer deviceId, String dataVal, Date time, String batch) {
        //判断集合是否存在，先在内存判断，内存不存在则调用collectionExists判断，因为collectionExists判断比较慢
        //如果mongodb删除了集合，必须重启dfs，否则会导致自动创建普通集合
        if (!collections.contains(tableName)) {
            if (!mongoTemplate.collectionExists(tableName)) {
                mongodbService.createTimeSeriesDataBase(TIME, DEVICE_ID, tableName);
            }
            collections.add(tableName);
        }
        // 插入数据
        MetricsDocument metricsDoc = MetricsDocument.builder()
                .deviceId(deviceId).dataVal(dataVal).time(time).batch(batch).build();
        mongoTemplate.insert(metricsDoc, tableName);
    }*/

    @Override
    public void addBatchIndicator(String tableName, Integer deviceId, List<SensorValueTemplate> sensorValueTemplates, Date time, String batch) {
        //判断集合是否存在，先在内存判断，内存不存在则调用collectionExists判断，因为collectionExists判断比较慢
        //如果mongodb删除了集合，必须重启dfs，否则会导致自动创建普通集合
        if (!collections.contains(tableName)) {
            if (!mongoTemplate.collectionExists(tableName)) {
                mongodbService.createDeviceTimeSeriesDataBase(TIME, DEVICE_ID, tableName);
            }
            collections.add(tableName);
        }

        // 组装数据
        DeviceMetricsDocument metricsDoc = DeviceMetricsDocument.builder()
                .deviceId(deviceId).time(time).workOrderNumber(batch).build();
        HashMap<String, String> metrics = sensorValueTemplates.stream()
                .collect(Collectors.toMap(
                        SensorValueTemplate::getEname,  // key映射
                        SensorValueTemplate::getValue,  // value映射
                        (oldValue, newValue) -> oldValue,  // 重复key时保留旧值（可根据需求修改策略）
                        HashMap::new  // 显式指定返回HashMap
                ));
        DeviceMetricsQueueDTO metricsQueue = DeviceMetricsQueueDTO.builder()
                .metricsDoc(metricsDoc)
                .metrics(metrics)
                .tableName(tableName)
                .build();

        // 放入队列
        redisService.pushData(DEVICE_METRICS_QUEUE, JacksonUtil.toJSONString(metricsQueue));
    }

    public void startInsertMongodb() {
        Thread.ofVirtual().start(() -> {
            while (isRunning) {
                try {
                    // 从队列中获取数据
                    List<String> metricsQueues = redisService.popAllData(DEVICE_METRICS_QUEUE);
                    if (!CollectionUtils.isEmpty(metricsQueues)) {
                        batchInsert(metricsQueues);
                    }
                    Thread.sleep(200);
                } catch (Exception e) {
                    log.error("批量插入mongodb异常", e);
                }
            }
        });
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        startInsertMongodb();
    }

    // 提供停止方法
    @PreDestroy
    public void stopInsertMongodb() {
        isRunning = false;
    }

    private void batchInsert(List<String> metricsQueues) {
        // 批量插入数据
        List<DeviceMetricsQueueDTO> metricsQueueList = new ArrayList<>();
        for (String metricsQueue : metricsQueues) {
            metricsQueueList.add(JacksonUtil.parseObject(metricsQueue, DeviceMetricsQueueDTO.class));
        }

        //按设备分组
        Map<String, List<DeviceMetricsQueueDTO>> collect = metricsQueueList.stream().collect(groupingBy(DeviceMetricsQueueDTO::getTableName));
        //遍历设备，批量插入同一设备数据
        for (Map.Entry<String, List<DeviceMetricsQueueDTO>> entry : collect.entrySet()) {
            String tableName = entry.getKey();
            List<DeviceMetricsDocument> deviceMetricsDocumentList = new ArrayList<>();
            //遍历每次iot上报的数据
            long increment = 1;
            for (DeviceMetricsQueueDTO metricsQueue : entry.getValue()) {
                //设置mid，用于标识同一条消息的所有指标，时间戳作+2位redis自增数为mid
                long time = metricsQueue.getMetricsDoc().getTime().getTime() / 1000;
                String mid = time + String.format("%02d", increment);
                metricsQueue.getMetricsDoc().setMid(mid);
                increment++;
                //遍历每次上报的所有指标
                for (Map.Entry<String, String> metricsEntry : metricsQueue.getMetrics().entrySet()) {
                    DeviceMetricsDocument deviceMetricsDocument = JacksonUtil.convertObject(metricsQueue.getMetricsDoc(), DeviceMetricsDocument.class);
                    deviceMetricsDocument.setKey(metricsEntry.getKey());
                    deviceMetricsDocument.setVal(metricsEntry.getValue());
                    deviceMetricsDocumentList.add(deviceMetricsDocument);
                }
            }
            //按时间和mid排序
            deviceMetricsDocumentList = deviceMetricsDocumentList.stream()
                    .sorted(
                            Comparator.comparing(DeviceMetricsDocument::getTime)
                                    .thenComparing(DeviceMetricsDocument::getMid)
                    )
                    .collect(Collectors.toList());
            StopWatch watch = StopWatch.createStarted();
            mongoTemplate.insert(deviceMetricsDocumentList, tableName);
            log.info("批量插入" + deviceMetricsDocumentList.size() + " 记录耗时 " + watch.getTime() + " ms");
        }
    }

    /*@Override
    public List<IndicatorEntityDTO> getTenRecords(Integer deviceId, String targetName) {
        IndicatorEntityDTO dto = getFieldNameAndTableName(targetName);
        String fieldName = dto.getFieldName();
        String tableName = dto.getTableName();
        return indicatorMapper.getTenRecords(deviceId, tableName, fieldName, new Date());
    }*/

    @Override
    public List<IndicatorEntityDTO> getTenRecords(String targetName, String tableName) {
        Date now = new Date();
//        IndicatorEntityDTO dto = getFieldNameAndTableName(targetName);
        return getTimeRecordsByConditions(targetName, tableName, DateUtil.addMin(now, -10), now, null,
                Sort.by(Sort.Order.asc(TIME)));
    }

/*    @Override
    public List<IndicatorEntityDTO> getTenRecordsByGrid(Integer gridId, String targetName) {
        IndicatorEntityDTO dto = getFieldNameAndTableName(targetName);
        String fieldName = dto.getFieldName();
        String tableName = dto.getTableName();
        return indicatorMapper.getTenRecordsByGrid(gridId, tableName, fieldName, new Date());
    }*/


    @Override
    public List<IndicatorEntityDTO> getRecordInmMinute(String deviceCode, String targetName) {
        Date date = new Date();
//        List<IndicatorEntityDTO> indicatorEntityDTOList = indicatorMapper.getRecordInmMinute(deviceId, tableName, fieldName, date);
        String tableName = this.getTableName(deviceCode);
        List<IndicatorEntityDTO> indicatorEntityDTOList = getTimeRecordsByConditions(targetName, tableName, DateUtil.addMin(date, -60), date, null,
                Sort.by(Sort.Order.asc(TIME)));
        //按分钟分组
        LinkedHashMap<String, List<IndicatorEntityDTO>> collect = indicatorEntityDTOList.stream()
                .collect(groupingBy(o -> DateUtil.parseToString(o.getTime(), DateUtil.DATETIME_FORMAT, DateUtil.DATETIME_FORMAT_MIN), LinkedHashMap::new, Collectors.toList()));

        //补全每分钟为空的数据
        for (int i = 0; i < 60; i++) {
            Date dateTemp = DateUtil.addMin(date, 0 - i);
            String dateTempString = DateUtil.format(dateTemp, DateUtil.DATETIME_FORMAT_MIN);
            if (!collect.containsKey(dateTempString)) {
                List<IndicatorEntityDTO> listTemp = new ArrayList<>();
                listTemp.add(IndicatorEntityDTO.builder().dataVal(null).time(dateTempString).build());
                collect.put(dateTempString, listTemp);
            }
        }
        //取每组最后一条数据
        List<IndicatorEntityDTO> resultList = collect.values().stream().map(listv -> listv.get(listv.size() - 1)).sorted(Comparator.comparing(IndicatorEntityDTO::getTime)).collect(Collectors.toList());
        //判断是否是数据采集遗漏，是的话自动拿上一个点补值
        for (int i = 0; i < 60; i++) {
            //第一个点为空则找后面的点值
            if (i == 0 && resultList.get(i).getDataVal() == null) {
                resultList.get(i).setDataVal(Constants.ZERO);
                for (int j = 1; j <= 3; j++) {
                    if (resultList.get(i + j).getDataVal() != null) {
                        resultList.get(i).setDataVal(resultList.get(i + j).getDataVal());
                        break;
                    }
                }
            } else if (i > 0 && i < 57 && resultList.get(i).getDataVal() == null) {
                //如果上一个点为0则不用判断了，直接为0
                if (Constants.ZERO.equals(resultList.get(i - 1).getDataVal())) {
                    resultList.get(i).setDataVal(Constants.ZERO);
                } else {
                    resultList.get(i).setDataVal(Constants.ZERO);
                    for (int j = 1; j <= 3; j++) {
                        if (resultList.get(i + j).getDataVal() != null) {
                            resultList.get(i).setDataVal(resultList.get(i - 1).getDataVal());
                            break;
                        }
                    }
                }
                //最后三个点为空的话无需判断，直接拿前一个值
            } else if (i >= 57 && resultList.get(i).getDataVal() == null) {
                resultList.get(i).setDataVal(resultList.get(i - 1).getDataVal());
            }
        }
        return resultList;
    }

    @Override
    public List<IndicatorEntityDTO> getLatestFiveBatchOnTargetName(Integer deviceId, String targetName) {
        List<IndicatorEntityDTO> list = new ArrayList<>();
        IndicatorEntityDTO dto = getFieldNameAndTableName(targetName);
        String fieldName = dto.getFieldName();
        String tableName = dto.getTableName();
        // 查询该设备的所有批次号 TODO
        List<String> batchs = indicatorMapper.getBatchByDeviceId(deviceId, tableName);
        for (String batch : batchs) {
            // 取最新一条数据 TODO
            IndicatorEntityDTO dataByBatch = indicatorMapper.getDataByBatch(deviceId, tableName, fieldName, batch);
            list.add(dataByBatch);
        }
        // 取最新的五条批次号
        return list.stream().sorted(Comparator.comparing(IndicatorEntityDTO::getTime).reversed()).collect(Collectors.toList());
    }


    @Override
    public Map<String, String> getReference(Integer deviceId, String targetName) {
        Map<String, String> map = new HashMap<>(8);
        //找到设备表
        DeviceEntity deviceEntity = deviceMapper.selectById(deviceId);
        Integer modelId = deviceEntity.getModelId();
        //找到对应设施表
        FacilitiesEntity facilitiesEntity = facilitiesMapper.selectById(deviceEntity.getFid());
        if (facilitiesEntity == null) {
            getTargetModelRef(deviceId, targetName, map);
            return map;
        }
        //找到对应正在投入的工单
        String workOrderNumber = orderExecuteSeqService.getCalOrderByLineId(facilitiesEntity.getProductionLineId());
        WorkOrderEntity workOrderEntity = null;
        if (StringUtils.isNotBlank(workOrderNumber)) {
            LambdaQueryWrapper<WorkOrderEntity> workOrderWrapper = new LambdaQueryWrapper<>();
            workOrderWrapper.eq(WorkOrderEntity::getWorkOrderNumber, workOrderNumber);
            workOrderEntity = workOrderMapper.selectOne(workOrderWrapper);
        }
        if (workOrderEntity == null) {
            getTargetModelRef(deviceId, targetName, map);
            return map;
        }
        //找到对应工艺
        LambdaQueryWrapper<CraftEntity> craftLambdaQueryWrapper = new LambdaQueryWrapper<>();
        craftLambdaQueryWrapper.eq(CraftEntity::getMaterialCode, workOrderEntity.getMaterialCode())
                .eq(CraftEntity::getState, CraftStateEnum.RELEASED.getCode())
                .orderByDesc(CraftEntity::getCreateTime)
                .orderByDesc(CraftEntity::getCraftId)
                .last("limit 1");
        CraftEntity craftEntity = craftMapper.selectOne(craftLambdaQueryWrapper);
        if (craftEntity == null) {
            getTargetModelRef(deviceId, targetName, map);
            return map;
        }
        Integer craftId = craftEntity.getCraftId();
        //找到参考值
        LambdaQueryWrapper<ProcedureDeviceTargetReferenceEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureDeviceTargetReferenceEntity::getCraftId, craftId);
        wrapper.eq(ProcedureDeviceTargetReferenceEntity::getDeviceModelId, modelId);
        wrapper.eq(ProcedureDeviceTargetReferenceEntity::getTargetName, targetName);
        wrapper.orderByDesc(ProcedureDeviceTargetReferenceEntity::getUpdateTime)
                .orderByDesc(ProcedureDeviceTargetReferenceEntity::getId);
        wrapper.last("limit 1");
        ProcedureDeviceTargetReferenceEntity entity = procedureDeviceTargetReferenceMapper.selectOne(wrapper);
        //如果为空去指标阈值表获取参考值
        if (entity == null) {
            getTargetModelRef(deviceId, targetName, map);
            return map;
        } else {
            map.put(ScreenConstant.REFERENCE_UPPER, entity.getReferenceUpper());
            map.put(ScreenConstant.REFERENCE_LOWER, entity.getReferenceLower());
            map.put(ScreenConstant.REFERENCE_VAL, entity.getReferenceVal());
        }
        return map;
    }

    /**
     * 获取工厂指标参考值
     */
    private void getTargetModelRef(Integer deviceId, String targetName, Map<String, String> map) {
        LambdaQueryWrapper<TargetThresholdEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TargetThresholdEntity::getTargetName, targetName)
                .eq(TargetThresholdEntity::getInstanceId, deviceId);
        TargetThresholdEntity targetThresholdEntity = targetThresholdMapper.selectOne(queryWrapper);
        //找不到阈值
        if (targetThresholdEntity == null) {
            return;
        }
        map.put(ScreenConstant.REFERENCE_UPPER, targetThresholdEntity.getUpperLimit() == null ? null : String.valueOf(targetThresholdEntity.getUpperLimit()));
        map.put(ScreenConstant.REFERENCE_LOWER, targetThresholdEntity.getLowerLimit() == null ? null : String.valueOf(targetThresholdEntity.getLowerLimit()));
        map.put(ScreenConstant.REFERENCE_VAL, targetThresholdEntity.getReferenceValue() == null ? null : String.valueOf(targetThresholdEntity.getReferenceValue()));
    }


    private List<IndicatorEntityDTO> getTimeRecordsByConditions(String targetName, String tableName, Date startDate, Date endDate, String[] batches, Sort sort) {
        Query query = new Query();
        query.addCriteria(Criteria.where(ColumnUtil.getField(DeviceMetricsDocument::getKey)).is(targetName));
        if (batches != null && batches.length > 0) {
            query.addCriteria(Criteria.where(ColumnUtil.getField(DeviceMetricsDocument::getWorkOrderNumber)).in(batches));
        }
        getTimeConditions(query, startDate, endDate);
        query.with(sort);

        List<DeviceMetricsDocument> result = mongoTemplate.find(query, DeviceMetricsDocument.class, tableName);
        List<IndicatorEntityDTO> indicatorEntityDTOS = result.stream().map(deviceMetricsDocument -> IndicatorEntityDTO.builder()
                .deviceId(deviceMetricsDocument.getDeviceId())
                .targetName(deviceMetricsDocument.getKey())
                .dataVal(deviceMetricsDocument.getVal())
                .time(DateUtil.formatDateTime(new Date(deviceMetricsDocument.getTime().getTime())))
                .batch(deviceMetricsDocument.getWorkOrderNumber())
                .build()
        ).collect(Collectors.toList());

        return indicatorEntityDTOS;
    }

    private void getTimeConditions(Query query, Date startDate, Date endDate) {
        if (startDate == null && endDate == null) {
            return;
        }
        if (startDate != null && endDate != null) {
            query.addCriteria(Criteria.where(TIME).gte(startDate).andOperator(Criteria.where(TIME).lte(endDate)));
        } else if (startDate != null) {
            query.addCriteria(Criteria.where(TIME).gte(startDate));
        } else {
            query.addCriteria(Criteria.where(TIME).lte(endDate));
        }
    }


    @Override
    public List<IndicatorEntityDTO> getIndicatorEntityByCycle(String targetName, String tableName, String startDate, String endDate, Integer cycle, String[] batches) {
        if (cycle == CycleEnum.ONE_MIN.getCode()) {
            //原始值数据
            return getTimeRecordsByConditions(targetName, tableName, DateUtil.parseDateTime(startDate), DateUtil.parseDateTime(endDate), batches, Sort.by(Sort.Order.asc(TIME)));
        } else if (cycle == CycleEnum.FIVE_MIN.getCode()) {
            //五分钟数据
            return getMinRecords(targetName, tableName, startDate, endDate, batches, 5);
        } else if (cycle == CycleEnum.TWENTY_MIN.getCode()) {
            //20分钟指标数据
            return getMinRecords(targetName, tableName, startDate, endDate, batches, 20);
        } else if (cycle == CycleEnum.ONE_HOURS.getCode()) {
            //1小时指标数据
            return getMinRecords(targetName, tableName, startDate, endDate, batches, 60);
        } else if (cycle == CycleEnum.ONE_DAY.getCode()) {
            //1天指标数据
            return getMinRecords(targetName, tableName, startDate, endDate, batches, 60 * 24);
        }
        return new ArrayList<>();
    }


    private List<IndicatorEntityDTO> getMinRecords(String targetName, String tableName, String startDate, String endDate, String[] batches, Integer interval) {
        Criteria criteria = Criteria.where(TIME).gte(DateUtil.parseDateTime(startDate)).lte(DateUtil.parseDateTime(endDate))
                .and(ColumnUtil.getField(DeviceMetricsDocument::getKey)).is(targetName);
        if (batches != null && batches.length > 0) {
            criteria.andOperator(Criteria.where(ColumnUtil.getField(DeviceMetricsDocument::getWorkOrderNumber)).in(batches));
        }
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(criteria),
                Aggregation.project()
                        .and(ConvertOperators.ToDate.toDate(
                                ArithmeticOperators.Subtract.valueOf(ConvertOperators.ToLong.toLong("$" + TIME))
                                        .subtract(
                                                ArithmeticOperators.Mod.valueOf(ConvertOperators.ToLong.toLong("$" + TIME)).mod(interval * 60 * 1000)
                                        )
                        )).as("granularity")
                        .and(ConvertOperators.ToDouble.toDouble("$" + DATA_VAL)).as(DATA_VAL),
                Aggregation.group("granularity")
                        .first(DATA_VAL).as(DATA_VAL),
                Aggregation.sort(Sort.Direction.ASC, "_id")
        );
        List<IndicatorEntityDTO> mappedResults = mongoTemplate.aggregate(aggregation, tableName, IndicatorEntityDTO.class)
                .getMappedResults();
        for (IndicatorEntityDTO dto : mappedResults) {
            if (StringUtils.isNotBlank(dto.getId())) {
                dto.setTime(DateUtil.formatDateTime(DateUtil.parseTimeZone(dto.getId())));
            }
            dto.setId(null);
        }

        return mappedResults;
    }

    @Override
    public List<IndicatorEntityDTO> getDayRecords(String targetName, String tableName) {
        Date now = new Date();
        return getTimeRecordsByConditions(targetName, tableName, DateUtil.addMin(now, -10), now, null,
                Sort.by(Sort.Order.asc(TIME)));
    }

    private IndicatorEntityDTO getOneRecord(Integer deviceId, String tableName, Date startDate, Date endDate, String batch, Sort sort) {
        Query query = new Query().limit(1);
        query.addCriteria(Criteria.where(DEVICE_ID).is(deviceId));
        getTimeConditions(query, startDate, endDate);

        if (StringUtils.isNotBlank(batch)) {
            query.addCriteria(Criteria.where(BATCH).is(batch));
        }
        query.with(sort);
        IndicatorEntityDTO one = mongoTemplate.findOne(query, IndicatorEntityDTO.class, tableName);
        if (one != null && StringUtils.isNotBlank(one.getTime())) {
            one.setTime(DateUtil.formatDateTime(DateUtil.parseTimeZone(one.getTime())));
        }
        return one;
    }

/*    @Override
    public IndicatorEntityDTO getNewVal(String tableName, String fieldName, Integer deviceId) {
        if (!this.tableIsExist(tableName)) {
            return null;
        }
        return indicatorMapper.getNewVal(tableName, fieldName, deviceId);
    }*/

    @Override
    public IndicatorEntityDTO getNewVal(String tableName, String fieldName, Integer deviceId) {
        return getOneRecord(deviceId, tableName, null, null, null, Sort.by(Sort.Order.desc(TIME)));
    }

/*    @Override
    public IndicatorEntityDTO getNewValByTime(String tableName, String fieldName, Integer deviceId, Date time) {
        if (!this.tableIsExist(tableName)) {
            return null;
        }
        return indicatorMapper.getNewValByTime(tableName, fieldName, deviceId, time);
    }*/

    @Override
    public IndicatorEntityDTO getNewValByTime(String tableName, String fieldName, Integer deviceId, Date time) {
        return getOneRecord(deviceId, tableName, null, time, null, Sort.by(Sort.Order.desc(TIME)));
    }

/*    @Override
    public IndicatorEntityDTO getLatestValByTimeRange(String tableName, String fieldName, Integer deviceId, Date timeDateStart, Date timeDateEnd) {
        if (!this.tableIsExist(tableName)) {
            return null;
        }
        return indicatorMapper.getLatestValByTimeRange(tableName, fieldName, deviceId, timeDateStart, timeDateEnd);
    }*/

    @Override
    public IndicatorEntityDTO getLatestValByTimeRange(String tableName, String fieldName, Integer deviceId, Date timeDateStart, Date timeDateEnd) {
        return getOneRecord(deviceId, tableName, timeDateStart, timeDateEnd, null, Sort.by(Sort.Order.desc(TIME)));
    }

/*    @Override
    public IndicatorEntityDTO getNewValByBatch(String targetName, Integer deviceId, String batch) {
        IndicatorEntityDTO dto = getFieldNameAndTableName(targetName);
        String fieldName = dto.getFieldName();
        String tableName = dto.getTableName();
        return indicatorMapper.getNewValByBatch(tableName, fieldName, deviceId, batch);
    }*/

    @Override
    public IndicatorEntityDTO getNewValByBatch(String targetName, Integer deviceId, String batch) {
        IndicatorEntityDTO dto = getFieldNameAndTableName(targetName);
        String tableName = dto.getTableName();
        return getOneRecord(deviceId, tableName, null, null, batch, Sort.by(Sort.Order.desc(TIME)));
    }

    /*   @Override
       public List<IndicatorEntityDTO> getRealTimeRecords(Integer deviceId, String tableName, String fieldName, String[] batchs) {
           if (!this.tableIsExist(tableName)) {
               return null;
           }
           return indicatorMapper.getRealTimeRecords(deviceId, tableName, fieldName, batchs, new Date());
       }*/

/*    @Override
    public List<IndicatorEntityDTO> getRealTimeRecords(Integer deviceId, String tableName, String fieldName, String[] batchs) {
        return getTimeRecordsByConditions(deviceId, tableName, DateUtil.addMin(new Date(), -10), null, batchs, Sort.by(Sort.Order.desc(TIME)));
    }*/

/*    @Override
    public List<IndicatorEntityDTO> getMoreBatchRecords(Integer deviceId, String tableName, String fieldName, String batch) {
        if (!this.tableIsExist(tableName)) {
            return null;
        }
        return indicatorMapper.getMoreBatchRecords(deviceId, tableName, fieldName, batch);
    }*/

    @Override
    public List<IndicatorEntityDTO> getMoreBatchRecords(String targetName, String tableName, String batch) {
        String[] batches = {batch};
        return getTimeRecordsByConditions(targetName, tableName, null, null, batches, Sort.by(Sort.Order.asc(TIME)));
    }

    // TODO
    @Override
    public void updateRecord(Integer deviceId, String tableName, String fieldName, String batch, String startDate, String endDate) {
        if (!this.tableIsExist(tableName)) {
            return;
        }
        indicatorMapper.updateRecord(deviceId, tableName, fieldName, batch, startDate, endDate);
    }

    // TODO
    @Override
    public void deleteRecord(Integer deviceId, String tableName, String fieldName, String batch, String startDate, String endDate) {
        if (!this.tableIsExist(tableName)) {
            return;
        }
        indicatorMapper.deleteBatchRecord(deviceId, tableName, fieldName, batch, startDate, endDate);
    }

    @Override
    public List<IndicatorEntityDTO> getComparisonRecord(Integer deviceId, String tableName, String fieldName) {
        if (!this.tableIsExist(tableName)) {
            return null;
        }
        return indicatorMapper.getComparisonRecord(deviceId, tableName, fieldName, new Date());
    }

    @Override
    public List<IndicatorEntityDTO> getTargetRecords(Integer deviceId, String targetName, Integer limit, Date startTime) {
        IndicatorEntityDTO dto = getFieldNameAndTableName(targetName);
        String fieldName = dto.getFieldName();
        String tableName = dto.getTableName();
        if (!this.tableIsExist(tableName)) {
            return null;
        }
        return indicatorMapper.getTargetRecords(deviceId, tableName, fieldName, limit, startTime);
    }

/*    @Override
    public Page<IndicatorEntityDTO> getStateDateList(Page page, Integer deviceId) {
        Page<IndicatorEntityDTO> dtoPage = indicatorMapper.getStateDateList(page, deviceId);
        dtoPage.getRecords().forEach(indicatorEntityDTO -> indicatorEntityDTO.setDataVal(DevicesStateEnum.getNameByCode(Integer.parseInt(indicatorEntityDTO.getDataVal()))));
        return dtoPage;
    }*/

    @Override
    public Page<IndicatorEntityDTO> getStateDateList(Page page, Integer deviceId, Date startDate, Date endDate) {
        IndicatorEntityDTO dto = getFieldNameAndTableName(TargetConst.DEVICE_STATE);
        String tableName = dto.getTableName();
        Page<IndicatorEntityDTO> dtoPage = this.getDateList(page, tableName, deviceId, startDate, endDate, null, null);
        for (IndicatorEntityDTO record : dtoPage.getRecords()) {
            if (StringUtils.isNotBlank(record.getDataVal())) {
                record.setDataVal(DevicesStateEnum.getNameByCode(Integer.parseInt(record.getDataVal())));
            }
        }
        return dtoPage;
    }

    //todo
    @Override
    public String getBatchByTime(String tableName, String theSterilizationEndTime, Integer deviceId) {
        Date time = DateUtil.parse(theSterilizationEndTime, DateUtil.DATETIME_FORMAT);
        return indicatorMapper.getBatchByTime(tableName, time, deviceId);
    }


    @Override
    public IndicatorEntityDTO getToDayRunRecordList(Integer deviceId) {
        return indicatorMapper.getToDayRunRecordList(deviceId, new Date());
    }

    /*@Override
    public IndicatorEntityDTO getToDayRunRecordList(Integer deviceId) {
        Query query = new Query().limit(1);
        query.addCriteria(Criteria.where(DEVICE_ID).is(deviceId));
        query.addCriteria(Criteria.where(TIME).is(dictService.getRecordDate(new Date())));
        query.with(Sort.by(Sort.Order.desc(TIME)));
        IndicatorEntityDTO one = mongoTemplate.findOne(query, IndicatorEntityDTO.class, ColumnUtil.getTableName(new RecordDeviceRunEntity()));
        if (one != null && StringUtils.isNotBlank(one.getTime())) {
            one.setTime(DateUtil.formatDateTime(DateUtil.parseTimeZone(one.getTime())));
        }
        return one;
    }*/

    /*@Override
    public IndicatorEntityDTO getRecentValue(Integer deviceId, String tableName, String fieldName, String startDate, String endDate, Boolean isFirst) {
        return indicatorMapper.getRecentValue(deviceId, tableName, fieldName, startDate, endDate, isFirst);
    }*/

    @Override
    public IndicatorEntityDTO getRecentValue(Integer deviceId, String tableName, String fieldName, String startDate, String endDate, Boolean isFirst) {
        Sort sort;
        if (isFirst) {
            sort = Sort.by(Sort.Order.asc(TIME));
        } else {
            sort = Sort.by(Sort.Order.desc(TIME));
        }
        return getOneRecord(deviceId, tableName, DateUtil.parseDateTime(startDate), DateUtil.parseDateTime(endDate), null, sort);
    }

    /*@Override
    public IndicatorEntityDTO getFarthestValue(Integer deviceId, String tableName, String fieldName, String startDate, String endDate, Boolean isFirst) {
        return indicatorMapper.getFarthestValue(deviceId, tableName, fieldName, startDate, endDate, isFirst);
    }*/

    @Override
    public IndicatorEntityDTO getFarthestValue(Integer deviceId, String tableName, String fieldName, String startDate, String endDate, Boolean isFirst) {
        Sort sort;
        if (isFirst) {
            sort = Sort.by(Sort.Order.desc(TIME));
        } else {
            sort = Sort.by(Sort.Order.asc(TIME));
        }
        return getOneRecord(deviceId, tableName, DateUtil.parseDateTime(startDate), DateUtil.parseDateTime(endDate), null, sort);
    }

    //todo
    @Override
    public IndicatorEntityDTO getMaxValue(Integer deviceId, String tableName, String fieldName, String startDate, String endDate) {
        return indicatorMapper.getMaxValue(deviceId, tableName, fieldName, startDate, endDate);
    }

    //todo
    @Override
    public IndicatorEntityDTO getMinValue(Integer deviceId, String tableName, String fieldName, String startDate, String endDate) {
        return indicatorMapper.getMinValue(deviceId, tableName, fieldName, startDate, endDate);
    }

    //todo
    @Override
    public IndicatorEntityDTO getAvgValue(Integer deviceId, String tableName, String fieldName, String startDate, String endDate) {
        return indicatorMapper.getAvgValue(deviceId, tableName, fieldName, startDate, endDate);
    }

    /**
     * 判断表名是否存在
     *
     * @param tableName
     * @return
     */
    private Boolean tableIsExist(String tableName) {
        return !CollectionUtils.isEmpty(indicatorMapper.selectTable(tableName));
    }


    /*@Override
    public List<IndicatorEntityDTO> getListByDeviceAndTime(String[] deviceIds, String targetName, Date startTime, Date endTime) {
        IndicatorEntityDTO dto = getFieldNameAndTableName(targetName);
        String fieldName = dto.getFieldName();
        String tableName = dto.getTableName();
        if (!this.tableIsExist(tableName)) {
            return null;
        }
        return indicatorMapper.getListByDeviceAndTime(deviceIds, tableName, fieldName, startTime, endTime);
    }*/

    @Override
    public List<IndicatorEntityDTO> getListByDeviceAndTime(String[] deviceIds, String targetName, Date startTime, Date endTime) {
        IndicatorEntityDTO dto = getFieldNameAndTableName(targetName);
        String tableName = dto.getTableName();

        Query query = new Query();
        if (deviceIds != null && deviceIds.length > 0) {
            query.addCriteria(Criteria.where(DEVICE_ID).in(deviceIds));
        }
        getTimeConditions(query, startTime, endTime);

        query.with(Sort.by(Sort.Order.asc(TIME)));
        List<IndicatorEntityDTO> list = mongoTemplate.find(query, IndicatorEntityDTO.class, tableName);
        for (IndicatorEntityDTO entity : list) {
            if (StringUtils.isNotBlank(dto.getTime())) {
                entity.setTime(DateUtil.formatDateTime(DateUtil.parseTimeZone(entity.getTime())));
            }
        }
        return list;
    }

    @Override
    public Page<IndicatorEntityDTO> getDeviceOeeList(Page page, Integer deviceId, Date startDate, Date endDate) {
        Page<MetricsDeviceOeeEntity> metricsPage = metricsDeviceOeeService.lambdaQuery()
                .select(MetricsDeviceOeeEntity::getId,
                        MetricsDeviceOeeEntity::getDeviceId,
                        MetricsDeviceOeeEntity::getOee,
                        MetricsDeviceOeeEntity::getRecordDate)
                .eq(deviceId != null, MetricsDeviceOeeEntity::getDeviceId, deviceId)
                .ge(startDate != null, MetricsDeviceOeeEntity::getRecordDate, startDate)
                .le(endDate != null, MetricsDeviceOeeEntity::getRecordDate, endDate)
                .page(new Page<>(page.getCurrent(), page.getSize()));

        List<IndicatorEntityDTO> collect = metricsPage.getRecords().stream().map(o -> IndicatorEntityDTO.builder()
                .id(String.valueOf(o.getId()))
                .deviceId(o.getDeviceId())
                .dataVal(String.valueOf(o.getOee()))
                .time(DateUtil.formatDateTime(o.getRecordDate()))
                .build()).collect(Collectors.toList());

        Page<IndicatorEntityDTO> resultPage = new Page<>(page.getCurrent(), page.getSize(), metricsPage.getTotal());
        resultPage.setRecords(collect);
        return resultPage;
    }

    /*@Async
    @Override
    public void aggregation(String tableName, String fieldName, Integer deviceId, String dataVal, Date time, String batch) {
        Calendar calendar = DateUtils.toCalendar(time);
        int min = calendar.get(MINUTE);

        //按5分钟聚合
        //判断当前时间归属哪个时间段
        try {
            int belongFiveMin = min - (min % 5);
            Calendar fiveMinCalendar = DateUtils.toCalendar(time);
            fiveMinCalendar.set(MINUTE, belongFiveMin);
            fiveMinCalendar.set(SECOND, 0);
            fiveMinCalendar.set(MILLISECOND, 0);
            String fiveMinStr = DateUtil.format(fiveMinCalendar.getTime(), DateUtil.yyyyMMddHHmmss_FORMAT);
            //判断是否设置过
            String fiveMinKey = RedisKeyPrefix.getTargetAggregationKey(DeviceProductionEnum.FIVE_MIN.name(), deviceId, fieldName, fiveMinStr);
            boolean setSuccess = redisTemplate.opsForValue().setIfAbsent(fiveMinKey, 0, 5, TimeUnit.MINUTES);
            if (!setSuccess) {
                return;
            }
            addIndicator(tableName + Constant.FIVE_MIN, fieldName, deviceId, dataVal, fiveMinCalendar.getTime(), batch);
        } catch (Exception e) {
            log.error("设备id：{}，指标名：{}，插入5分钟聚合指标异常：{}", deviceId, fieldName, e);
        }


        //按20分钟聚合
        //判断当前时间归属哪个时间段
        try {
            int belongTwentyMin = min - (min % 20);
            Calendar twentyMinCalendar = DateUtils.toCalendar(time);
            twentyMinCalendar.set(MINUTE, belongTwentyMin);
            twentyMinCalendar.set(SECOND, 0);
            twentyMinCalendar.set(MILLISECOND, 0);
            String twentyMinStr = DateUtil.format(twentyMinCalendar.getTime(), DateUtil.yyyyMMddHHmmss_FORMAT);
            //判断是否设置过
            String twentyMinKey = RedisKeyPrefix.getTargetAggregationKey(DeviceProductionEnum.TWENTY_MIN.name(), deviceId, fieldName, twentyMinStr);
            boolean setSuccess = redisTemplate.opsForValue().setIfAbsent(twentyMinKey, 0, 20, TimeUnit.MINUTES);
            if (!setSuccess) {
                return;
            }
            addIndicator(tableName + Constant.TWENTY_MIN, fieldName, deviceId, dataVal, twentyMinCalendar.getTime(), batch);
        } catch (Exception e) {
            log.error("设备id：{}，指标名：{}，插入20分钟聚合指标异常：{}", deviceId, fieldName, e);
        }

        //按1小时聚合
        //判断当前时间归属哪个时间段
        try {
            Calendar hourCalendar = DateUtils.toCalendar(time);
            hourCalendar.set(MINUTE, 0);
            hourCalendar.set(SECOND, 0);
            hourCalendar.set(MILLISECOND, 0);
            String oneHourStr = DateUtil.format(hourCalendar.getTime(), DateUtil.yyyyMMddHHmmss_FORMAT);

            //判断是否设置过
            String oneHourKey = RedisKeyPrefix.getTargetAggregationKey(DeviceProductionEnum.ONE_HOURS.name(), deviceId, fieldName, oneHourStr);
            boolean setSuccess = redisTemplate.opsForValue().setIfAbsent(oneHourKey, 0, 1, TimeUnit.HOURS);
            if (!setSuccess) {
                return;
            }
            addIndicator(tableName + Constant.ONE_HOURS, fieldName, deviceId, dataVal, hourCalendar.getTime(), batch);
        } catch (Exception e) {
            log.error("设备id：{}，指标名：{}，插入1小时聚合指标异常：{}", deviceId, fieldName, e);
        }

    }
*/
    @Override
    public IndicatorEntityDTO getFieldNameAndTableName(String targetName) {
        return getFieldNameAndTableName(targetName, CycleEnum.ONE_MIN.getCode());
    }

    @Override
    public IndicatorEntityDTO getFieldNameAndTableName(String targetName, Integer cycle) {
        String fieldName, tableName, suffixString = "";
        switch (targetName) {
            //状态及状态时长指标特殊处理
            case Constant.DEVICE_RUNNING_DURATION: {
                fieldName = ColumnUtil.getTableField(RecordDeviceRunEntity::getRunning);
                tableName = RecordDeviceRunEntity.class.getAnnotation(TableName.class).value();
                break;
            }
            case Constant.DEVICE_PAUSE_DURATION: {
                fieldName = ColumnUtil.getTableField(RecordDevicePauseEntity::getPause);
                tableName = RecordDevicePauseEntity.class.getAnnotation(TableName.class).value();
                break;
            }
            case Constant.DEVICE_STOP_DURATION: {
                fieldName = ColumnUtil.getTableField(RecordDeviceStopEntity::getStop);
                tableName = RecordDeviceStopEntity.class.getAnnotation(TableName.class).value();
                break;
            }
            case Constant.DEVICE_STATE: {
                fieldName = ColumnUtil.getTableField(RecordDeviceStateEntity::getState);
                tableName = RecordDeviceStateEntity.class.getAnnotation(TableName.class).value();
                break;
            }
            case TargetConst.DAILY_ENERGY_CONSUMPTION: {
                fieldName = ColumnUtil.getTableField(DeviceEnergyConsumptionEntity::getConsumption);
                tableName = DeviceEnergyConsumptionEntity.class.getAnnotation(TableName.class).value();
                break;
            }
            default:
                //一般指标
                //处理有下划线的情况，处理特殊字符
                String dealTargetName = dealSpecialChar(targetName);
                fieldName = DataConversionUtil.humpToUnderline(dealTargetName);
                tableName = Constant.DFS_RECORD_DEVICE_ + fieldName;
                break;
        }
        return IndicatorEntityDTO.builder().fieldName(fieldName).tableName(tableName + suffixString).build();
    }

    @Override
    public String getTableName(String deviceCode) {
        deviceCode = dealSpecialChar(deviceCode);
        return Constant.DFS_RECORD_DEVICE_ + deviceCode;
    }

    /**
     * 处理含有特殊字符、下划线的指标名
     *
     * @param targetName
     * @return
     */
    private String dealSpecialChar(String targetName) {
        //特殊字符转成下划线
        targetName = targetName.replaceAll(com.yelink.dfscommon.constant.Constant.WRONG_TARGET_NAME_REX, Constant.UNDERLINE);
        //如果已经包含下划线则转为小写
        if (targetName.contains(Constant.UNDERLINE)) {
            targetName = targetName.toLowerCase();
        }
        return targetName;
    }

    @Override
    public IndicatorEntityDTO getMaxMinTargetValue(Date startDate, Date endDate, Integer deviceId, String targetName) {
        IndicatorEntityDTO dto = getFieldNameAndTableName(targetName, CycleEnum.ONE_MIN.getCode());
        return indicatorMapper.getMaxMinTargetValue(startDate, endDate, deviceId, dto.getTableName(), targetName);
    }

    @Override
    public IndicatorEntityDTO getLatestValByTimeEfficiently(String tableName, String fieldName, Integer deviceId, Date startTime, Date endTime) {
        //时间段内查询，减少数据库扫描
        IndicatorEntityDTO latestValByTime = null;
        if (startTime != null) {
            latestValByTime = this.getLatestValByTimeRange(tableName, fieldName, deviceId, startTime, endTime);
        }
        if (latestValByTime == null) {
            //查询不到则用时间点查询
            latestValByTime = this.getNewValByTime(tableName, fieldName, deviceId, endTime);
        }
        log.info("范围查询tableName:{},fieldName:{},deviceId:{},startTime:{},endTime:{},", tableName, fieldName, deviceId, startTime, endTime);
        return latestValByTime;
    }

    @Override
    public void importExcel(InputStream inputStream, String fileName, String operationUsername) {
        final String lockKey = RedisKeyPrefix.INDICATOR_IMPORT_LOCK, importProgressKey = RedisKeyPrefix.INDICATOR_IMPORT_PROGRESS;
        //初始化锁 + 进度
        importProgressService.initLockProgress(lockKey, importProgressKey);
        try (InputStream is = inputStream) {  // 使用try-with-resources包装输入流
            //1、读取excel第一个sheet,从第2行开始读的数据
            List<IndicatorDataDTO> totalImportRecords = EasyExcelUtil.read(is, IndicatorDataDTO.class, 0, 2);
            //2、校验数据
            List<IndicatorDataDTO> canImportRecords = verifyFormat(totalImportRecords);

            //3、验证结果上传文件服务器
            String importUrl = importProgressService.verifyResultToExcelUploadTo(totalImportRecords, IndicatorDataDTO.class, operationUsername);
            //4、保存导入记录
            int countPass = CollectionUtils.isEmpty(totalImportRecords) ? 0 : (int) totalImportRecords.stream().filter(IndicatorDataDTO::getVerifyPass).count();
            importDataRecordService.save(ImportDataRecordEntity.builder()
                    .importFileName(fileName)
                    .importType(ImportTypeEnum.INDICATOR_DATA_BATCH_IMPORT.getType())
                    .importTypeName(ImportTypeEnum.INDICATOR_DATA_BATCH_IMPORT.getTypeName())
                    .createBy(operationUsername)
                    .createTime(new Date())
                    .failNumber(totalImportRecords.size() - countPass)
                    .successNumber(countPass)
                    .importTime(new Date())
                    .logUrl(importUrl)
                    .operator(operationUsername).build());
            //5、保存数据
            int successCount = 0, failCount = totalImportRecords.size() - canImportRecords.size();

            // 修改为批量处理，每批100条
            int batchSize = 100;
            for (int i = 0; i < canImportRecords.size(); i += batchSize) {
                // 计算当前批次的结束索引
                int endIndex = Math.min(i + batchSize, canImportRecords.size());
                // 截取当前批次的数据
                List<IndicatorDataDTO> batchList = canImportRecords.subList(i, endIndex);
                // 批量保存到MongoDB
                saveIntoMongoDB(batchList);
                // 更新成功计数和进度
                successCount += batchList.size();
                importProgressService.updateProgress(importProgressKey, false, totalImportRecords.size(), successCount, failCount, fileName);
            }
            // 完成
            importProgressService.updateProgress(importProgressKey, importUrl, true, totalImportRecords.size(), successCount, failCount);
        } catch (Exception e) {
            importProgressService.importProgressException(importProgressKey, e);
            log.warn("excel导入数据错误", e);
        } finally {
            // 释放锁
            // 移除: IOUtils.closeQuietly(inputStream); - 不再需要，try-with-resources会自动关闭
            importProgressService.releaseLock(lockKey);
        }
    }

    private void saveIntoMongoDB(List<IndicatorDataDTO> insertImports) {
        if (CollectionUtils.isEmpty(insertImports)) {
            return;
        }
        //按设备分组
        Map<String, List<IndicatorDataDTO>> deviceCodeMap = insertImports.stream().collect(Collectors.groupingBy(IndicatorDataDTO::getDeviceCode));
        // 遍历每个设备的导入数据，并插入
        for (Map.Entry<String, List<IndicatorDataDTO>> entry : deviceCodeMap.entrySet()) {
            List<DeviceMetricsDocument> deviceMetricsDocumentList = new ArrayList<>();
            String deviceCode = entry.getKey();
            List<IndicatorDataDTO> imports = entry.getValue();
            for (IndicatorDataDTO anImport : imports) {
                deviceMetricsDocumentList.add(DeviceMetricsDocument.builder()
                        .time(anImport.getTime())
                        .key(anImport.getTargetName())
                        .val(anImport.getDataVal())
                        .deviceId(anImport.getDeviceId())
                        .workOrderNumber(anImport.getWorkOrderNumber())
                        .build());
            }
            String tableName = getTableName(deviceCode);
            //判断集合是否存在，先在内存判断，内存不存在则调用collectionExists判断，因为collectionExists判断比较慢
            //如果mongodb删除了集合，必须重启dfs，否则会导致自动创建普通集合
            if (!collections.contains(tableName)) {
                if (!mongoTemplate.collectionExists(tableName)) {
                    mongodbService.createDeviceTimeSeriesDataBase(TIME, DEVICE_ID, tableName);
                }
                collections.add(tableName);
            }
            // 批量保存到MongoDB
            mongoTemplate.insert(deviceMetricsDocumentList, tableName);
        }
    }

    private List<IndicatorDataDTO> verifyFormat(List<IndicatorDataDTO> imports) {
        log.info("校验数采数据导入数据");

        List<IndicatorDataDTO> canImports = new ArrayList<>();
        boolean canImport;
        StringBuilder importResult;
        //组装deviceMap
        Map<String, DeviceEntity> deviceMap = new HashMap<>();
        List<String> deviceCodes = imports.stream().map(IndicatorDataDTO::getDeviceCode).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(deviceCodes)) {
            deviceMap = deviceService.lambdaQuery()
                    .select(DeviceEntity::getDeviceId, DeviceEntity::getDeviceCode, DeviceEntity::getModelId)
                    .in(DeviceEntity::getDeviceCode, deviceCodes)
                    .list().stream().collect(Collectors.toMap(DeviceEntity::getDeviceCode, Function.identity()));
        }

        //组装targetModelMap
        Map<String, TargetModelEntity> targetModelMap = new HashMap<>();
        List<Integer> modelIds = deviceMap.values().stream().map(DeviceEntity::getModelId).collect(Collectors.toList());
        List<String> targetCNames = imports.stream().map(IndicatorDataDTO::getTargetDescription).distinct().collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(targetCNames) && !CollectionUtils.isEmpty(modelIds)) {
            targetModelMap = targetModelService.lambdaQuery()
                    .select(TargetModelEntity::getTargetName, TargetModelEntity::getTargetCnname, TargetModelEntity::getModelId)
                    .in(TargetModelEntity::getTargetCnname, targetCNames)
                    .in(TargetModelEntity::getModelId, modelIds)
                    .list().stream().collect(Collectors.toMap(
                            entity -> entity.getTargetCnname() + "_" + entity.getModelId(),
                            Function.identity()
                    ));
        }
        //组装workOrderList
        List<String> workOrderList = new ArrayList<>();
        List<String> workOrderNumbers = imports.stream().map(IndicatorDataDTO::getWorkOrderNumber).distinct().collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(workOrderNumbers)) {
            workOrderList = workOrderService.lambdaQuery()
                    .select(WorkOrderEntity::getWorkOrderNumber)
                    .in(WorkOrderEntity::getWorkOrderNumber, workOrderNumbers)
                    .list().stream().map(WorkOrderEntity::getWorkOrderNumber).toList();
        }

        for (IndicatorDataDTO importDTO : imports) {
            importResult = new StringBuilder();
            canImport = true;

            DeviceEntity deviceEntity = null;

            // 工装编号
            if (StringUtils.isBlank(importDTO.getDeviceCode())) {
                importResult.append("设备编号不能为空；");
                canImport = false;
            } else {
                deviceEntity = deviceMap.get(importDTO.getDeviceCode());
                if (deviceEntity == null) {
                    importResult.append("设备编号不存在；");
                    canImport = false;
                } else {
                    importDTO.setDeviceId(deviceEntity.getDeviceId());
                }
            }
            // 指标名称
            if (StringUtils.isBlank(importDTO.getTargetDescription())) {
                importResult.append("指标名称不能为空；");
                canImport = false;
            } else if (deviceEntity != null) {
                Integer modelId = deviceEntity.getModelId();
                TargetModelEntity modelEntity = targetModelMap.get(importDTO.getTargetDescription() + "_" + modelId);
                if (modelEntity == null) {
                    importResult.append("指标名称不存在；");
                    canImport = false;
                } else {
                    importDTO.setTargetName(modelEntity.getTargetName());
                }
            }
            // 指标值
            if (StringUtils.isBlank(importDTO.getDataVal())) {
                importResult.append("指标值不能为空；");
                canImport = false;
            }
            // 时间
            if (importDTO.getTime() == null) {
                importResult.append("时间不能为空；");
                canImport = false;
            }
            // 生产工单
            if (StringUtils.isNotBlank(importDTO.getWorkOrderNumber())) {
                if (!workOrderList.contains(importDTO.getWorkOrderNumber())) {
                    importResult.append("生产工单不存在；");
                    canImport = false;
                }
            }

            importDTO.setVerifyPass(canImport);
            if (Boolean.TRUE.equals(importDTO.getVerifyPass())) {
                canImports.add(importDTO);
                importDTO.setImportResult("数据校验通过");
            } else {
                importDTO.setImportResult(importResult.toString());
            }
        }
        return canImports;
    }
}
