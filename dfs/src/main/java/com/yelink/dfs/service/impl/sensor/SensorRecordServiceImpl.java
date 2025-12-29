package com.yelink.dfs.service.impl.sensor;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.mongodb.OperatorEnum;
import com.yelink.dfs.constant.mongodb.SortEnum;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.DeviceSensorEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.sensor.SensorRecordDocument;
import com.yelink.dfs.entity.sensor.SensorRecordEntity;
import com.yelink.dfs.entity.sensor.dto.SensorRecordExportEntity;
import com.yelink.dfs.mapper.sensor.SensorRecordMapper;
import com.yelink.dfs.open.v1.mongodb.dto.ConditionDTO;
import com.yelink.dfs.open.v1.mongodb.dto.SortDTO;
import com.yelink.dfs.service.device.DeviceSensorService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.mongodb.MongodbService;
import com.yelink.dfs.service.sensor.SensorRecordService;
import com.yelink.dfs.service.sensor.SensorService;
import com.yelink.dfs.utils.SensorValueTemp;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.ColumnUtil;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.ExcelUtil;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-03 11:16
 */
@Slf4j
@AllArgsConstructor
@Service
public class SensorRecordServiceImpl extends ServiceImpl<SensorRecordMapper, SensorRecordEntity> implements SensorRecordService {

    private DeviceService deviceService;
    private DeviceSensorService deviceSensorService;
    private SensorService sensorService;
    private RedisTemplate redisTemplate;
    private RedissonClient redissonClient;
    private MongodbService mongodbService;

    @Override
    public SensorRecordDocument getLatestRecord(String eui) {
        Date now = new Date();
        List<ConditionDTO> conditionDTOS = new ArrayList<>();
        conditionDTOS.add(ConditionDTO.builder().field(ColumnUtil.getField(SensorRecordDocument::getEui)).operator(OperatorEnum.is.name()).value(eui).build());
        //时间窗口取近1天的数据，减少查询量
        conditionDTOS.add(ConditionDTO.builder().field(ColumnUtil.getField(SensorRecordDocument::getCreateTime)).operator(OperatorEnum.gte.name()).value(DateUtil.addDate(now, -1)).build());
        conditionDTOS.add(ConditionDTO.builder().field(ColumnUtil.getField(SensorRecordDocument::getCreateTime)).operator(OperatorEnum.lte.name()).value(now).build());
        SortDTO sortDTO = SortDTO.builder().field(ColumnUtil.getField(SensorRecordDocument::getCreateTime)).method(SortEnum.desc.name()).build();

        return mongodbService.findOne(conditionDTOS, sortDTO, SensorRecordDocument.class);
    }

    @Override
    public Page<SensorRecordDocument> getRecordList(String eui, String startDate, String endDate, Integer currentPage, Integer pageSize) {
        log.info("eui:{},startDate:{},endDate:{},currentPage:{},pageSize:{}", eui, startDate, endDate, currentPage, pageSize);
        if (!redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.SENSOR_RECORD_QUERY_LOCK, 1, 30, TimeUnit.MINUTES)) {
            throw new ResponseException("查询中，请稍后再试");
        }
        Page<SensorRecordDocument> page = null;
        try {
            Date start;
            Date end;
            if (StringUtils.isBlank(startDate) || StringUtils.isBlank(endDate)) {
                end = new Date();
                start = DateUtil.getDayBegin(end);
            } else {
                start = DateUtil.parseDateTime(startDate);
                end = DateUtil.parseDateTime(endDate);
                //时间查大于一天
                long oneDayMillionSec = 24 * 60 * 60 * 1000;
                if (end.getTime() - start.getTime() > oneDayMillionSec) {
                    end = DateUtil.addDate(start, 1);
                }
            }

            List<ConditionDTO> conditionDTOS = new ArrayList<>();
            String createTimeField = ColumnUtil.getField(SensorRecordDocument::getCreateTime);
            String euiField = ColumnUtil.getField(SensorRecordDocument::getEui);

            conditionDTOS.add(ConditionDTO.builder().field(createTimeField).operator(OperatorEnum.gte.name()).value(start).build());
            conditionDTOS.add(ConditionDTO.builder().field(createTimeField).operator(OperatorEnum.lte.name()).value(end).build());
            conditionDTOS.add(ConditionDTO.builder().field(euiField).operator(OperatorEnum.is.name()).value(eui).build());
            SortDTO sortDTO = SortDTO.builder().field(createTimeField).method(SortEnum.desc.name()).build();
            page = mongodbService.page(conditionDTOS, sortDTO, SensorRecordDocument.class, currentPage, pageSize);
        } catch (Exception e) {
            log.error("查询数采记录失败", e);
        } finally {
            //去掉查询锁
            redisTemplate.delete(RedisKeyPrefix.SENSOR_RECORD_QUERY_LOCK);
        }

