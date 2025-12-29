package com.yelink.dfs.service.impl.shift;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.device.dto.DurationVo;
import com.yelink.dfs.entity.shift.ShiftDTO;
import com.yelink.dfs.entity.shift.ShiftEntity;
import com.yelink.dfs.entity.work.calendar.WorkCalendarEntity;
import com.yelink.dfs.entity.work.calendar.dto.TimeRangeDTO;
import com.yelink.dfs.mapper.shift.ShiftMapper;
import com.yelink.dfs.open.v1.shift.dto.ShiftInsertDTO;
import com.yelink.dfs.open.v1.shift.dto.ShiftSelectDTO;
import com.yelink.dfs.open.v1.shift.dto.ShiftUpdateDTO;
import com.yelink.dfs.open.v2.common.constant.BatchOperationErrorType;
import com.yelink.dfs.open.v2.common.util.BatchOperationResultBuilder;

import com.yelink.dfs.open.v2.shift.dto.ShiftInsertOrUpdateDTO;
import com.yelink.dfs.open.v2.shift.dto.ShiftQueryDTO;
import com.yelink.dfs.open.v2.shift.vo.ShiftBatchDeleteResultVO;
import com.yelink.dfs.open.v2.shift.vo.ShiftBatchInsertResultVO;
import com.yelink.dfs.open.v2.shift.vo.ShiftBatchUpdateResultVO;
import com.yelink.dfs.open.v2.shift.vo.ShiftSyncResultVO;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.impl.work.calendar.WorkCalendarServiceImpl;
import com.yelink.dfs.service.shift.ShiftService;
import com.yelink.dfs.service.work.calendar.WorkCalendarService;
import com.yelink.dfs.utils.SqlUtil;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.dfs.TimeDTO;
import com.yelink.dfscommon.exception.BatchOperationException;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.MathUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-05-21 14:14
 */
@Service
public class ShiftServiceImpl extends ServiceImpl<ShiftMapper, ShiftEntity> implements ShiftService {

    @Resource
    private DictService dictService;
    @Resource
    private RedisTemplate<String, String> redisTemplate;
    @Resource
    protected MessagePushToKafkaService messagePushToKafkaService;
    @Resource
    private WorkCalendarService workCalendarService;

    /**
     * 查询班次配置
     */
    @Override
    public Page<ShiftEntity> getList(String shiftType, Integer currentPage, Integer size) {
        LambdaQueryChainWrapper<ShiftEntity> shiftEntityLambdaQueryChainWrapper = this.lambdaQuery()
                .like(StringUtils.isNotBlank(shiftType), ShiftEntity::getShiftType, shiftType)
                .orderByDesc(ShiftEntity::getCreateTime)
                .orderByDesc(ShiftEntity::getId);
        Page<ShiftEntity> page;
        if (currentPage != null && size != null) {
            page = shiftEntityLambdaQueryChainWrapper.page(new Page<>(currentPage, size));
        } else {
            List<ShiftEntity> list = shiftEntityLambdaQueryChainWrapper.list();
            page = page(new Page<>(1, Integer.MAX_VALUE));
            page.setRecords(list);
        }
        List<ShiftEntity> records = page.getRecords();
        showExtendInfo(records);
        return page;
    }

    private void showExtendInfo(List<ShiftEntity> records) {
        for (ShiftEntity entity : records) {
            entity.setWorkTimeList(stringConvertList(entity.getWorkTime()));
            entity.setBreakTimeList(stringConvertList(entity.getBreakTime()));
        }
    }

    /**
     * 按id查询
     *
     * @param id
     * @return
     */
    @Override
    public ShiftEntity selectById(Integer id) {
        ShiftEntity r = this.getById(id);
        if (r != null) {
            showExtendInfo(Collections.singletonList(r));
        }
        return r;
    }

    /**
     * 增加
     *
     * @param shiftEntity
     * @return
     */
    @Override
    public boolean addEntity(ShiftEntity shiftEntity) {
        LambdaUpdateWrapper<ShiftEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(ShiftEntity::getShiftType, shiftEntity.getShiftType());
        ShiftEntity result = this.getOne(wrapper);
        if (result != null) {
            throw new ResponseException(RespCodeEnum.SHIFT_TYPE_DUPLICATE);
        }
        checkAndSetEntity(shiftEntity);
        shiftEntity.setUpdateTime(shiftEntity.getCreateTime());
        boolean save = this.save(shiftEntity);
        messagePushToKafkaService.pushNewMessage(shiftEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.SHIFT_ADD_MESSAGE);
        deleteShitTimeKey();
        return save;
    }

