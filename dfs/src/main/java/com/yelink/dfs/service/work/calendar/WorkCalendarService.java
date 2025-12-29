package com.yelink.dfs.service.work.calendar;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.work.calendar.WorkCalendarEntity;
import com.yelink.dfs.entity.work.calendar.dto.CalendarCellDTO;
import com.yelink.dfs.entity.work.calendar.dto.CalendarTableDTO;
import com.yelink.dfs.entity.work.calendar.dto.TimeRangeDTO;
import com.yelink.dfs.entity.work.calendar.dto.WorkDurationDTO;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-09-24 10:49
 */
public interface WorkCalendarService extends IService<WorkCalendarEntity> {

    /**
     * 根据模型类型、实例id获取列表
     *
     * @param modelType
     * @param instanceId
     * @param current
     * @param size
     * @return
     */
    Page<WorkCalendarEntity> getList(String modelType, Integer instanceId, Integer current, Integer size);

    /**
     * 根据模型类型、实例code获取列表
     *
     * @param modelType
     * @param instanceCode
     * @param current
     * @param size
     * @return
     */
    Page<WorkCalendarEntity> getListByTypeAndCode(String modelType, String instanceCode, Integer current, Integer size);

    /**
     * 通过id获取详情
     *
     * @param calendarId
     * @return
     */
    WorkCalendarEntity getDetailById(Integer calendarId);

    void getWorkCalendarTimes(WorkCalendarEntity entity);

    /**
     * 新增工作日历
     *
     * @param entity
     */
    void addCalendar(WorkCalendarEntity entity);

    /**
     * 格式化班次时间
     */
    String setWorkCalendarTimes(List<TimeRangeDTO> workCalendarTimes);

    /**
     * 修改工作日历
     *
     * @param entity
     */
    void updateCalendar(WorkCalendarEntity entity);

    /**
     * 格式化非生产时间
     *
     * @param
     */
    String setDownTimes(List<TimeRangeDTO> downTimes);

    /**
     * 日历汇总
     *
     * @param modelType
     * @param instanceId
     * @param yearAndMonth
     * @return
     */
    CalendarTableDTO getCalendarSummary(String modelType, Integer instanceId, String yearAndMonth);

    /**
     * 追溯日历，获取当天工作时长
     *
     * @param instanceId
     * @param modelType
     * @param date
     * @return
     */
    Double traceWorkDuration(Integer instanceId, String modelType, Date date);

    /**
     * 追溯日历，获取到现在的工作时长
     *
     * @param instanceId
     * @param modelType
     * @param now
     * @return
     */
    Double getWorkDurationUpToNow(Integer instanceId, String modelType, Date now);

    /**
     * 批量 根据时间区间获取 负荷时间
     * @param instanceId
     * @param modelType 当前不支持设备类型
     * @param rangeList
     * @return Map: id -> 时常
     */
    Map<Integer, Double> getWorkDurationUpInTimeRange(Integer instanceId, String modelType, List<WorkDurationDTO> rangeList);
    /**
     * 根据时间区间获取 负荷时间
     * @param instanceId
     * @param modelType 当前不支持设备类型
     * @param start
     * @param end
     * @return
     */
    Double getWorkDurationUpInTimeRange(Integer instanceId, String modelType, Date start, Date end);

    /**
     * 判断指定时间是否在日历工作时间内
     *
     * @param instanceId
     * @param modelType
     * @param date
     * @return
     */
    boolean inWorkTime(Integer instanceId, String modelType, Date date);

    /**
     * 获取指定类型的工作时间范围
     *
     * @param instanceId
     * @param modelType
     * @param now
     * @return
     */
    List<TimeRangeDTO> getWorkTimeRange(Integer instanceId, String modelType, Date now);

    List<WorkCalendarEntity> getWorkCalendarEntities(String currentModelType, Integer currentInstanceId, Date now);

    /**
     * 获取有效的工作日历
     *
     * @return
     */
    List<WorkCalendarEntity> getAvailableList();

    /**
     * 删除工作日历
     *
     * @param calendarId
     * @return
     */
    Boolean remove(Integer calendarId);

    /**
     * 获取昨日或之前的日历的负荷时间
     *
     * @param instanceId
     * @param modelType
     * @param now
     * @return
     */
    Double getPreviousWorkCalendarDuration(Integer instanceId, String modelType, Date now);

    /**
     * 在指定时间范围内的工作时长
     *
     *  @param instanceId
     * @param modelType
     * @param start
     * @param end
     * @return
     */
    CalendarCellDTO getWorkDurationWithinRange(Integer instanceId, String modelType, Date start, Date end);

    /**
     * 获取时间结束节点
     *  @param instanceId
     * @param modelType
     * @param startTag
     * @param total
     * @return
     */
    LocalDateTime getEndTimeByDuration(Integer instanceId, String modelType, Date startTag, double total);

    /**
     * 根据传入时间获取工作时间节点
     *
     * @param instanceId
     * @param modelType
     * @param timeNode
     * @return
     */
    Date getWorkTimePoint(Integer instanceId, String modelType, Date timeNode);

    /**
     * 获取某个时间点所处的工作日历
     * @param instanceId 实例id
     * @param modelType 模型类型
     * @param recordTime 某个时间点
     * @return 日历
     */
    WorkCalendarEntity getCalendarByTime(Integer instanceId, String modelType, Date recordTime);

    /**
     * 获取id-工作日历的Map
     * @param ids id集合
     * @return map
     */
    Map<Integer, WorkCalendarEntity> calendarIdMap(Collection<Integer> ids);
}