        return page;
    }


    @Override
    public void exportSensorTarget(String eui, String startDate, String endDate, HttpServletResponse response) {
        RLock lock = redissonClient.getLock(RedisKeyPrefix.EXPORT_SENSOR_LOCK + eui);
        try {
            int waitTime = 60;
            int leaseTime = 60;
            if (lock.tryLock(waitTime, leaseTime, TimeUnit.SECONDS)) {
                Page<SensorRecordDocument> sensorList = getRecordList(eui, startDate, endDate, 1, Integer.MAX_VALUE);

                String[] title = {"时间", "指标名", "指标值"};
                List<String> titles = Arrays.stream(title).collect(Collectors.toList());
                List<List<String>> strings = new ArrayList<>();
                strings.add(titles);
                for (SensorRecordDocument sensorRecordDoc : sensorList.getRecords()) {
                    Date date = sensorRecordDoc.getCreateTime();
                    String dateStr = DateUtil.format(date, DateUtil.DATETIME_FORMAT);
                    // 解析json对象
                    List<SensorValueTemp> sensorValueList = JSON.parseArray(sensorRecordDoc.getSensorValue(), SensorValueTemp.class);
                    for (SensorValueTemp target : sensorValueList) {
                        ArrayList<String> list = new ArrayList<>();
                        list.add(dateStr);
                        list.add(target.getName());
                        list.add(target.getValue());
                        strings.add(list);
                    }
                }

                ExcelUtil.exportWithContent(strings, response);

                //解锁
                if (lock.isHeldByCurrentThread()) {
                    lock.unlock();
                }
            }
        } catch (Exception e) {
            //解锁
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
            log.error("导出excel异常", e);
        }
    }

    @Override
    public Page<SensorRecordDocument> listByPage(Integer pageSize, Integer currentPage, String eui, String messageCode, String startTime, String endTime, String deviceCodes) {
        // 防止恶意传每页非常大的容量，如果pageSize>100 ,则pageSize=100
        if (pageSize > 100) {
            // 设置每页大小
            pageSize = 100;
        }
        Page<SensorRecordDocument> page = new Page<>();

        List<ConditionDTO> conditionDTOS = new ArrayList<>();
        String createTimeField = ColumnUtil.getField(SensorRecordDocument::getCreateTime);
        String euiField = ColumnUtil.getField(SensorRecordDocument::getEui);

        if (StringUtils.isNotBlank(startTime) && StringUtils.isNotBlank(endTime)) {
            conditionDTOS.add(ConditionDTO.builder().field(createTimeField).operator(OperatorEnum.gte.name()).value(DateUtil.parseDateTime(startTime)).build());
            conditionDTOS.add(ConditionDTO.builder().field(createTimeField).operator(OperatorEnum.lte.name()).value(DateUtil.parseDateTime(endTime)).build());
        }

        if (StringUtils.isNotBlank(deviceCodes)) {
            List<Integer> deviceIds = deviceService.getByDeviceCodes(deviceCodes).stream().map(DeviceEntity::getDeviceId).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(deviceIds)) {
                return page;
            }
            List<String> euis = deviceSensorService.lambdaQuery().select(DeviceSensorEntity::getEui)
                    .in(DeviceSensorEntity::getDeviceId, deviceIds).list()
                    .stream().map(DeviceSensorEntity::getEui).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(euis)) {
                return page;
            }
            conditionDTOS.add(ConditionDTO.builder().field(euiField).operator(OperatorEnum.in.name()).value(euis).build());
        }

        if (StringUtils.isNotBlank(eui)) {
            conditionDTOS.add(ConditionDTO.builder().field(euiField).operator(OperatorEnum.is.name()).value(eui).build());
        }

        SortDTO sortDTO = SortDTO.builder().field(createTimeField).method(SortEnum.desc.name()).build();

        return mongodbService.page(conditionDTOS, sortDTO, SensorRecordDocument.class, currentPage, pageSize);

    }

    /**
     * 拿到制造单元下所有采集设备数据
     *
     * @param lineId
     * @param startDate
     * @param endDate
     * @param currentPage
     * @param pageSize
     * @return
     */
    @Override
    public Page<SensorRecordExportEntity> getRecordListByOperationOrder(Integer lineId, String startDate, String endDate, Integer currentPage, Integer pageSize) {
        if (lineId == null) {
            throw new ResponseException("该作业工单未开始");
        }

        Page<SensorRecordExportEntity> resultPage = new Page<>();
        Date start = DateUtil.parse(startDate, DateUtil.DATETIME_FORMAT);
        Date end = DateUtil.parse(endDate, DateUtil.DATETIME_FORMAT);
        if (start == null) {
            return resultPage.setRecords(null).setTotal(0).setCurrent(0).setSize(0);
        }
        if (end == null) {
            end = new Date();
        }
        Page<SensorRecordDocument> page = new Page<>();
        List<SensorRecordExportEntity> resultList = new ArrayList<>();
        //拿到制造单元下所有工位所有设备的
        List<DeviceEntity> deviceEntityList = deviceService.deviceByLineId(lineId);
        if (CollectionUtils.isEmpty(deviceEntityList)) {
            return resultPage.setRecords(resultList).setTotal(0).setCurrent(1).setSize(0);
        }
        List<String> euis = new ArrayList<>();
        for (DeviceEntity deviceEntity : deviceEntityList) {
            List<String> eui = deviceSensorService.getEuisByDeviceId(deviceEntity.getDeviceId());
            euis.addAll(eui);
        }
        if (CollectionUtils.isEmpty(euis)) {
            return resultPage.setRecords(resultList).setTotal(euis.size()).setCurrent(1).setSize(euis.size());
        }
        List<String> euiDistinct = euis.stream().distinct().collect(Collectors.toList());

        String createTimeField = ColumnUtil.getField(SensorRecordDocument::getCreateTime);
        String euiField = ColumnUtil.getField(SensorRecordDocument::getEui);
        List<ConditionDTO> conditionDTOS = new ArrayList<>();
        conditionDTOS.add(ConditionDTO.builder().field(euiField).operator(OperatorEnum.in.name()).value(euiDistinct).build());
        conditionDTOS.add(ConditionDTO.builder().field(createTimeField).operator(OperatorEnum.gte.name()).value(start).build());
        conditionDTOS.add(ConditionDTO.builder().field(createTimeField).operator(OperatorEnum.lte.name()).value(end).build());
        SortDTO sortDTO = SortDTO.builder().field(createTimeField).method(SortEnum.desc.name()).build();

        page = mongodbService.page(conditionDTOS, sortDTO, SensorRecordDocument.class, currentPage, pageSize);

        if (!CollectionUtils.isEmpty(page.getRecords())) {
            //拿到设备名和采集器名
            for (SensorRecordDocument sensorRecordDoc : page.getRecords()) {
                SensorRecordExportEntity sensorRecordExportEntity = SensorRecordExportEntity.builder()
                        .eui(sensorRecordDoc.getEui())
                        .createTime(sensorRecordDoc.getCreateTime())
                        .sensorValue(sensorRecordDoc.getSensorValue())
                        .build();
                SensorEntity sensorEntity = sensorService.getByEui(sensorRecordDoc.getEui());
                if (sensorEntity != null) {
                    sensorRecordExportEntity.setEuiName(sensorEntity.getName());
                }
                List<DeviceEntity> deviceEntities = deviceService.getDeviceByEui(sensorRecordDoc.getEui());
                if (!CollectionUtils.isEmpty(deviceEntities)) {
                    sensorRecordExportEntity.setDeviceCodes(deviceEntities.stream().map(DeviceEntity::getDeviceCode).collect(Collectors.joining(Constant.SEP)));
                    sensorRecordExportEntity.setDeviceNames(deviceEntities.stream().map(DeviceEntity::getDeviceName).collect(Collectors.joining(Constant.SEP)));
                }
                resultList.add(sensorRecordExportEntity);
            }
        }
        resultPage.setRecords(resultList).setTotal(page.getTotal()).setCurrent(page.getCurrent()).setSize(page.getSize());
        return resultPage;
    }

    /**
     * 导出制造单元下所有采集设备数据
     *
     * @param lineId
     * @param startDate
     * @param endDate
     * @param response
     * @throws IOException
     */
    @Override
    public void exportSensorRecord(Integer lineId, String startDate, String endDate, HttpServletResponse response, String operationNumber, String workOrderNumber, String materialCode, String materialName) throws IOException {
        Page<SensorRecordExportEntity> page = this.getRecordListByOperationOrder(lineId, startDate, endDate, null, null);

        if (!CollectionUtils.isEmpty(page.getRecords())) {
            // 解析json对象
            for (SensorRecordExportEntity sensorRecordExportEntity : page.getRecords()) {
                List<SensorValueTemp> sensorValueList = JSON.parseArray(sensorRecordExportEntity.getSensorValue(), SensorValueTemp.class);
                if (CollectionUtils.isEmpty(sensorValueList)) {
                    continue;
                }
                StringBuilder data = new StringBuilder();
                for (SensorValueTemp target : sensorValueList) {
                    data.append(target.getName()).append(Constant.CN_COLON).append(target.getValue()).append(target.getUnit()).append(Constant.VERTICAL);
                }
                sensorRecordExportEntity.setSensorValue(data.toString());
            }

            List<SensorRecordExportEntity> dtos = JSONArray.parseArray(JSONObject.toJSONString(page.getRecords()), SensorRecordExportEntity.class);
            for (SensorRecordExportEntity sensorRecordExportEntity : dtos) {
                sensorRecordExportEntity.setInformation("作业工单号:" + operationNumber + "|工单号:" + workOrderNumber + "|物料编号:" + materialCode + "物料名称:" + materialName);
            }
            EasyExcelUtil.export(response, null, null, dtos, SensorRecordExportEntity.class);
        }
    }

    @Override
    public SensorRecordDocument getLatestRecordByRedis(String eui) {
        String latestSensorRecordKey = RedisKeyPrefix.getLatestSensorRecordKey(eui);
        SensorRecordDocument sensorRecordEntity = JSON.parseObject((String) redisTemplate.opsForValue().get(latestSensorRecordKey), SensorRecordDocument.class);
        if (sensorRecordEntity == null) {
            //查询数据库
            sensorRecordEntity = getLatestRecord(eui);
            //设置缓存
            if (sensorRecordEntity != null) {
                redisTemplate.opsForValue().set(latestSensorRecordKey, JSON.toJSONString(sensorRecordEntity));
            }
        }
        return sensorRecordEntity;
    }

    @Override
    public List<SensorRecordDocument> getLatestRecordByDeviceCode(String deviceCode) {
        List<SensorRecordDocument> sensorRecordEntities = new ArrayList<>();
        DeviceEntity deviceEntity = deviceService.lambdaQuery().eq(DeviceEntity::getDeviceCode, deviceCode).one();
        if (deviceEntity == null) {
            return sensorRecordEntities;
        }
        List<String> euis = deviceSensorService.lambdaQuery().eq(DeviceSensorEntity::getDeviceId, deviceEntity.getDeviceId()).list()
                .stream().map(DeviceSensorEntity::getEui).collect(Collectors.toList());
        for (String eui : euis) {
            SensorRecordDocument latestRecord = getLatestRecordByRedis(eui);
            if (latestRecord != null) {
                sensorRecordEntities.add(latestRecord);
            }
        }
        return sensorRecordEntities;
    }


}