    /**
     * 修改
     *
     * @param shiftEntity
     * @return
     */
    @Override
    public boolean updateEntity(ShiftEntity shiftEntity) {
        LambdaUpdateWrapper<ShiftEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(ShiftEntity::getShiftType, shiftEntity.getShiftType());
        ShiftEntity result = this.getOne(wrapper);
        if (result != null && !result.getId().equals(shiftEntity.getId())) {
            throw new ResponseException(RespCodeEnum.SHIFT_TYPE_DUPLICATE);
        }
        checkAndSetEntity(shiftEntity);
        boolean update = this.updateById(shiftEntity);
        messagePushToKafkaService.pushNewMessage(shiftEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.SHIFT_UPDATE_MESSAGE);
        deleteShitTimeKey();
        // 调整班次配置后需要同步变更工作日历
        ArrayList<DurationVo> workTimeList = stringConvertList(shiftEntity.getWorkTime());
        ArrayList<DurationVo> downTimeList = stringConvertList(shiftEntity.getBreakTime());
        List<TimeRangeDTO> workTimeRangeDTOS = workTimeList.stream().map(o -> TimeRangeDTO.builder()
                .name(shiftEntity.getShiftType())
                .start(formatTimeWithSeconds(o.getStartDate()))
                .end(formatTimeWithSeconds(o.getEndDate()))
                .build()).collect(Collectors.toList());
        List<TimeRangeDTO> downTimeRangeDTOS = downTimeList.stream().map(o -> TimeRangeDTO.builder()
                .name(shiftEntity.getShiftType())
                .start(formatTimeWithSeconds(o.getStartDate()))
                .end(formatTimeWithSeconds(o.getEndDate()))
                .build()).collect(Collectors.toList());

        workCalendarService.lambdaUpdate()
                .eq(WorkCalendarEntity::getName, shiftEntity.getShiftType())
                .set(WorkCalendarEntity::getWorkCalendarTime, workCalendarService.setWorkCalendarTimes(workTimeRangeDTOS))
                .set(WorkCalendarEntity::getDownTime, workCalendarService.setDownTimes(downTimeRangeDTOS))
                .update();
        return update;
    }


    /**
     * 将时间字符串从 "HH:mm" 格式化为 "HH:mm:ss"，默认秒数为 00。
     *
     * @param timeStr 输入的时间字符串（格式为 "HH:mm"）
     * @return 格式化后的时间字符串（格式为 "HH:mm:ss"）
     */
    public static String formatTimeWithSeconds(String timeStr) {
        // 定义输入和输出的时间格式
        DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("HH:mm");
        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        // 解析输入的时间字符串
        LocalTime time = LocalTime.parse(timeStr, inputFormatter);
        // 格式化为新的字符串（添加秒数为 00）
        return time.format(outputFormatter);
    }


    /**
     * 删除班次配置
     *
     * @param id
     * @return
     */
    @Override
    public boolean delEntity(Integer id) {
        ShiftEntity shiftEntity = this.getById(id);
        if (shiftEntity == null) {
            return false;
        }
        boolean remove = this.removeById(id);
        messagePushToKafkaService.pushOldMessage(shiftEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.SHIFT_UPDATE_MESSAGE);
        deleteShitTimeKey();
        return remove;
    }

