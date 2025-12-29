package com.yelink.dfs.service.impl.device;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.device.DeviceCalendarEntity;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.DeviceDownVo;
import com.yelink.dfs.entity.device.dto.DurationVo;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.CraftEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceDayUnionEntity;
import com.yelink.dfs.mapper.device.DeviceCalendarMapper;
import com.yelink.dfs.service.device.DeviceCalendarService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.product.CraftService;
import com.yelink.dfs.service.product.ProcedureDeviceTypeService;
import com.yelink.dfs.service.target.record.RecordDeviceDayUnionService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-05-22 11:46
 */
@Slf4j
@Service
public class DeviceCalendarServiceImpl extends ServiceImpl<DeviceCalendarMapper, DeviceCalendarEntity> implements DeviceCalendarService {

    public static final String NULL = "null";
    @Resource
    private CraftService craftService;
    @Resource
    private RecordDeviceDayUnionService deviceDayUnionService;
    @Resource
    private ProcedureDeviceTypeService procedureDeviceTypeService;

    private static final String COMMA = ",";
    private static final String DASH = "-";
    private static final String SPACE = " ";
    private static final String COLON = ":";


    /**
     * 工单发放后，添加设备生产计划
     *
     * @param workOrderEntity
     */
    @Async
    @Override
    public void addDevicePlan(WorkOrderEntity workOrderEntity) {
        Date now = new Date();
        String orderNumber = workOrderEntity.getWorkOrderNumber();
        Date startDate = workOrderEntity.getStartDate();
        Date endDate = workOrderEntity.getEndDate();
        Integer lineId = workOrderEntity.getLineId();
        String materialCode = workOrderEntity.getMaterialCode();
        String workOrderName = workOrderEntity.getWorkOrderName();
        if (startDate.after(endDate)) {
            throw new ResponseException("开始时间不可晚于结束时间");
        }
        List<Date> betweenDate = DateUtil.getBetweenDate(startDate, endDate);

        CraftEntity craft = craftService.getCraftByMaterialCode(materialCode);
        //查询工艺所有带设备类型的工序
        Map<Integer, Double> deviceSpeedMap = new HashMap<>();
        if (craft != null) {
            deviceSpeedMap = procedureDeviceTypeService.getAllDeviceSpeedInCraft(craft.getCraftId());
        }
        DeviceService deviceService = SpringUtil.getBean(DeviceService.class);
        //获取产线下的所有设备
        List<DeviceEntity> devices = deviceService.getAllDevicesInLine(lineId);
        List<DeviceCalendarEntity> calendarEntities = new ArrayList<>();
        for (DeviceEntity device : devices) {
            Integer modelId = device.getModelId();
            Double speed = null;
            if (deviceSpeedMap.containsKey(modelId)) {
                speed = deviceSpeedMap.get(modelId);
            }
            for (Date date : betweenDate) {
                DeviceCalendarEntity build = DeviceCalendarEntity.builder()
                        .deviceId(device.getDeviceId())
                        .orderNumber(orderNumber)
                        .orderName(workOrderName)
                        .theoreticalSpeed(speed)
                        .calendarDate(date)
                        .week(DateUtil.getDayNameOfWeek(date))
                        .createTime(now)
                        .updateTime(now)
                        .build();
                calendarEntities.add(build);
            }
        }
        this.saveBatch(calendarEntities);
    }

