package com.yelink.dfs.service.impl.target.record;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.device.DeviceAddTypeEnum;
import com.yelink.dfs.constant.device.DeviceStopTypeEnum;
import com.yelink.dfs.entity.device.DeviceCalendarEntity;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceDayRunEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceDayUnionEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceOrderUnionEntity;
import com.yelink.dfs.mapper.device.DeviceCalendarMapper;
import com.yelink.dfs.mapper.target.record.RecordDeviceDayRunMapper;
import com.yelink.dfs.mapper.target.record.RecordDeviceDayUnionMapper;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.target.metrics.MetricsDeviceOeeService;
import com.yelink.dfs.service.target.record.RecordDeviceDayUnionService;
import com.yelink.dfs.service.target.record.RecordDeviceOrderUnionService;
import com.yelink.dfs.utils.OeeUtil;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.ExcelUtil;
import com.yelink.dfscommon.utils.MathUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-05-22 15:02
 */
@Slf4j
@Service
public class RecordDeviceDayUnionServiceImpl extends ServiceImpl<RecordDeviceDayUnionMapper, RecordDeviceDayUnionEntity> implements RecordDeviceDayUnionService {

    @Resource
    private RecordDeviceDayRunMapper deviceDayRunMapper;
    @Resource
    private DeviceCalendarMapper calendarMapper;
    @Resource
    private RecordDeviceOrderUnionService orderUnionService;
    @Resource
    @Lazy
    private MetricsDeviceOeeService metricsOeeService;
    @Resource
    @Lazy
    private DeviceService deviceService;

    /**
     * 获取列表
     *
     * @param start
     * @param end
     * @param current
     * @param size
     * @return
     */
    @Override
    public Page<RecordDeviceDayUnionEntity> getList(Integer deviceId, String start, String end, Integer current, Integer size) {
        LambdaQueryWrapper<RecordDeviceDayUnionEntity> lambda = new LambdaQueryWrapper<>();
        lambda.eq(RecordDeviceDayUnionEntity::getDeviceId, deviceId);
        if (StringUtils.isNotBlank(start) && StringUtils.isNotBlank(end)) {
            start = DateUtil.dateToDateTime(start, DateUtil.DATETIME_FORMAT);
            end = DateUtil.dateToDateTime(end, DateUtil.DATETIME_FORMAT);
            lambda.between(RecordDeviceDayUnionEntity::getRecordDate, start, end);
        }
        lambda.orderByDesc(RecordDeviceDayUnionEntity::getRecordDate)
                .orderByDesc(RecordDeviceDayUnionEntity::getId);
        Page<RecordDeviceDayUnionEntity> page = new Page<>();
        if (current == null || size == null) {
            List<RecordDeviceDayUnionEntity> list = this.list(lambda);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = this.page(new Page<>(current, size), lambda);
        }
        return page;
    }

