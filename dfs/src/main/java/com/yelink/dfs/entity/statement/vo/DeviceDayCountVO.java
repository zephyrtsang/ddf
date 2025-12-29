package com.yelink.dfs.entity.statement.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.order.RecordDeviceDayCountEntity;
import lombok.Builder;
import lombok.Data;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2023/5/17 10:29
 */
@Data
@Builder
public class DeviceDayCountVO {

    @Data
    @Builder
    public static class DeviceDayCountDayVO {
        /**
         * 设备编号
         */
        @ExcelProperty("设备编号")
        private String deviceCode;
        /**
         * 设备名称
         */
        @ExcelProperty("设备名称")
        private String deviceName;
        /**
         * 时间
         */
        @ExcelProperty("生产日期")
        @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
        private Date time;
        /**
         * 完成数量
         */
        @ExcelProperty("产量")
        private Double dayCount;

        @ExcelProperty("单位")
        private String unit;
        @ExcelProperty("产线名称")
        private String lineName;
        @ExcelProperty("车间名称")
        private String gridName;
    }

    @Data
    @Builder
    public static class DeviceDayCountMonthVO {
        /**
         * 设备编号
         */
        @ExcelProperty("设备编号")
        private String deviceCode;
        /**
         * 设备名称
         */
        @ExcelProperty("设备名称")
        private String deviceName;
        /**
         * 时间
         */
        @ExcelProperty("生产月份")
        private String date;
        /**
         * 完成数量
         */
        @ExcelProperty("产量")
        private Double dayCount;

        @ExcelProperty("单位")
        private String unit;
        @ExcelProperty("产线名称")
        private String lineName;
        @ExcelProperty("车间名称")
        private String gridName;
    }


    public static DeviceDayCountDayVO convertToDeviceDayCountDayVO(RecordDeviceDayCountEntity res) {
        return DeviceDayCountDayVO.builder()
                .deviceCode(res.getDeviceCode())
                .deviceName(res.getDeviceName())
                .time(res.getTime())
                .dayCount(res.getDayCount())
                .unit(res.getUnit())
                .lineName(res.getLineName())
                .gridName(res.getGridName())
                .build();
    }

    public static DeviceDayCountMonthVO convertToDeviceDayCountMonthVO(RecordDeviceDayCountEntity res) {
        return DeviceDayCountMonthVO.builder()
                .deviceCode(res.getDeviceCode())
                .deviceName(res.getDeviceName())
                .date(res.getDate())
                .dayCount(res.getDayCount())
                .unit(res.getUnit())
                .lineName(res.getLineName())
                .gridName(res.getGridName())
                .build();
    }


}
