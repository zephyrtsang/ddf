package com.yelink.dfs.utils;

import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.device.DeviceCalendarEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceDayRunEntity;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.MathUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;

/**
 * @author yejiarun
 * @date 2021/6/4 11:54
 */
public class OeeUtil {

    public static final String NULL = "null";

/*    public static double calculateLoadTime(double stopDuration, double workDuration) {
        //负荷时间 = 设备运行时间 = 上班时间 – 计划停机时间 – 非设备计划外停机
        return workDuration - stopDuration;
    }

    public static double calculateRunTime(double stopDuration, double finishDuration) {
        //开动时间 = 完成时间 – 计划停机时间 – 非设备计划外停机
        return finishDuration - stopDuration;
    }*/

    public static double calculatePerformance(double amount, double theoreticalSpeed, double runTime) {
        //性能开动率 = 生产总量 / 理论生产速度（个/小时） / 开动时间
        return MathUtil.divideDouble((amount / (theoreticalSpeed)), runTime, 4);
    }

    public static double calculateTimeEfficiency(double runTime, double loadTime) {
        //时间开动率 = 开动时间 / 负荷时间
        return MathUtil.divideDouble(runTime, loadTime, 4) ;
    }

    public static double calculateYield(double amount, double unqualified) {
        //合格品率 = 合格品数 / 生产总数；合格品数 = 生产总数 – 不良品数
        return MathUtil.divideDouble((amount - unqualified), amount, 4) ;
    }

    public static double calculateOee(double performance, double timeEfficiency, double yield) {
        //设备综合效率 = 时间开动率 * 性能开动率 * 合格品率
        return MathUtil.divideDouble((performance * timeEfficiency * yield), 1, 6);
    }

    /**
     * 扬子江算法
     * 负荷时间 = 上班时间 – 计划停机时间 – 非设备计划外停机
     * 去除时间范围在日历工作时间内的设备停机时间
     *
     * @param runEntities
     * @param calendarEntity
     * @return 返回小时数
     */
    public static Double calculateLoadTime(List<RecordDeviceDayRunEntity> runEntities, DeviceCalendarEntity calendarEntity) {
        if (calendarEntity == null) {
            return null;
        }
        String workTime = calendarEntity.getWorkTime();
        if (StringUtils.isBlank(workTime) || workTime.contains(NULL)) {
            return null;
        }
        return getDuration(runEntities, workTime);
    }

    /**
     * 负荷时间 = 上班时间 – 休息时间
     * 去除时间范围在日历工作时间内的设备停机时间
     * 返回分钟
     * @param calendarEntity
     * @return
     */
    public static Double calculateLoadTimeCommon(DeviceCalendarEntity calendarEntity) {
        if (calendarEntity == null) {
            return null;
        }
        String workTime = calendarEntity.getWorkTime();
        if (StringUtils.isBlank(workTime) || workTime.contains(NULL)) {
            return null;
        }
        String stopTime = calendarEntity.getRestTime();
        String[] stopArray = stopTime.split(Constant.SEP);
        Date now = new Date();
        Long totalDuration = 0L;
        String[] workTimeRangeArray = workTime.split(Constant.SEP);
        for (String timeRange : workTimeRangeArray) {
            String[] startEnd = timeRange.split(Constant.CROSSBAR);
            long workStart = genDateByMin(now, startEnd[0]).getTime();
            long workEnd = genDateByMin(now, startEnd[1]).getTime();
            workEnd = workEnd < workStart ? workEnd + 3600000 * 24 : workEnd;
            long duration = workEnd - workStart;
            if (stopArray.length > 0) {
                for (String stopRange : stopArray) {
                    String[] stopRangeArray = stopRange.split(Constant.CROSSBAR);
                    long stopStart = genDateByMin(now, stopRangeArray[0]).getTime();
                    long stopEnd = genDateByMin(now, stopRangeArray[1]).getTime();

                    stopEnd = stopEnd < stopStart ? stopEnd + 3600000 * 24 : stopEnd;

                    duration = calDuration(workStart, workEnd, duration, stopStart, stopEnd);
                }
            }
            totalDuration += duration;
        }
        return totalDuration.doubleValue() / 1000 / 60;
    }

    private static long calDuration(long workStart, long workEnd, long duration, long stopStart, long stopEnd) {
        if (workStart <= stopStart && stopStart <= workEnd) {
            if (workStart <= stopEnd && stopEnd <= workEnd) {
                //停机时间在工作时间内
                duration = duration - (stopEnd - stopStart);
            } else {
                //只有停机开始时间在范围内
                duration = duration - (workEnd - stopStart);
            }
        } else {
            if (workStart <= stopEnd && stopEnd <= workEnd) {
                //只有停机结束时间在范围内
                duration = duration - (stopEnd - workStart);
            } else if (stopStart <= workStart && workEnd <= stopEnd) {
                //停机时长覆盖工作时长
                duration = 0;
            }
        }
        return duration;
    }

    /**
     * 开动时间 = 完成时间 – 计划停机时间 – 非设备计划外停机
     * 去除时间范围在有效时间内的设备停机时间
     *
     * @param runEntities
     * @param
     * @return
     */
    public static Double calculateRunTime(List<RecordDeviceDayRunEntity> runEntities, RecordDeviceDayRunEntity finishEntity) {
        if (finishEntity == null || StringUtils.isBlank(finishEntity.getStartTime()) || StringUtils.isBlank(finishEntity.getEndTime())
                || finishEntity.getStartTime().contains(NULL) || finishEntity.getEndTime().contains(NULL)) {
            return null;
        }
        String workTime = finishEntity.getStartTime() + Constant.CROSSBAR + finishEntity.getEndTime();
        return getDuration(runEntities, workTime);
    }

    private static Double getDuration(List<RecordDeviceDayRunEntity> runEntities, String workTime) {

        Date now = new Date();
        Long totalDuration = 0L;
        String[] workTimeRangeArray = workTime.split(Constant.SEP);
        for (String timeRange : workTimeRangeArray) {
            String[] startEnd = timeRange.split(Constant.CROSSBAR);
            long workStart = genDateByMin(now, startEnd[0]).getTime();
            long workEnd = genDateByMin(now, startEnd[1]).getTime();
            workEnd = workEnd < workStart ? workEnd + 3600000 * 24 : workEnd;

            long duration = workEnd - workStart;
            if (!CollectionUtils.isEmpty(runEntities)) {
                for (RecordDeviceDayRunEntity runEntity : runEntities) {
                    long stopStart = genDateByMin(now, runEntity.getStartTime()).getTime();
                    long stopEnd = genDateByMin(now, runEntity.getEndTime()).getTime();
                    stopEnd = stopEnd < stopStart ? stopEnd + 3600000 * 24 : stopEnd;

                    duration = calDuration(workStart, workEnd, duration, stopStart, stopEnd);
                }
            }

            totalDuration += duration;
        }
        return totalDuration.doubleValue() / 1000 / 3600;
    }

    private static Date genDateByMin(Date now, String startEnd) {
        String format = DateUtil.format(now, DateUtil.DATE_FORMAT);
        return DateUtil.parse(format + " " + startEnd, DateUtil.DATETIME_FORMAT_MIN_WITHOUT_SECOND);
    }
}