    /**
     * 获取OEE曲线
     *
     * @param dateType
     * @param start
     * @param end
     * @return
     */
    @Override
    public Map<String, RecordDeviceDayUnionEntity> getOEELine(Integer deviceId, String dateType, String start, String end) {
        List<RecordDeviceDayUnionEntity> list = getListByDay(deviceId, start, end);
        LinkedHashMap<String, List<RecordDeviceDayUnionEntity>> listMap = new LinkedHashMap<>();
        //按天查看
        if (Constant.DATE_TYPE_DAY.equals(dateType)) {
            SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATE_FORMAT);
            listMap = list.stream().collect(Collectors.groupingBy(o -> format.format(o.getRecordDate()),
                    LinkedHashMap::new, Collectors.toList()));
        }
        //按周查看
        if (Constant.DATE_TYPE_WEEK.equals(dateType)) {
            Calendar calendar = Calendar.getInstance();
            listMap = list.stream().collect(Collectors.groupingBy(entity -> {
                calendar.setTime(entity.getRecordDate());
                return "第" + calendar.get(Calendar.WEEK_OF_YEAR) + "周";
            }, LinkedHashMap::new, Collectors.toList()));

        }
        //按月查看
        if (Constant.DATE_TYPE_MONTH.equals(dateType)) {
            listMap = list.stream().collect(Collectors.groupingBy(entity -> (entity.getRecordDate().getMonth() + 1) + "月份",
                    LinkedHashMap::new, Collectors.toList()));
        }
        Map<String, RecordDeviceDayUnionEntity> linkedHashMap = new LinkedHashMap<>();
        for (Map.Entry<String, List<RecordDeviceDayUnionEntity>> entry : listMap.entrySet()) {
            String key = entry.getKey();
            List<RecordDeviceDayUnionEntity> entities = entry.getValue();
            double avgOee = entities.stream().mapToDouble(o -> o.getOee() == null ? 0.0 : o.getOee()).average().orElse(0.0);
            double avgYield = entities.stream().mapToDouble(o -> o.getYield() == null ? 0.0 : o.getYield()).average().orElse(0.0);
            double avgPerformance = entities.stream().mapToDouble(o -> o.getPerformance() == null ? 0.0 : o.getPerformance()).average().orElse(0.0);
            double avgTimeEfficiency = entities.stream().mapToDouble(o -> o.getTimeEfficiency() == null ? 0.0 : o.getTimeEfficiency()).average().orElse(0.0);
            RecordDeviceDayUnionEntity build = RecordDeviceDayUnionEntity.builder()
                    .oee(MathUtil.round(avgOee, 2))
                    .yield(MathUtil.round(avgYield, 2))
                    .performance(MathUtil.round(avgPerformance, 2))
                    .timeEfficiency(MathUtil.round(avgTimeEfficiency, 2))
                    .build();
            linkedHashMap.put(key, build);
        }
        return linkedHashMap;
    }

    /**
     * 计算设备各项数据
     *
     * @param entity
     */
    @Override
    public void calculateRate(RecordDeviceDayUnionEntity entity) {
        SimpleDateFormat dateFormat = new SimpleDateFormat(DateUtil.DATETIME_FORMAT_ZERO);
        Date recordDate = DateUtil.getDayBegin(entity.getRecordDate());
        String dateStr = dateFormat.format(recordDate);
        Integer deviceId = entity.getDeviceId();
        String orderNumber = entity.getOrderNumber();
        RecordDeviceDayUnionEntity todayUnion = getTodayUnionEntity(deviceId, orderNumber, dateStr);
        //产量、不合格量
        Double amount = entity.getAmount();
        Double unqualified = entity.getUnqualified();
        if (amount == null && todayUnion != null) {
            amount = todayUnion.getAmount();
        }
        if (unqualified == null && todayUnion != null) {
            unqualified = todayUnion.getUnqualified();
        }
        //完成时间
        LambdaQueryWrapper<RecordDeviceDayRunEntity> finishWrapper = new LambdaQueryWrapper<>();
        finishWrapper.eq(RecordDeviceDayRunEntity::getDeviceId, deviceId)
                .eq(RecordDeviceDayRunEntity::getOrderNumber, orderNumber)
                .eq(RecordDeviceDayRunEntity::getRecordDate, dateStr)
                .eq(RecordDeviceDayRunEntity::getAddType, DeviceAddTypeEnum.DEVICE_FINISH.getType());
        RecordDeviceDayRunEntity finishEntity = deviceDayRunMapper.selectOne(finishWrapper);
        //停机时间【计划停机、非计划停机时间都在运行记录表中】
        //1、获取停机类型
        List<DeviceStopTypeEnum> planned = DeviceStopTypeEnum.getPlanned();
        List<DeviceStopTypeEnum> unplanned = DeviceStopTypeEnum.getUnplanned();
        planned.addAll(unplanned);
        List<String> collect = planned.stream().map(DeviceStopTypeEnum::getName).collect(Collectors.toList());
        //2、获取所有停机记录
        LambdaQueryWrapper<RecordDeviceDayRunEntity> runWrapper = new LambdaQueryWrapper<>();
        runWrapper.eq(RecordDeviceDayRunEntity::getDeviceId, deviceId)
                .eq(RecordDeviceDayRunEntity::getOrderNumber, orderNumber)
                .eq(RecordDeviceDayRunEntity::getRecordDate, dateStr)
                .in(RecordDeviceDayRunEntity::getStopType, collect);
        List<RecordDeviceDayRunEntity> stopEntities = deviceDayRunMapper.selectList(runWrapper);
        //上班时间、理论速度
        LambdaQueryWrapper<DeviceCalendarEntity> calendarWrapper = new LambdaQueryWrapper<>();
        calendarWrapper.eq(DeviceCalendarEntity::getDeviceId, deviceId)
                .eq(DeviceCalendarEntity::getOrderNumber, orderNumber)
                .eq(DeviceCalendarEntity::getCalendarDate, dateStr);
        DeviceCalendarEntity calendarEntity = calendarMapper.selectOne(calendarWrapper);
        //【产品经理说要区分开数据为0和没有数据，所以以下代码疯狂堆if语句】
        Double theoreticalSpeed = null;
        //Double workDuration = null;
        if (calendarEntity != null) {
            theoreticalSpeed = calendarEntity.getTheoreticalSpeed();
        }

        Double loadTime = OeeUtil.calculateLoadTime(stopEntities, calendarEntity);
        Double runTime = OeeUtil.calculateRunTime(stopEntities, finishEntity);
        //性能利用率
        Double performance = null;
        if (amount != null && theoreticalSpeed != null && runTime != null && theoreticalSpeed != 0 && runTime != 0) {
            performance = OeeUtil.calculatePerformance(amount, theoreticalSpeed, runTime);
        }
        //时间利用率
        Double timeEfficiency = null;
        if (runTime != null && loadTime != null && loadTime != 0) {
            timeEfficiency = OeeUtil.calculateTimeEfficiency(runTime, loadTime);
        }
        //合格率
        Double yield = null;
        if (amount != null && unqualified != null && amount != 0) {
            yield = OeeUtil.calculateYield(amount, unqualified);
        }
        //OEE
        Double oee = null;
        if (performance != null && timeEfficiency != null && yield != null) {
            oee = OeeUtil.calculateOee(performance, timeEfficiency, yield);
        }
        if (todayUnion != null) {
            LambdaUpdateWrapper<RecordDeviceDayUnionEntity> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(RecordDeviceDayUnionEntity::getId, todayUnion.getId())
                    .set(RecordDeviceDayUnionEntity::getTheoreticalSpeed, theoreticalSpeed)
                    .set(RecordDeviceDayUnionEntity::getAmount, amount)
                    .set(RecordDeviceDayUnionEntity::getUnqualified, unqualified)
                    .set(RecordDeviceDayUnionEntity::getLoadTime, loadTime)
                    .set(RecordDeviceDayUnionEntity::getRunTime, runTime)
                    .set(RecordDeviceDayUnionEntity::getPerformance, performance)
                    .set(RecordDeviceDayUnionEntity::getTimeEfficiency, timeEfficiency)
                    .set(RecordDeviceDayUnionEntity::getYield, yield)
                    .set(RecordDeviceDayUnionEntity::getOee, oee);
            this.update(updateWrapper);
        } else {
            entity.setRecordDate(recordDate);
            entity.setTheoreticalSpeed(theoreticalSpeed);
            entity.setAmount(amount);
            entity.setUnqualified(unqualified);
            entity.setLoadTime(loadTime);
            entity.setRunTime(runTime);
            entity.setPerformance(performance);
            entity.setTimeEfficiency(timeEfficiency);
            entity.setYield(yield);
            entity.setOee(oee);
            this.save(entity);
        }
        //工单联合表需要更新或新增
        calculateOrderUnion(deviceId, orderNumber);
        //更新日表
        LambdaQueryWrapper<RecordDeviceDayUnionEntity> dayUnionLambda = new LambdaQueryWrapper<>();
        dayUnionLambda.eq(RecordDeviceDayUnionEntity::getDeviceId, deviceId)
                .eq(RecordDeviceDayUnionEntity::getRecordDate, dateStr);
        List<RecordDeviceDayUnionEntity> list = this.list(dayUnionLambda);
        RecordDeviceDayUnionEntity deviceDayUnion = this.setAllRate(list);

        DeviceEntity device = deviceService.getById(deviceId);
        if(device != null) {
            metricsOeeService.calculateDeviceDayOee(device, deviceDayUnion, dateStr, recordDate);
        }
    }



    public RecordDeviceDayUnionEntity setAllRate(List<RecordDeviceDayUnionEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return RecordDeviceDayUnionEntity.builder().build();
        }
        double theoreticalSpeed = list.stream().filter(o -> o.getTheoreticalSpeed() != null).mapToDouble(RecordDeviceDayUnionEntity::getTheoreticalSpeed).min().orElse(0.0);
        double amount = list.stream().filter(o -> o.getAmount() != null).mapToDouble(RecordDeviceDayUnionEntity::getAmount).sum();
        double unqualified = list.stream().filter(o -> o.getUnqualified() != null).mapToDouble(RecordDeviceDayUnionEntity::getUnqualified).sum();
        double runTime = list.stream().filter(o -> o.getRunTime() != null).mapToDouble(RecordDeviceDayUnionEntity::getRunTime).sum();
        double loadTime = list.stream().filter(o -> o.getLoadTime() != null).mapToDouble(RecordDeviceDayUnionEntity::getLoadTime).sum();
        RecordDeviceDayUnionEntity unionEntity = RecordDeviceDayUnionEntity.builder()
                .theoreticalSpeed(theoreticalSpeed)
                .amount(amount)
                .unqualified(unqualified)
                .runTime(runTime)
                .loadTime(loadTime)
                .build();
        Double yield = null;
        if (amount != 0) {
            yield = OeeUtil.calculateYield(amount, unqualified);
            unionEntity.setYield(yield);
        }
        Double performance = null;
        if (theoreticalSpeed != 0 && runTime != 0) {
            performance = OeeUtil.calculatePerformance(amount, theoreticalSpeed, runTime);
            unionEntity.setPerformance(performance);
        }
        Double timeEfficiency = null;
        if (loadTime != 0) {
            timeEfficiency = OeeUtil.calculateTimeEfficiency(runTime, loadTime);
            unionEntity.setTimeEfficiency(timeEfficiency);
        }
        if (yield != null && performance != null && timeEfficiency != null) {
            Double oee = OeeUtil.calculateOee(performance, timeEfficiency, yield);
            unionEntity.setOee(oee);
        }
        return unionEntity;
    }

    private void calculateOrderUnion(Integer deviceId, String orderNumber) {
        LambdaQueryWrapper<RecordDeviceDayUnionEntity> dayUnionLambda = new LambdaQueryWrapper<>();
        dayUnionLambda.eq(RecordDeviceDayUnionEntity::getDeviceId, deviceId)
                .eq(RecordDeviceDayUnionEntity::getOrderNumber, orderNumber);
        List<RecordDeviceDayUnionEntity> list = this.list(dayUnionLambda);
        RecordDeviceDayUnionEntity entity = setAllRate(list);

        LambdaQueryWrapper<RecordDeviceOrderUnionEntity> lambdaWrapper = new LambdaQueryWrapper<>();
        lambdaWrapper.eq(RecordDeviceOrderUnionEntity::getDeviceId, deviceId)
                .eq(RecordDeviceOrderUnionEntity::getOrderNumber, orderNumber);
        RecordDeviceOrderUnionEntity orderUnion = orderUnionService.getOne(lambdaWrapper);
        if (orderUnion == null) {
            RecordDeviceOrderUnionEntity build = RecordDeviceOrderUnionEntity.builder()
                    .deviceId(deviceId)
                    .orderNumber(orderNumber)
                    .theoreticalSpeed(entity.getTheoreticalSpeed())
                    .amount(entity.getAmount())
                    .unqualified(entity.getUnqualified())
                    .runTime(entity.getRunTime())
                    .loadTime(entity.getLoadTime())
                    .performance(entity.getPerformance())
                    .timeEfficiency(entity.getTimeEfficiency())
                    .yield(entity.getYield())
                    .oee(entity.getOee())
                    .createTime(new Date())
                    .build();
            orderUnionService.save(build);
        } else {
            LambdaUpdateWrapper<RecordDeviceOrderUnionEntity> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(RecordDeviceOrderUnionEntity::getId, orderUnion.getId())
                    .set(RecordDeviceOrderUnionEntity::getTheoreticalSpeed, entity.getTheoreticalSpeed())
                    .set(RecordDeviceOrderUnionEntity::getAmount, entity.getAmount())
                    .set(RecordDeviceOrderUnionEntity::getUnqualified, entity.getUnqualified())
                    .set(RecordDeviceOrderUnionEntity::getLoadTime, entity.getLoadTime())
                    .set(RecordDeviceOrderUnionEntity::getRunTime, entity.getRunTime())
                    .set(RecordDeviceOrderUnionEntity::getPerformance, entity.getPerformance())
                    .set(RecordDeviceOrderUnionEntity::getTimeEfficiency, entity.getTimeEfficiency())
                    .set(RecordDeviceOrderUnionEntity::getYield, entity.getYield())
                    .set(RecordDeviceOrderUnionEntity::getOee, entity.getOee());
            orderUnionService.update(updateWrapper);
        }
    }

    private RecordDeviceDayUnionEntity getTodayUnionEntity(Integer deviceId, String orderNumber, String today) {
        LambdaQueryWrapper<RecordDeviceDayUnionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecordDeviceDayUnionEntity::getDeviceId, deviceId)
                .eq(RecordDeviceDayUnionEntity::getOrderNumber, orderNumber)
                .eq(RecordDeviceDayUnionEntity::getRecordDate, today);
        return this.getOne(wrapper);
    }

    /**
     * 导出excel
     *
     * @param deviceId
     * @param start
     * @param end
     * @param response
     */
    @Override
    public void export(Integer deviceId, String start, String end, HttpServletResponse response) {
        List<RecordDeviceDayUnionEntity> unionEntities = getListByDay(deviceId, start, end);

        String[] title = {"日期", "批号", "OEE", "时间开动率", "性能开动率", "合格品率", "理论生产速度", "开动时间", "负荷时间", "当天该批次生产总量", "当天该批次不良品数"};
        List<String> titles = Arrays.stream(title).collect(Collectors.toList());
        List<List<String>> strings = new ArrayList<>();
        strings.add(titles);
        for (RecordDeviceDayUnionEntity entity : unionEntities) {
            ArrayList<String> list = new ArrayList<>();
            list.add(entity.getRecordDate() + "");
            list.add(entity.getOrderNumber());
            list.add(entity.getOee() + "");
            list.add(entity.getTimeEfficiency() + "");
            list.add(entity.getPerformance() + "");
            list.add(entity.getYield() + "");
            list.add(entity.getTheoreticalSpeed() + "");
            list.add(entity.getRunTime() + "");
            list.add(entity.getLoadTime() + "");
            list.add(entity.getAmount() + "");
            list.add(entity.getUnqualified() + "");
            strings.add(list);
        }
        try {
            ExcelUtil.exportWithContent(strings, response);
        } catch (IOException e) {
            log.error("导出excel异常", e);
        }

    }

    private List<RecordDeviceDayUnionEntity> getListByDay(Integer deviceId, String start, String end) {
        LambdaQueryWrapper<RecordDeviceDayUnionEntity> lambda = new LambdaQueryWrapper<>();
        lambda.eq(RecordDeviceDayUnionEntity::getDeviceId, deviceId);
        if (StringUtils.isNotBlank(start) && StringUtils.isNotBlank(end)) {
            start = DateUtil.dateToDateTime(start, DateUtil.DATETIME_FORMAT);
            end = DateUtil.dateToDateTime(end, DateUtil.DATETIME_FORMAT);
            lambda.between(RecordDeviceDayUnionEntity::getRecordDate, start, end);
        }
        lambda.orderByAsc(RecordDeviceDayUnionEntity::getRecordDate);
        return this.list(lambda);
    }
}