    /**
     * 校验和计算数据
     *
     * @param shiftEntity
     */
    private void checkAndSetEntity(ShiftEntity shiftEntity) {
        Date now = new Date();
        LocalDateTime outputBeginTime = DateUtil.parseToLocalDateTime(dictService.getDayOutputBeginTime(now));
        LocalDate recordDate = DateUtil.parseToLocalDate(dictService.getRecordDate(now));
        //去除前端传过来的空数据
        // 处理 workTimeList 为 null 的情况
        List<DurationVo> workTimeList = shiftEntity.getWorkTimeList() == null ?
                new ArrayList<>() :
                shiftEntity.getWorkTimeList().stream()
                        .filter(o -> StringUtils.isNotBlank(o.getStartDate()) && StringUtils.isNotBlank(o.getEndDate()))
                        .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(workTimeList)) {
            throw new ResponseException(RespCodeEnum.SHIFT_WORK_TIME_IS_BLANK);
        }
        // 处理 breakTimeList 为 null 的情况
        List<DurationVo> breakTimeList = shiftEntity.getBreakTimeList() == null ?
                new ArrayList<>() :
                shiftEntity.getBreakTimeList().stream()
                        .filter(o -> StringUtils.isNotBlank(o.getStartDate()) && StringUtils.isNotBlank(o.getEndDate()))
                        .collect(Collectors.toList());
        //前端list格式化成数据库可保存字符串
        String workTime = listConvertString(workTimeList);
        String breakTime = listConvertString(breakTimeList);
        shiftEntity.setWorkTime(workTime);
        shiftEntity.setBreakTime(breakTime);
        //计算工作时间时长，休息时间时长
        //1、计算休息时长 = 休息开始时间 - 休息结束时间  之和  （每个时间段结束时间要默认增加60秒，因为班次结束时间只能配置到分钟，不能配置到秒钟  时间转换增加了年月日以及跨天日期）
        for (DurationVo durationVo : breakTimeList) {
            durationVo.setStart(LocalDateTime.of(recordDate, LocalTime.parse(durationVo.getStartDate(), DateTimeFormatter.ofPattern(DateUtil.HOUR_MIN_FORMAT))));
            durationVo.setEnd(LocalDateTime.of(recordDate, LocalTime.parse(durationVo.getEndDate(), DateTimeFormatter.ofPattern(DateUtil.HOUR_MIN_FORMAT))));

            if (durationVo.getStart().isBefore(outputBeginTime)) {
                durationVo.setStart(durationVo.getStart().plusDays(1));
            }
            //结束时间小于今天的开始时间则+1天，结束时间不可能等于今天的开始时间，所以等于的时候也要+1天
            if (durationVo.getEnd().isBefore(outputBeginTime) || durationVo.getEnd().isEqual(outputBeginTime)) {
                durationVo.setEnd(durationVo.getEnd().plusDays(1));
            }
        }
        long breakTimeSeconds = breakTimeList.stream().mapToLong(durationVo -> Duration.between(durationVo.getStart(), durationVo.getEnd()).getSeconds()).sum();
        double breakDuration = MathUtil.divideDouble(breakTimeSeconds, 3600, 2, RoundingMode.HALF_UP);
        shiftEntity.setBreakDuration(breakDuration);
        //2、计算工作时间时长 （工作开始时间 + 工作结束时间 之和） - （休息开始时间 - 休息结束时间  之和 ）+ 工作之外的休息时间 之和
        for (DurationVo durationVo : workTimeList) {
            durationVo.setStart(LocalDateTime.of(recordDate, LocalTime.parse(durationVo.getStartDate(), DateTimeFormatter.ofPattern(DateUtil.HOUR_MIN_FORMAT))));
            durationVo.setEnd(LocalDateTime.of(recordDate, LocalTime.parse(durationVo.getEndDate(), DateTimeFormatter.ofPattern(DateUtil.HOUR_MIN_FORMAT))));
            //开始时间大于结束时间，说明结束时间跨天，需要+24小时    =》 24 + 结束时间 - 开始时间
            if (durationVo.getStart().isBefore(outputBeginTime)) {
                durationVo.setStart(durationVo.getStart().plusDays(1));
            }
            if (durationVo.getEnd().isBefore(outputBeginTime) || durationVo.getEnd().isEqual(outputBeginTime)) {
                durationVo.setEnd(durationVo.getEnd().plusDays(1));
            }
        }
        //休息之外的时间
        //workTimeList转成TimeRangeDTO类型
        List<TimeRangeDTO> workTimeRangeList = workTimeList.stream().map(workDurationVo -> TimeRangeDTO.builder()
                .startDate(workDurationVo.getStart())
                .endDate(workDurationVo.getEnd())
                .start(workDurationVo.getStartDate())
                .end(workDurationVo.getEndDate())
                .build()).collect(Collectors.toList());
        //breakTimeList转成TimeRangeDTO类型
        List<TimeRangeDTO> breakTimeRangeList = breakTimeList.stream().map(breakDurationVo -> TimeRangeDTO.builder()
                .startDate(breakDurationVo.getStart())
                .endDate(breakDurationVo.getEnd())
                .start(breakDurationVo.getStartDate())
                .end(breakDurationVo.getEndDate())
                .build()).collect(Collectors.toList());

        List<TimeRangeDTO> works = WorkCalendarServiceImpl.removeDuplicates(workTimeRangeList);
        List<TimeRangeDTO> downs = WorkCalendarServiceImpl.removeDuplicates(breakTimeRangeList);
        WorkCalendarServiceImpl.workTimesMinusDownTimes(works, downs);

        long workTimeSeconds = works.stream().mapToLong(durationVo -> Duration.between(durationVo.getStartDate(), durationVo.getEndDate()).getSeconds()).sum();

