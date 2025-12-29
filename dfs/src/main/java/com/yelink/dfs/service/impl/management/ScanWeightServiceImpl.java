package com.yelink.dfs.service.impl.management;

import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.management.PackageRecordEntity;
import com.yelink.dfs.entity.management.ScanWeightEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.sensor.SensorRelatedEntity;
import com.yelink.dfs.mapper.management.ScanWeightMapper;
import com.yelink.dfs.service.management.PackageRecordService;
import com.yelink.dfs.service.management.ScanWeightService;
import com.yelink.dfs.service.sensor.SensorRelatedService;
import com.yelink.dfs.utils.SensorValueTemp;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2022-03-04 22:37
 */
@Service
@AllArgsConstructor
public class ScanWeightServiceImpl extends ServiceImpl<ScanWeightMapper, ScanWeightEntity> implements ScanWeightService {

    private PackageRecordService packageRecordService;
    private SensorRelatedService sensorRelatedService;

    /**
     * 处理扫码消息
     *
     * @param sensorEntity
     */
    @Async
    @Override
    public void handleCodeScannerMessage(SensorEntity sensorEntity) {
        String eui = sensorEntity.getEui();
        if (StringUtils.isBlank(eui)) {
            return;
        }
        //json就不用校验空字符串了，再怎么着也有个”[]“
        List<SensorValueTemp> temps = JSONArray.parseArray(sensorEntity.getSensorValue(), SensorValueTemp.class);
        if (CollectionUtils.isEmpty(temps)) {
            return;
        }
        //上报的数据只有一个
        String barCode = temps.get(0).getValue();
        if (StringUtils.isBlank(barCode)) {
            return;
        }
        //扫码不用校验是否重复，直接插入数据
        ScanWeightEntity build = ScanWeightEntity.builder()
                .scannerEui(eui)
                .barCode(barCode)
                .scanTime(sensorEntity.getEventTime())
                .createTime(sensorEntity.getArriveTime())
                .build();
        this.save(build);
    }


    /**
     * 处理称重消息
     *
     * @param sensorEntity
     */
    @Async
    @Override
    public void handleWeighingMessage(SensorEntity sensorEntity) {
        String eui = sensorEntity.getEui();
        if (StringUtils.isBlank(eui)) {
            return;
        }
        
        //json就不用校验空字符串了，再怎么着也有个”[]“
        List<SensorValueTemp> temps = JSONArray.parseArray(sensorEntity.getSensorValue(), SensorValueTemp.class);
        if (CollectionUtils.isEmpty(temps)) {
            return;
        }
        SensorValueTemp temp = temps.get(0);
        Date weighingTime = sensorEntity.getEventTime();
        SensorRelatedEntity relatedEntity = getRelatedSensorByEui(eui);
        if (relatedEntity == null) {
            //称重机没有绑定扫码器，上来的数据直接插入？
            ScanWeightEntity build = ScanWeightEntity.builder()
                    .weighingEui(eui)
                    .weight(temp.getValue())
                    .unit(temp.getUnit())
                    .weighingTime(weighingTime)
                    .build();
            this.save(build);
            return;
        }
        Integer rangeStart = relatedEntity.getRangeStart();
        Integer rangeEnd = relatedEntity.getRangeEnd();
        String scannerEui = eui.equals(relatedEntity.getSensorEui()) ? relatedEntity.getRelatedSensorEui() : relatedEntity.getSensorEui();
        ScanWeightEntity scanWeightEntity = getMatchBarCode(scannerEui, weighingTime, rangeStart, rangeEnd);
        //没匹配到批号，直接插入
        if (scanWeightEntity == null) {
            ScanWeightEntity build = ScanWeightEntity.builder()
                    .weighingEui(eui)
                    .weight(temp.getValue())
                    .unit(temp.getUnit())
                    .weighingTime(weighingTime)
                    .build();
            this.save(build);
            return;
        }
        scanWeightEntity.setWeighingEui(eui);
        scanWeightEntity.setWeight(temp.getValue());
        scanWeightEntity.setUnit(temp.getUnit());
        scanWeightEntity.setWeighingTime(weighingTime);
        this.updateById(scanWeightEntity);
        PackageRecordEntity build = PackageRecordEntity.builder()
                .barCode(scanWeightEntity.getBarCode())
                .packageAttribute(sensorEntity.getSensorValue())
                .reportTime(weighingTime)
                .build();
        packageRecordService.addScanAndWeight(build,eui);

    }

    /**
     * 获取匹配条码
     * 需求(摘取):称重时间要大于扫码时间，差值小于30秒则放弃此称重时间，取下一称重时间
     * 若集成时间范围未输全，则默认处理数据方式：前一个数据时间与后一个数据时间紧密依次关联（不做时间筛选）
     *
     * @param scannerEui
     * @param weighingTime
     * @param rangeStart
     * @param rangeEnd
     * @return
     */
    private ScanWeightEntity getMatchBarCode(String scannerEui, Date weighingTime, Integer rangeStart, Integer rangeEnd) {
        LambdaQueryWrapper<ScanWeightEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScanWeightEntity::getScannerEui, scannerEui)
                .isNull(ScanWeightEntity::getWeighingEui);
        if (rangeStart != null && rangeEnd != null) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(weighingTime);
            calendar.add(Calendar.SECOND, -rangeEnd);
            Date start = calendar.getTime();
            calendar.add(Calendar.SECOND, rangeEnd - rangeStart);
            Date end = calendar.getTime();
            SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATETIME_FORMAT);
            String startStr = format.format(start);
            String endStr = format.format(end);
            wrapper.between(ScanWeightEntity::getScanTime, startStr, endStr);
        }
        //确保无论带不带LIMIT都要以相同的顺序返回，在ORDER BY中包含附加列
        wrapper.orderByAsc(Arrays.asList(ScanWeightEntity::getScanTime, ScanWeightEntity::getId))
                .last("limit 1");
        return this.getOne(wrapper);

    }

    /**
     * 获取关联的采集器
     *
     * @param eui
     * @return
     */
    private SensorRelatedEntity getRelatedSensorByEui(String eui) {
        LambdaQueryWrapper<SensorRelatedEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SensorRelatedEntity::getSensorEui, eui)
                .or()
                .eq(SensorRelatedEntity::getRelatedSensorEui, eui)
                .last("limit 1");
        return sensorRelatedService.getOne(wrapper);
    }

}