    @Override
    public List<DeviceCalendarEntity> getList(Integer deviceId, String start, String end) {
        SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATE_FORMAT);
        Date startDate, endDate;
        List<Date> dateList = new ArrayList<>();
        if (StringUtils.isBlank(start) || StringUtils.isBlank(end)) {
            List<Date> dates = DateUtil.getMonthStartAndEnd(new Date());
            startDate = dates.get(0);
            endDate = dates.get(1);
            dateList = DateUtil.getBetweenDate(startDate, endDate);
            start = format.format(startDate);
            end = format.format(endDate);
        } else {
            try {
                startDate = format.parse(start);
                endDate = format.parse(end);
                dateList = DateUtil.getBetweenDate(startDate, endDate);
            } catch (ParseException e) {
                log.error("",e);
            }
        }
        LambdaQueryWrapper<DeviceCalendarEntity> lambda = new LambdaQueryWrapper<>();
        lambda.eq(DeviceCalendarEntity::getDeviceId, deviceId)
                .between(DeviceCalendarEntity::getCalendarDate, start, end)
                .orderByDesc(DeviceCalendarEntity::getCreateTime);
        List<DeviceCalendarEntity> list = this.list(lambda);
        Map<String, List<DeviceCalendarEntity>> listMap = list.stream()
                .collect(Collectors.groupingBy(o -> format.format(o.getCalendarDate())));
        for (Date date : dateList) {
            String s = format.format(date);
            if (!listMap.containsKey(s)) {
                DeviceCalendarEntity build = DeviceCalendarEntity.builder()
                        .calendarDate(date)
                        .week(DateUtil.getDayNameOfWeek(date))
                        .build();
                list.add(build);
            }
        }
        list.sort((Comparator.comparing(DeviceCalendarEntity::getCalendarDate)));
        return list;
    }

    /**
     * 修改设备日历
     *
     * @param entity
     */
    @Override
    public void updateDeviceCalendar(DeviceCalendarEntity entity) {
        Integer id = entity.getId();
        DeviceCalendarEntity calendarEntity = this.getById(id);
        setAllTime(entity);
        LambdaUpdateWrapper<DeviceCalendarEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(DeviceCalendarEntity::getId, entity.getId())
                .set(DeviceCalendarEntity::getShift, entity.getShift())
                .set(DeviceCalendarEntity::getWorkTime, entity.getWorkTime())
                .set(DeviceCalendarEntity::getRestTime, entity.getRestTime())
                .set(DeviceCalendarEntity::getDownTime, entity.getDownTime())
                .set(DeviceCalendarEntity::getWorkDuration, entity.getWorkDuration())
                .set(DeviceCalendarEntity::getRestDuration, entity.getRestDuration())
                .set(DeviceCalendarEntity::getDownDuration, entity.getDownDuration());
        this.update(wrapper);
        Double theoreticalSpeed = entity.getTheoreticalSpeed();
        if (theoreticalSpeed != null && !theoreticalSpeed.equals(calendarEntity.getTheoreticalSpeed())) {
            LambdaUpdateWrapper<DeviceCalendarEntity> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(DeviceCalendarEntity::getOrderNumber, entity.getOrderNumber())
                    .eq(DeviceCalendarEntity::getDeviceId, entity.getDeviceId())
                    .set(DeviceCalendarEntity::getTheoreticalSpeed, entity.getTheoreticalSpeed());
            this.update(updateWrapper);
        }
        if (!CollectionUtils.isEmpty(entity.getWorkTimeList())) {
            //计算设备的当天工单各项值
            String orderNumber = entity.getOrderNumber();
            if (StringUtils.isNotBlank(orderNumber)) {
                deviceDayUnionService.calculateRate(
                        RecordDeviceDayUnionEntity.builder()
                                .deviceId(entity.getDeviceId())
                                .orderNumber(orderNumber)
                                .recordDate(DateUtil.getDayBegin(entity.getCalendarDate()))
                                .build());
            }
        }
    }

    /**
     * 获取日历详情
     *
     * @param id
     * @return
     */
    @Override
    public DeviceCalendarEntity getDetail(Integer id) {

        DeviceCalendarEntity calendarEntity = this.getById(id);
        if (calendarEntity == null) {
            return null;
        }
        getAllTime(calendarEntity);
        return calendarEntity;
    }

    /**
     * 更改理论生产速度
     *
     * @param deviceId
     * @param orderNumber
     * @param speed
     */
    @Override
    public void changeTheoreticalSpeed(Integer deviceId, String orderNumber, Double speed) {
        LambdaQueryWrapper<DeviceCalendarEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeviceCalendarEntity::getOrderNumber, orderNumber)
                .eq(DeviceCalendarEntity::getDeviceId, deviceId).last("limit 1");
        DeviceCalendarEntity one = this.getOne(wrapper);
        if (one == null) {
            return;
        }
        if (speed != null && !speed.equals(one.getTheoreticalSpeed())) {
            LambdaUpdateWrapper<DeviceCalendarEntity> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(DeviceCalendarEntity::getOrderNumber, orderNumber)
                    .eq(DeviceCalendarEntity::getDeviceId, deviceId)
                    .set(DeviceCalendarEntity::getTheoreticalSpeed, speed);
            this.update(updateWrapper);
        }

    }

    /**
     * 处理时间
     *
     * @param entity
     */
    private void setAllTime(DeviceCalendarEntity entity) {
        List<DurationVo> workTimeList = entity.getWorkTimeList();
        List<DurationVo> restTimeList = entity.getRestTimeList();
        List<DeviceDownVo> downTimeList = entity.getDownTimeList();
        List<String> workStr = new ArrayList<>();
        List<String> restStr = new ArrayList<>();
        List<String> downStr = new ArrayList<>();
        double workDuration = 0;
        double restDuration = 0;
        double downDuration = 0;
        for (DurationVo durationVo : workTimeList) {
            double duration = getDuration(durationVo, workStr);
            workDuration += duration;
        }
        for (DurationVo durationVo : restTimeList) {
            double duration = getDuration(durationVo, restStr);
            restDuration += duration;
        }
        for (DeviceDownVo downVo : downTimeList) {
            String startStr = downVo.getStartDate();
            String endStr = downVo.getEndDate();
            if (StringUtils.isBlank(startStr) || StringUtils.isBlank(endStr)
                    || startStr.contains(NULL) || endStr.contains(NULL)) {
                continue;
            }
            double duration = DateUtil.getDurationDaySpan(startStr, endStr);
            String str = downVo.getDownType() + SPACE + startStr + DASH + endStr;
            downStr.add(str);
            downDuration += duration;
        }
        entity.setWorkTime(String.join(COMMA, workStr));
        entity.setRestTime(String.join(COMMA, restStr));
        entity.setDownTime(String.join(COMMA, downStr));
        entity.setWorkDuration(workDuration);
        entity.setRestDuration(restDuration);
        entity.setDownDuration(downDuration);
    }

    private double getDuration(DurationVo durationVo, List<String> list) {
        String startStr = durationVo.getStartDate();
        String endStr = durationVo.getEndDate();
        if (StringUtils.isBlank(startStr) || StringUtils.isBlank(endStr)
                || startStr.contains(NULL) || endStr.contains(NULL)) {
            return 0;
        }
        double duration = DateUtil.getDurationDaySpan(startStr, endStr);
        String str = startStr + DASH + endStr;
        list.add(str);
        return duration;
    }

    /**
     * 获取时间
     *
     * @param calendarEntity
     */
    private void getAllTime(DeviceCalendarEntity calendarEntity) {
        String workTime = calendarEntity.getWorkTime();
        String restTime = calendarEntity.getRestTime();
        String downTime = calendarEntity.getDownTime();
        if (StringUtils.isNotBlank(workTime)) {
            ArrayList<DurationVo> workTimeList = new ArrayList<>();
            String[] works = workTime.split(COMMA);
            for (String s : works) {
                String[] strings = s.trim().split(DASH);
                workTimeList.add(DurationVo.builder().startDate(strings[0]).endDate(strings[1]).build());
            }
            calendarEntity.setWorkTimeList(workTimeList);
        }
        if (StringUtils.isNotBlank(restTime)) {
            ArrayList<DurationVo> restTimeList = new ArrayList<>();
            String[] rests = restTime.split(COMMA);
            for (String s : rests) {
                String[] strings = s.trim().split(DASH);
                restTimeList.add(DurationVo.builder().startDate(strings[0]).endDate(strings[1]).build());
            }
            calendarEntity.setRestTimeList(restTimeList);
        }
        if (StringUtils.isNotBlank(downTime)) {
            ArrayList<DeviceDownVo> downTimeList = new ArrayList<>();
            String[] downs = downTime.split(COMMA);
            for (String s : downs) {
                String[] split = s.split(SPACE);
                String[] strings = split[1].trim().split(DASH);
                downTimeList.add(DeviceDownVo.builder().downType(split[0]).startDate(strings[0]).endDate(strings[1]).build());
            }
            calendarEntity.setDownTimeList(downTimeList);
        }
    }
}