        double workDuration = MathUtil.divideDouble(workTimeSeconds, 3600, 2, RoundingMode.HALF_UP);
        shiftEntity.setWorkDuration(workDuration);
    }


    /**
     * 字符串时间段转换成list
     *
     * @param timeStr
     * @return
     */
    private ArrayList<DurationVo> stringConvertList(String timeStr) {
        ArrayList<DurationVo> list = new ArrayList<>();
        if (StringUtils.isBlank(timeStr)) {
            return list;
        }
        String[] strings = timeStr.trim().split(",");
        for (String string : strings) {
            String[] split = string.split("-");
            list.add(DurationVo.builder().startDate(split[0]).endDate(split[1]).build());
        }
        return list;
    }

    /**
     * list转换成特殊符号隔开字符串
     *
     * @param timeList
     * @return
     */
    private String listConvertString(List<DurationVo> timeList) {
        if (CollectionUtils.isEmpty(timeList)) {
            return "";
        }
        ArrayList<String> list = new ArrayList<>();
        for (DurationVo durationVo : timeList) {
            String startDate = durationVo.getStartDate();
            String endDate = durationVo.getEndDate();
            if (StringUtils.isBlank(startDate) || StringUtils.isBlank(endDate)) {
                continue;
            }
            String timeStr = startDate + "-" + endDate;
            list.add(timeStr);
        }
        return String.join(",", list);
    }

    @Override
    public ShiftDTO getShitByCurrentTime() {
        return getShitByTime(new Date());
    }

    @Override
    public ShiftDTO getShitByTime(Date date) {
        Date recordDate = dictService.getRecordDate(date);
        String recordDateStr = DateUtil.dateStr(recordDate);

        String shitTimeKey = RedisKeyPrefix.getShitTimeKey(recordDateStr);
        //缓存获取班次
        String shiftsJson = redisTemplate.opsForValue().get(shitTimeKey);

        List<ShiftDTO> shiftDTOS = JSON.parseArray(shiftsJson, ShiftDTO.class);
        if (CollectionUtils.isEmpty(shiftDTOS)) {
            shiftDTOS = getShiftDTO(date, recordDateStr);
            redisTemplate.opsForValue().set(shitTimeKey, JSON.toJSONString(shiftDTOS), 1, TimeUnit.DAYS);
        }

        long nowTimeStamp = date.getTime();
        for (ShiftDTO shiftDTO : shiftDTOS) {
            List<ShiftDTO.TimeRange> workTimeRanges = shiftDTO.getWorkTimeRanges();
            for (ShiftDTO.TimeRange workTimeRange : workTimeRanges) {
                //判断是否在该时间段内
                if (nowTimeStamp >= workTimeRange.getStart() && nowTimeStamp <= workTimeRange.getEnd()) {
                    shiftDTO.setStartTime(new Date(workTimeRange.getStart()));
                    shiftDTO.setEndTime(new Date(workTimeRange.getEnd()));
                    shiftDTO.setRecordDate(recordDate);
                    return shiftDTO;
                }
            }
        }
        return null;
    }

    /**
     * 获取一段时间内的休息时间
     *
     * @param startDate
     * @param endDate
     * @return
     */
    @Override
    public List<TimeDTO> getStopShitByTime(Date startDate, Date endDate) {
        //获取从 startDate 到 endDate 之间的所有日期列表
        List<Date> dateList = DateUtil.getBetweenDate(startDate, endDate);
        //获取日期列表质检的工作时间段

        List<ShiftDTO> shiftDTOS = new ArrayList<>();
        for (Date date : dateList) {
            String recordDateStr = DateUtil.dateStr(date);

            String shitTimeKey = RedisKeyPrefix.getShitTimeKey(recordDateStr);
            //缓存获取班次
            String shiftsJson = redisTemplate.opsForValue().get(shitTimeKey);

            List<ShiftDTO> shiftDTOSOne = JSON.parseArray(shiftsJson, ShiftDTO.class);
            if (CollectionUtils.isEmpty(shiftDTOSOne)) {
                shiftDTOSOne = getShiftDTO(date, recordDateStr);
                redisTemplate.opsForValue().set(shitTimeKey, JSON.toJSONString(shiftDTOSOne), 1, TimeUnit.DAYS);
            }
            shiftDTOS.addAll(shiftDTOSOne);
        }
        Date timeTemp = startDate;
        List<TimeDTO> result = new ArrayList<>();
        for (ShiftDTO shiftDTO : shiftDTOS) {
            List<ShiftDTO.TimeRange> workTimeRanges = shiftDTO.getWorkTimeRanges();
            for (ShiftDTO.TimeRange workTimeRange : workTimeRanges) {
                TimeDTO timeDTO = new TimeDTO();
                TimeDTO workTime = TimeDTO.builder().startDate(new Date(workTimeRange.getStart())).endDate(new Date(workTimeRange.getEnd())).build();
                //工做时间段之前
                if (timeTemp.compareTo(workTime.getStartDate()) <= 0 && timeTemp.compareTo(endDate) < 0) {
                    timeDTO.setStartDate(timeTemp);
                    if (endDate.compareTo(workTime.getStartDate()) <= 0) {
                        timeDTO.setEndDate(endDate);
                    } else {
                        timeDTO.setEndDate(workTime.getStartDate());
                    }
                    timeTemp = workTime.getEndDate();
                    result.add(timeDTO);
                    //工装时间段中
                } else if (timeTemp.compareTo(workTime.getStartDate()) >= 0 && timeTemp.before(workTime.getEndDate())) {
                    timeTemp = workTime.getEndDate();
                }
            }
        }
        if (timeTemp.before(endDate)) {
            TimeDTO timeDTO = TimeDTO.builder().startDate(timeTemp).endDate(endDate).build();
            result.add(timeDTO);
        }
        return result;
    }

    /**
     * 获取最近的工作时间
     *
     * @param date
     * @return
     */
    @Override
    public ShiftDTO getWorkShitByTime(Date date, Date shiftDate, Integer i) {
        i++;
        if (i > 100) {
            throw new ResponseException("获取最近工作时间异常，超过最大循环次数");
        }
        ShiftDTO result = new ShiftDTO();
        Date recordDate = dictService.getRecordDate(shiftDate);
        String recordDateStr = DateUtil.dateStr(recordDate);

        String shitTimeKey = RedisKeyPrefix.getShitTimeKey(recordDateStr);
        //缓存获取班次
        String shiftsJson = redisTemplate.opsForValue().get(shitTimeKey);

        List<ShiftDTO> shiftDTOS = JSON.parseArray(shiftsJson, ShiftDTO.class);
        if (CollectionUtils.isEmpty(shiftDTOS)) {
            shiftDTOS = getShiftDTO(shiftDate, recordDateStr);
            redisTemplate.opsForValue().set(shitTimeKey, JSON.toJSONString(shiftDTOS), 1, TimeUnit.DAYS);
        }

        long nowTimeStamp = date.getTime();
        if (CollectionUtils.isEmpty(shiftDTOS)) {
            return null;
        }
//        shiftDTOS= shiftDTOS.stream().sorted(Comparator.comparing(ShiftDTO::getStartTime)).collect(Collectors.toList());
        for (ShiftDTO shiftDTO : shiftDTOS) {
            List<ShiftDTO.TimeRange> workTimeRanges = shiftDTO.getWorkTimeRanges();
            for (ShiftDTO.TimeRange workTimeRange : workTimeRanges) {
                if (nowTimeStamp >= workTimeRange.getEnd()) {
                    continue;
                }
                if (nowTimeStamp > workTimeRange.getStart()) {
                    result.setStartTime(new Date(nowTimeStamp));
                } else {
                    result.setStartTime(new Date(workTimeRange.getStart()));
                }
                result.setEndTime(new Date(workTimeRange.getEnd()));
                return result;
            }
        }
        shiftDate = DateUtil.addDate(shiftDate, 1);
        return this.getWorkShitByTime(date, shiftDate, i);
    }

    private List<ShiftDTO> getShiftDTO(Date now, String recordDateStr) {
        List<ShiftEntity> list = this.getList(null, null, null).getRecords();

        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList<>();
        }

        Date outputBeginTime = dictService.getDayOutputBeginTime(now);

        List<ShiftDTO> shiftDTOS = JSON.parseArray(JSON.toJSONString(list), ShiftDTO.class);

        for (int i = 0; i < list.size(); i++) {
            ShiftEntity entity = list.get(i);
            List<DurationVo> workTimeList = entity.getWorkTimeList();
            List<ShiftDTO.TimeRange> workTimeRanges = new ArrayList<>();

            for (DurationVo durationVo : workTimeList) {
                Date startDate = DateUtil.parse(recordDateStr + " " + durationVo.getStartDate() + ":00", DateUtil.DATETIME_FORMAT);
                if (startDate.before(outputBeginTime)) {
                    startDate = DateUtil.addDate(startDate, 1);
                }
                Date endDate = DateUtil.parse(recordDateStr + " " + durationVo.getEndDate() + ":00", DateUtil.DATETIME_FORMAT);
                if (endDate.before(outputBeginTime)) {
                    endDate = DateUtil.addDate(endDate, 1);
                }
                endDate = DateUtil.addMin(endDate, 1);
                workTimeRanges.add(ShiftDTO.TimeRange.builder().start(startDate.getTime()).end(endDate.getTime()).build());
            }
            shiftDTOS.get(i).setWorkTimeRanges(workTimeRanges);
        }
        return shiftDTOS;
    }


    /**
     * 判断是否在同一个班次的同一个时间段
     *
     * @param previousShiftDTO
     * @param shift
     * @return
     */
    @Override
    public boolean isChangeShiftTime(ShiftDTO previousShiftDTO, ShiftDTO shift) {
        boolean changeShiftTime = previousShiftDTO != null || shift != null;
        if (previousShiftDTO != null && shift != null) {
            if (previousShiftDTO.getId().equals(shift.getId()) &&
                    previousShiftDTO.getStartTime().equals(shift.getStartTime()) &&
                    previousShiftDTO.getEndTime().equals(shift.getEndTime())
            ) {
                changeShiftTime = false;
            }
        }
        return changeShiftTime;
    }

    private void deleteShitTimeKey() {
        Set<String> keys = redisTemplate.keys("SHIT_TIME:" + "*");
        if (!CollectionUtils.isEmpty(keys)) {
            redisTemplate.delete(keys);
        }
        String recordDateStr = DateUtil.dateStr(dictService.getRecordDate(new Date()));
        redisTemplate.delete(RedisKeyPrefix.getShitTimeKey(recordDateStr));
    }


    @Override
    public List<ShiftDTO> listAll(Date time) {
        Date recordDate = dictService.getRecordDate(time);
        return getShiftDTO(time, DateUtil.dateStr(recordDate));
    }

    @Override
    public List<ShiftEntity> list2(ShiftSelectDTO dto) {
        return lambdaQuery()
                .eq(StringUtils.isNotEmpty(dto.getShiftType()), ShiftEntity::getShiftType, dto.getShiftType())
                .list();
    }

    @Override
    public Map<Integer, ShiftEntity> getIdMap(List<Integer> ids) {
        List<ShiftEntity> shifts = CollUtil.isEmpty(ids) ? Collections.emptyList() : this.listByIds(ids);
        return shifts.stream().collect(Collectors.toMap(ShiftEntity::getId, Function.identity()));
    }

    @Override
    public Page<ShiftEntity> pageV2(ShiftQueryDTO dto) {
        String sql = SqlUtil.getSql(dto);
        Page<ShiftEntity> page = this.baseMapper.pageV2(sql, dto.getPage());
        showExtendInfo(page.getRecords());
        return page;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchAddShift(List<ShiftInsertDTO> dtos) {
        for (ShiftInsertDTO dto : dtos) {
            ShiftEntity entity = dto.convertToEntity();
            entity.setCreateTime(new Date());
            addEntity(entity);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateShift(List<ShiftUpdateDTO> dtos) {
        for (ShiftUpdateDTO dto : dtos) {
            ShiftEntity entity = dto.convertToEntity();
            entity.setUpdateTime(new Date());
            updateEntity(entity);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShiftBatchInsertResultVO batchInsertShiftsV2(List<ShiftInsertDTO> dtos) {
        // 使用工具类构建结果
        BatchOperationResultBuilder<ShiftBatchInsertResultVO.ShiftBatchInsertFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        // 第一阶段：验证所有数据
        List<String> allShiftTypes = dtos.stream()
                .map(ShiftInsertDTO::getShiftType)
                .distinct()
                .collect(Collectors.toList());
        Set<String> existingShiftTypes = this.lambdaQuery()
                .in(ShiftEntity::getShiftType, allShiftTypes)
                .list()
                .stream()
                .map(ShiftEntity::getShiftType)
                .collect(Collectors.toSet());

        // 验证阶段：检查所有数据是否有问题
        for (ShiftInsertDTO dto : dtos) {
            // 检查班次类型是否为空
            if (StringUtils.isBlank(dto.getShiftType())) {
                resultBuilder.addFailure(ShiftBatchInsertResultVO.ShiftBatchInsertFailureVO.builder()
                        .shiftType(StringUtils.isNotBlank(dto.getShiftType()) ? dto.getShiftType() : "未知班次类型")
                        .failureReason(RespCodeEnum.DFS_SHIFT_TYPE_REQUIRED.getMsgDes())
                        .errorType(BatchOperationErrorType.VALIDATION_ERROR)
                        .errorCode(RespCodeEnum.DFS_SHIFT_TYPE_REQUIRED.getMsgCode())
                        .build());
                continue;
            }

            // 检查班次类型是否已存在
            if (existingShiftTypes.contains(dto.getShiftType())) {
                resultBuilder.addFailure(ShiftBatchInsertResultVO.ShiftBatchInsertFailureVO.builder()
                        .shiftType(dto.getShiftType())
                        .failureReason(RespCodeEnum.DFS_SHIFT_ALREADY_EXISTS.getMsgDes())
                        .errorType(BatchOperationErrorType.DATA_ALREADY_EXISTS)
                        .errorCode(RespCodeEnum.DFS_SHIFT_ALREADY_EXISTS.getMsgCode())
                        .build());
            }
            // 同步的数据中班次类型重复
            long duplicateCount = dtos.stream()
                    .filter(d -> d.getShiftType().equals(dto.getShiftType()))
                    .count();
            if (duplicateCount > 1) {
                resultBuilder.addFailure(ShiftBatchInsertResultVO.ShiftBatchInsertFailureVO.builder()
                        .shiftType(dto.getShiftType())
                        .failureReason("同步的数据中班次类型重复")
                        .errorType(BatchOperationErrorType.DATA_ALREADY_EXISTS)
                        .errorCode(RespCodeEnum.DFS_SHIFT_ALREADY_EXISTS.getMsgCode())
                        .build());
            }
        }

        // 如果验证阶段有失败项，抛出异常（事务回滚）
        if (resultBuilder.getFailedCount() > 0) {
            ShiftBatchInsertResultVO result = JacksonUtil.convertObject(resultBuilder, ShiftBatchInsertResultVO.class);
            throw new BatchOperationException("批量新增班次操作失败，存在" + resultBuilder.getFailedCount() + "个失败项", result);
        }

        // 第二阶段：执行所有操作
        for (ShiftInsertDTO dto : dtos) {
            try {
                ShiftEntity entity = dto.convertToEntity();
                entity.setCreateTime(new Date());
                addEntity(entity);
                resultBuilder.addSuccess(dto.getShiftType());
            } catch (Exception e) {
                // 执行阶段出错，直接抛出异常回滚
                throw new BatchOperationException("批量新增班次执行失败，班次类型：" + dto.getShiftType() + "，错误：" + e.getMessage(), e, null);
            }
        }

        // 构建结果
        return JacksonUtil.convertObject(resultBuilder, ShiftBatchInsertResultVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShiftBatchUpdateResultVO batchUpdateShiftsV2(List<ShiftUpdateDTO> dtos) {
        // 使用工具类构建结果
        BatchOperationResultBuilder<ShiftBatchUpdateResultVO.ShiftBatchUpdateFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        // 第一阶段：验证所有数据
        List<Integer> allShiftIds = dtos.stream()
                .map(ShiftUpdateDTO::getId)
                .distinct()
                .collect(Collectors.toList());
        Map<Integer, ShiftEntity> existingShiftsMap = this.listByIds(allShiftIds)
                .stream()
                .collect(Collectors.toMap(ShiftEntity::getId, Function.identity()));

        // 批量查询所有班次类型，用于检查重复
        List<String> allShiftTypes = dtos.stream()
                .map(ShiftUpdateDTO::getShiftType)
                .distinct()
                .collect(Collectors.toList());
        Map<String, ShiftEntity> shiftTypeMap = this.lambdaQuery()
                .in(ShiftEntity::getShiftType, allShiftTypes)
                .list()
                .stream()
                .collect(Collectors.toMap(ShiftEntity::getShiftType, Function.identity()));

        // 验证阶段：检查所有数据是否有问题
        for (ShiftUpdateDTO dto : dtos) {
            // 检查班次是否存在
            ShiftEntity existingShift = existingShiftsMap.get(dto.getId());
            if (existingShift == null) {
                resultBuilder.addFailure(ShiftBatchUpdateResultVO.ShiftBatchUpdateFailureVO.builder()
                        .shiftId(dto.getId())
                        .shiftType(dto.getShiftType())
                        .failureReason(RespCodeEnum.DFS_SHIFT_NOT_FOUND.getMsgDes())
                        .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                        .errorCode(RespCodeEnum.DFS_SHIFT_NOT_FOUND.getMsgCode())
                        .build());
            }

            // 检查班次类型是否与其他班次重复
            ShiftEntity duplicateShift = shiftTypeMap.get(dto.getShiftType());
            if (duplicateShift != null && !duplicateShift.getId().equals(dto.getId())) {
                resultBuilder.addFailure(ShiftBatchUpdateResultVO.ShiftBatchUpdateFailureVO.builder()
                        .shiftId(dto.getId())
                        .shiftType(dto.getShiftType())
                        .failureReason(RespCodeEnum.DFS_SHIFT_ALREADY_EXISTS.getMsgDes())
                        .errorType(BatchOperationErrorType.DATA_ALREADY_EXISTS)
                        .errorCode(RespCodeEnum.DFS_SHIFT_ALREADY_EXISTS.getMsgCode())
                        .build());
            }
        }

        // 如果验证阶段有失败项，抛出异常（事务回滚）
        if (resultBuilder.getFailedCount() > 0) {
            ShiftBatchUpdateResultVO result = JacksonUtil.convertObject(resultBuilder, ShiftBatchUpdateResultVO.class);
            throw new BatchOperationException("批量更新班次操作失败，存在" + resultBuilder.getFailedCount() + "个失败项", result);
        }

        // 第二阶段：执行所有操作
        for (ShiftUpdateDTO dto : dtos) {
            try {
                ShiftEntity entity = dto.convertToEntity();
                entity.setUpdateTime(new Date());
                updateEntity(entity);
                resultBuilder.addSuccess(dto.getShiftType());
            } catch (Exception e) {
                // 执行阶段出错，直接抛出异常回滚
                throw new BatchOperationException("批量更新班次执行失败，班次类型：" + dto.getShiftType() + "，错误：" + e.getMessage(), e, null);
            }
        }

        // 构建结果
        return JacksonUtil.convertObject(resultBuilder, ShiftBatchUpdateResultVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShiftBatchDeleteResultVO batchDeleteShiftsV2(List<String> shiftTypes) {
        // 使用工具类构建结果
        BatchOperationResultBuilder<ShiftBatchDeleteResultVO.ShiftBatchDeleteFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        // 第一阶段：验证所有数据
        Map<String, ShiftEntity> existingShiftsMap = this.lambdaQuery()
                .in(ShiftEntity::getShiftType, shiftTypes)
                .list()
                .stream()
                .collect(Collectors.toMap(ShiftEntity::getShiftType, Function.identity()));

        // 验证阶段：检查所有数据是否有问题
        for (String shiftType : shiftTypes) {
            // 检查班次是否存在
            ShiftEntity existingShift = existingShiftsMap.get(shiftType);
            if (existingShift == null) {
                resultBuilder.addFailure(ShiftBatchDeleteResultVO.ShiftBatchDeleteFailureVO.builder()
                        .shiftType(shiftType)
                        .failureReason(RespCodeEnum.DFS_SHIFT_NOT_FOUND.getMsgDes())
                        .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                        .errorCode(RespCodeEnum.DFS_SHIFT_NOT_FOUND.getMsgCode())
                        .build());
            }
            // 这里可以添加其他业务校验，比如检查班次是否正在使用等
        }

        // 如果验证阶段有失败项，抛出异常（事务回滚）
        if (resultBuilder.getFailedCount() > 0) {
            ShiftBatchDeleteResultVO result = JacksonUtil.convertObject(resultBuilder, ShiftBatchDeleteResultVO.class);
            throw new BatchOperationException("批量删除班次操作失败，存在" + resultBuilder.getFailedCount() + "个失败项", result);
        }

        // 执行删除操作
        for (String shiftType : shiftTypes) {
            try {
                ShiftEntity existingShift = existingShiftsMap.get(shiftType);
                if (existingShift != null) {
                    delEntity(existingShift.getId());
                    resultBuilder.addSuccess(shiftType);
                }
            } catch (Exception e) {
                // 执行阶段出错，直接抛出异常回滚
                throw new BatchOperationException("批量删除班次执行失败，班次类型：" + shiftType + "，错误：" + e.getMessage(), e, null);
            }
        }

        // 构建结果
        return JacksonUtil.convertObject(resultBuilder, ShiftBatchDeleteResultVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShiftSyncResultVO syncShifts(List<ShiftInsertOrUpdateDTO> dtos) {
        // 使用工具类构建结果
        BatchOperationResultBuilder<ShiftSyncResultVO.ShiftSyncFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        List<String> insertedShiftTypes = new ArrayList<>();
        List<String> updatedShiftTypes = new ArrayList<>();

        // 批量查询已存在的班次
        List<String> allShiftTypes = dtos.stream()
                .map(ShiftInsertOrUpdateDTO::getShiftType)
                .distinct()
                .collect(Collectors.toList());
        Map<String, ShiftEntity> existingShiftsMap = this.lambdaQuery()
                .in(ShiftEntity::getShiftType, allShiftTypes)
                .list()
                .stream()
                .collect(Collectors.toMap(ShiftEntity::getShiftType, Function.identity()));

        // 如果有ID的，也需要查询
        List<Integer> allIds = dtos.stream()
                .filter(dto -> dto.getId() != null)
                .map(ShiftInsertOrUpdateDTO::getId)
                .distinct()
                .collect(Collectors.toList());
        Map<Integer, ShiftEntity> existingShiftsByIdMap = new HashMap<>();
        if (!allIds.isEmpty()) {
            existingShiftsByIdMap = this.listByIds(allIds)
                    .stream()
                    .collect(Collectors.toMap(ShiftEntity::getId, Function.identity()));
        }

        for (ShiftInsertOrUpdateDTO dto : dtos) {
            try {
                if (dto.isUpdate()) {
                    // 更新操作
                    ShiftEntity existingShift = existingShiftsByIdMap.get(dto.getId());
                    if (existingShift == null) {
                        resultBuilder.addFailure(ShiftSyncResultVO.ShiftSyncFailureVO.builder()
                                .shiftType(dto.getShiftType())
                                .failureReason(RespCodeEnum.DFS_SHIFT_NOT_FOUND.getMsgDes())
                                .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                                .errorCode(RespCodeEnum.DFS_SHIFT_NOT_FOUND.getMsgCode())
                                .build());
                        continue;
                    }

                    // 检查班次类型是否与其他班次重复
                    ShiftEntity duplicateShift = existingShiftsMap.get(dto.getShiftType());
                    if (duplicateShift != null && !duplicateShift.getId().equals(dto.getId())) {
                        resultBuilder.addFailure(ShiftSyncResultVO.ShiftSyncFailureVO.builder()
                                .shiftType(dto.getShiftType())
                                .failureReason(RespCodeEnum.DFS_SHIFT_ALREADY_EXISTS.getMsgDes())
                                .errorType(BatchOperationErrorType.DATA_ALREADY_EXISTS)
                                .errorCode(RespCodeEnum.DFS_SHIFT_ALREADY_EXISTS.getMsgCode())
                                .build());
                        continue;
                    }

                    // 执行更新
                    ShiftEntity entity = dto.convertToEntity();
                    entity.setUpdateTime(new Date());
                    updateEntity(entity);
                    updatedShiftTypes.add(dto.getShiftType());
                    resultBuilder.addSuccess(dto.getShiftType());

                } else {
                    // 新增操作
                    if (existingShiftsMap.containsKey(dto.getShiftType())) {
                        resultBuilder.addFailure(ShiftSyncResultVO.ShiftSyncFailureVO.builder()
                                .shiftType(dto.getShiftType())
                                .failureReason(RespCodeEnum.DFS_SHIFT_ALREADY_EXISTS.getMsgDes())
                                .errorType(BatchOperationErrorType.DATA_ALREADY_EXISTS)
                                .errorCode(RespCodeEnum.DFS_SHIFT_ALREADY_EXISTS.getMsgCode())
                                .build());
                        continue;
                    }

                    // 执行新增
                    ShiftEntity entity = dto.convertToEntity();
                    entity.setCreateTime(new Date());
                    addEntity(entity);
                    insertedShiftTypes.add(dto.getShiftType());
                    resultBuilder.addSuccess(dto.getShiftType());

                    // 添加到已存在集合，避免同批次重复
                    existingShiftsMap.put(dto.getShiftType(), entity);
                }

            } catch (Exception e) {
                resultBuilder.addFailure(ShiftSyncResultVO.ShiftSyncFailureVO.builder()
                        .shiftType(dto.getShiftType())
                        .failureReason("同步失败：" + e.getMessage())
                        .errorType(BatchOperationErrorType.BUSINESS_ERROR)
                        .build());
            }
        }

        // 构建并返回结果
        ShiftSyncResultVO result = JacksonUtil.convertObject(resultBuilder, ShiftSyncResultVO.class);
        result.setInsertedShiftTypes(insertedShiftTypes);
        result.setUpdatedShiftTypes(updatedShiftTypes);
        return result;
    }
}
