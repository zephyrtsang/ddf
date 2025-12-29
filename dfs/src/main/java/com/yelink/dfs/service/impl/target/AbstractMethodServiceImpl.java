package com.yelink.dfs.service.impl.target;

import com.yelink.dfs.constant.target.TargetLimitTypeEnum;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.impl.target.limit.AbstractTargetLimitHandler;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.dfs.service.target.TargetAlarmService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.metrics.api.time.DailyVO;
import com.yelink.metrics.api.time.MonthlyVO;
import com.yelink.metrics.api.time.WeeklyVO;
import lombok.Getter;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.time.temporal.WeekFields;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author idea
 */
public abstract class AbstractMethodServiceImpl implements MethodService {

    @Getter
    private String targetMethodName;

    @Resource
    private TargetModelService targetModelService;
    @Resource
    private DictService dictService;
    @Resource
    protected TargetAlarmService targetAlarmService;

    @PostConstruct
    public void init() {
        Service annotation = this.getClass().getAnnotation(Service.class);
        this.targetMethodName = annotation.value();
    }

    public boolean noExists() {
        List<TargetModelEntity> list = targetModelService.getTargetModelEntities();
        if (CollectionUtils.isEmpty(list)) {
            return true;
        }
        Set<String> method = list.stream().map(TargetModelEntity::getMethodName).collect(Collectors.toSet());
        return !method.contains(this.targetMethodName);
    }
    protected <T> Collection<T> access(TargetModelEntity targetModel, Collection<T> origins, Function<T, String> fn, Class<? extends AbstractTargetLimitHandler> handlerClass, TargetLimitTypeEnum targetLimitType) {
        AbstractTargetLimitHandler handler = SpringUtil.getBean(handlerClass);
        if(!Boolean.TRUE.equals(targetModel.getEnableLimit()) || handler == null) {
            return origins;
        }
        Set<String> accessUniCodes = handler.accessUniCodes(
                origins.stream().map(fn).collect(Collectors.toList()),
                targetLimitType
        );
        return origins.stream().filter(e -> accessUniCodes.contains(fn.apply(e))).collect(Collectors.toList());
    }
    public MonthlyVO getMonthlyVO() {
        Date now = new Date();
        return getMonthlyVO(now);
    }
    public MonthlyVO getMonthlyVO(Date date) {
        // 当前时间的记录时间 -> 本月
        Date month = DateUtil.formatToDate(dictService.getRecordDate(date), DateUtil.MONTH_FORMAT);
        // 本月的开始时间 - 结束时间
        Date startTime = dictService.getBeginTimeByReportDate(month);
        Date endTime = DateUtil.addMonths(startTime, 1);
        Date endRecordTime = DateUtil.addMonths(month, 1);
        // 结果
        MonthlyVO r = new MonthlyVO();
        r.setRecordTime(month);
        r.setNow(date);
        r.setStartTime(startTime);
        r.setEndTime(endTime);
        r.setEndRecordTime(endRecordTime);
        return r;
    }

    public WeeklyVO getWeeklyVO() {
        LocalDate today = LocalDate.now();
        WeekFields weekFields = WeekFields.ISO;;
        // 今年第几周
        int weekOfYear = today.get(weekFields.weekOfYear());
        // 本周第一天
        LocalDate firstDayOfWeek = today.with(TemporalAdjusters.previousOrSame(weekFields.getFirstDayOfWeek()));
        // 转Date
        Date recordWeek = DateUtil.parseDate(firstDayOfWeek.atStartOfDay());
        Date now = DateUtil.parseDate(firstDayOfWeek.atStartOfDay());
        Date startTime = dictService.getBeginTimeByReportDate(recordWeek);
        Date endTime = DateUtil.addWeeks(startTime, 1);
        Date endRecordTime = DateUtil.addWeeks(recordWeek, 1);
        // 结果
        WeeklyVO r = new WeeklyVO();
        r.setWeekOfYear(weekOfYear);
        r.setRecordTime(recordWeek);
        r.setNow(now);
        r.setStartTime(startTime);
        r.setEndTime(endTime);
        r.setEndRecordTime(endRecordTime);
        return r;
    }
    public DailyVO getDailyVO() {
        Date now = new Date();
        return getDailyVO(now);
    }
    public DailyVO getDailyVO(Date date) {
        Date recordDate = dictService.getRecordDate(date);
        Date startTime = dictService.getBeginTimeByReportDate(recordDate);
        Date endTime = DateUtil.addDate(startTime, 1);
        // 结果
        DailyVO r = new DailyVO();
        r.setRecordTime(recordDate);
        r.setNow(date);
        r.setStartTime(startTime);
        r.setEndTime(endTime);
        r.setEndRecordTime(recordDate);
        return r;
    }

}
